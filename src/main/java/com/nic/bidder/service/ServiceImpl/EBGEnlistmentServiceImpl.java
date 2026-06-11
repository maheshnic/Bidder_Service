package com.nic.bidder.service.ServiceImpl;

import com.nic.bidder.service.Component.FinClientDocument;
import com.nic.bidder.service.Component.SmsGatewayClient;
import com.nic.bidder.service.Component.SmsProperties;
import com.nic.bidder.service.Config.Constants;
import com.nic.bidder.service.DTO.CoreDetails.OfficeAddressDTO;
import com.nic.bidder.service.DTO.Enlistment.*;
import com.nic.bidder.service.DTO.VerifyMobileDTO;
import com.nic.bidder.service.DTO.Enlistment.GetEnlistmentDocumentRequestDTO;
import com.nic.bidder.service.Document.GetImageDTO;
import com.nic.bidder.service.Document.ImageDTO;
import com.nic.bidder.service.Entity.Enlistment.BankDetails;
import com.nic.bidder.service.Entity.Enlistment.EnlistmentDetails;
import com.nic.bidder.service.Entity.Enlistment.EnlistmentDocument;
import com.nic.bidder.service.Entity.Enlistment.EnlistmentOfficeAddressDetails;
import com.nic.bidder.service.Entity.Users;
import com.nic.bidder.service.Master.MasterBankDTO;
import com.nic.bidder.service.Repository.Enlistment.BankDetailsRepository;
import com.nic.bidder.service.Repository.Enlistment.EnlistmentDetailsRepository;
import com.nic.bidder.service.Repository.Enlistment.EnlistmentDocumentRepository;
import com.nic.bidder.service.Repository.Enlistment.EnlistmentOfficeAddressRepository;
import com.nic.bidder.service.Repository.Application.ApplicationCoreDetailsRepository;
import com.nic.bidder.service.Response.ApiResponse;
import com.nic.bidder.service.Response.Response;
import com.nic.bidder.service.Service.AuthService;
import com.nic.bidder.service.Service.CommonOfficeAddressService;
import com.nic.bidder.service.Service.CommonUtilityService;
import com.nic.bidder.service.Service.EBGEnlistmentService;
import com.nic.bidder.service.Service.FinClientService;
import com.nic.bidder.service.Util.ValidationUtil;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class EBGEnlistmentServiceImpl implements EBGEnlistmentService {

    private final ApplicationCoreDetailsRepository applicationCoreDetailsRepository;
    private final EnlistmentDetailsRepository enlistmentDetailsRepository;
    private final EnlistmentOfficeAddressRepository officeAddressRepository;
    private final BankDetailsRepository bankDetailsRepository;
    private final EnlistmentDocumentRepository enlistmentDocumentRepository;
    private final FinClientService finClientService;
    private final FinClientDocument finClientDocument;
    private final CommonOfficeAddressService officeAddressService;
    private final CommonUtilityService commonUtilityService;
    private final AuthService authService;
    private final StringRedisTemplate redis;
    private final SmsProperties smsProps;
    private final SmsGatewayClient smsClient;
    private final ObjectMapper objectMapper;
    private final Validator validator;

    @Override
    @Transactional
    public ResponseEntity<ApiResponse<Object>> enlistmentDetails(Long userId, String uuid, String dataJson) {
        EnlistmentDetailsDTO dto;
        try {
            dto = objectMapper.readValue(dataJson, EnlistmentDetailsDTO.class);
        } catch (Exception e) {
            return ApiResponse.badRequest("Invalid JSON data", null);
        }

        normalizeEnlistmentDetails(dto);
        Set<ConstraintViolation<EnlistmentDetailsDTO>> violations = validator.validate(dto);
        if (!violations.isEmpty()) {
            return ApiResponse.badRequest(ValidationUtil.getFirstErrorMessage(violations));
        }

        Users user = authService.getUserDetails(userId, uuid);

        if (applicationCoreDetailsRepository.existsByPanNumberIgnoreCase(dto.getPanNumber())) {
            return ApiResponse.badRequest("PAN number already exists in application details.");
        }
        if (enlistmentDetailsRepository.existsByPanNumberIgnoreCase(dto.getPanNumber())) {
            return ApiResponse.badRequest("PAN number already exists.");
        }

        String mobile = normalizeIndianMobile(dto.getMobileNumber());
        String verifiedKey = Constants.EBG_ENLISTMENT_MOBILE_VERIFIED + enlistmentMobileOtpKeySuffix(user, mobile);
        if (redis.opsForValue().get(verifiedKey) == null) {
            return ApiResponse.badRequest("Mobile number is not verified. Please verify OTP first.");
        }

        ResponseEntity<ApiResponse<Object>> officeValidationResponse =
                officeAddressService.validateOfficeAddress(dto.getOfficeAddress(), Boolean.TRUE.equals(dto.getIsOutsideTripura()));
        if (officeValidationResponse != null) {
            return officeValidationResponse;
        }

        if (dto.getBankDetails() != null
                && dto.getBankDetails().getAccountNumber() != null
                && dto.getBankDetails().getConfirmAccountNumber() != null
                && !trim(dto.getBankDetails().getAccountNumber()).equals(trim(dto.getBankDetails().getConfirmAccountNumber()))) {
            return ApiResponse.badRequest("Account number and confirm account number do not match.");
        }

        EnlistmentDetails enlistmentDetails = new EnlistmentDetails();
        enlistmentDetails.setUserId(user);
        enlistmentDetails.setUserUuid(uuid);
        enlistmentDetails.setApplicationUuid(authService.generateUUId());
        enlistmentDetails.setApplicationNo(generateApplicationNo());
        enlistmentDetails.setClassOfContractor(dto.getClassOfContractor());
        enlistmentDetails.setApplicantName(trim(dto.getApplicantName()));
        enlistmentDetails.setDateOfBirth(dto.getDateOfBirth());
        enlistmentDetails.setFatherName(trimToNull(dto.getFatherName()));
        enlistmentDetails.setEnlistmentNumber(trim(dto.getEnlistmentNumber()));
        enlistmentDetails.setExpiryDate(dto.getExpiryDate());
        enlistmentDetails.setPanNumber(trim(dto.getPanNumber()));
        enlistmentDetails.setAadhaarNumber(trim(dto.getAadhaarNumber()));
        enlistmentDetails.setGstNumber(trimToNull(dto.getGstNumber()));
        enlistmentDetails.setIsOutsideTripura(Boolean.TRUE.equals(dto.getIsOutsideTripura()));
        enlistmentDetails.setMobileNumber(mobile);
        enlistmentDetails.setEmailAddress(normalizeEmail(dto.getEmailAddress()));

        try {
            enlistmentDetails = enlistmentDetailsRepository.save(enlistmentDetails);
            officeAddressRepository.save(buildOfficeAddressDetails(enlistmentDetails, dto.getOfficeAddress(), dto));
            bankDetailsRepository.save(buildBankDetails(enlistmentDetails, dto.getBankDetails()));
            createEnlistmentDocumentDraft(enlistmentDetails);
        } catch (DataIntegrityViolationException ex) {
            return ApiResponse.badRequest("PAN number already exists.");
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("applicationId", enlistmentDetails.getId());
        response.put("applicationNo", enlistmentDetails.getApplicationNo());

        return ApiResponse.created("Enlistment details saved in Draft successfully", response);
    }

    @Override
    public ResponseEntity<ApiResponse<Object>> getUserEnlistments(Long userId, String uuid) {
        Users user = authService.getUserDetails(userId, uuid);

        List<GetUserEnlistmentDTO> response = enlistmentDetailsRepository
                .findByUserId_IdAndUserUuid(user.getId(), uuid)
                .stream()
                .map(this::mapToGetUserEnlistmentDTO)
                .toList();

        return ApiResponse.success("User enlistments fetched successfully", response);
    }

    @Override
    @Transactional
    public ResponseEntity<ApiResponse<Object>> verifyEbgMobile(Long userId, String uuid, String dataJson) {
        VerifyMobileDTO dto = parseAndValidateFormRequest(dataJson);
        if (dto == null) {
            return ApiResponse.badRequest("Invalid JSON data", null);
        }

        Users user = authService.getUserDetails(userId, uuid);
        String mobile = normalizeIndianMobile(dto.getMobileNumber());
        return sendEnlistmentMobileOtp(user, mobile);
    }

    @Override
    @Transactional
    public ResponseEntity<ApiResponse<Object>> confirmEbgMobile(Long userId, String uuid, String dataJson) {
        VerifyMobileDTO dto = parseAndValidateFormRequest(dataJson);
        if (dto == null) {
            return ApiResponse.badRequest("Invalid JSON data", null);
        }

        String otp = dto.getOtp() == null ? null : dto.getOtp().trim();
        if (otp == null || otp.isBlank()) {
            return ApiResponse.badRequest("OTP is required");
        }

        Users user = authService.getUserDetails(userId, uuid);
        String mobile = normalizeIndianMobile(dto.getMobileNumber());
        return confirmEnlistmentMobileOtp(user, mobile, otp);
    }

    @Override
    @Transactional
    public ResponseEntity<ApiResponse<Object>> submitEnlistmentDocuments(Long userId, String uuid, String dataJson) {
        EnlistmentDocumentUploadDTO dto;
        try {
            dto = objectMapper.readValue(dataJson, EnlistmentDocumentUploadDTO.class);
        } catch (Exception e) {
            return ApiResponse.badRequest("Invalid JSON data", null);
        }

        Set<ConstraintViolation<EnlistmentDocumentUploadDTO>> violations = validator.validate(dto);
        if (!violations.isEmpty()) {
            return ApiResponse.badRequest(ValidationUtil.getFirstErrorMessage(violations));
        }

        Users user = authService.getUserDetails(userId, uuid);
        EnlistmentDetails enlistmentDetails = enlistmentDetailsRepository
                .findDraftByUserAndApplicationNo(user, uuid, dto.getApplicationId(), dto.getApplicationNo())
                .orElse(null);
        if (enlistmentDetails == null) {
            return ApiResponse.badRequest("Draft enlistment application not found.");
        }
        if (Boolean.TRUE.equals(enlistmentDetails.getIsSubmitted())) {
            return ApiResponse.badRequest("Form is already submitted.");
        }
        if (bankDetailsRepository.findByApplicationId_Id(enlistmentDetails.getId()).isEmpty()) {
            return ApiResponse.badRequest("Bank details are required before submitting documents.");
        }
        if (officeAddressRepository.findByApplicationId_Id(enlistmentDetails.getId()).isEmpty()) {
            return ApiResponse.badRequest("Office address details are required before submitting documents.");
        }

        EnlistmentDocument enlistmentDocument = enlistmentDocumentRepository
                .findByApplicationId_Id(enlistmentDetails.getId())
                .orElse(null);
        if (enlistmentDocument == null) {
            return ApiResponse.badRequest("Document UUIDs are not initialized. Save the draft first.");
        }

        try {
            EnlistmentDocumentType documentType = dto.getDocumentType();
            String documentUuid = null;
            String documentName = null;

            switch (documentType) {
                case PAN_CARD -> {
                    documentUuid = enlistmentDocument.getPanCardDocUuid();
                    documentName = "PAN card";
                }
                case AADHAAR_CARD -> {
                    documentUuid = enlistmentDocument.getAadhaarCardDocUuid();
                    documentName = "Aadhaar card";
                }
                case BANK_PASSBOOK -> {
                    documentUuid = enlistmentDocument.getBankDocumentUuid();
                    documentName = "Bank passbook";
                }
                case ENLISTMENT_DOCUMENT -> {
                    documentUuid = enlistmentDocument.getEnlistmentDocumentUuid();
                    documentName = "Enlistment document";
                }
            }

            String uploadedUuid = uploadEnlistmentDocument(
                    user,
                    enlistmentDetails,
                    dto.getBase64Document(),
                    documentName,
                    documentUuid
            );

            switch (documentType) {
                case PAN_CARD -> {
                    enlistmentDocument.setPanCardDocUuid(uploadedUuid);
                    enlistmentDetails.setPanCard(Boolean.TRUE);
                }
                case AADHAAR_CARD -> {
                    enlistmentDocument.setAadhaarCardDocUuid(uploadedUuid);
                    enlistmentDetails.setAadhaarCard(Boolean.TRUE);
                }
                case BANK_PASSBOOK -> {
                    enlistmentDocument.setBankDocumentUuid(uploadedUuid);
                    enlistmentDetails.setBankPassbook(Boolean.TRUE);
                }
                case ENLISTMENT_DOCUMENT -> {
                    enlistmentDocument.setEnlistmentDocumentUuid(uploadedUuid);
                    enlistmentDetails.setEnlistmentDocument(Boolean.TRUE);
                }
            }
            boolean allDocumentsUploaded = areAllEnlistmentDocumentsUploaded(enlistmentDetails);
            if (allDocumentsUploaded) {
                enlistmentDetails.setIsSubmitted(Boolean.TRUE);
                enlistmentDetails.setSubmittedOn(LocalDateTime.now());
            }
            enlistmentDetailsRepository.save(enlistmentDetails);
            enlistmentDocumentRepository.save(enlistmentDocument);

            return ApiResponse.created(allDocumentsUploaded ? "All documents uploaded successfully"
                    : "Document uploaded successfully");
        } catch (IllegalArgumentException ex) {
            return ApiResponse.badRequest(ex.getMessage());
        } catch (RuntimeException ex) {
            return ApiResponse.internalServerError(ex.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<ApiResponse<Object>> getEnlistmentDoc(Long userId, String uuid, String dataJson) {
        GetEnlistmentDocumentRequestDTO dto;
        try {
            dto = objectMapper.readValue(dataJson, GetEnlistmentDocumentRequestDTO.class);
        } catch (Exception e) {
            return ApiResponse.badRequest("Invalid JSON data", null);
        }

        Set<ConstraintViolation<GetEnlistmentDocumentRequestDTO>> violations = validator.validate(dto);
        if (!violations.isEmpty()) {
            return ApiResponse.badRequest(ValidationUtil.getFirstErrorMessage(violations));
        }

        Users user = authService.getUserDetails(userId, uuid);
        EnlistmentDetails enlistmentDetails = resolveEnlistmentForDocumentFetch(user, dto);
        if (enlistmentDetails == null) {
            return ApiResponse.badRequest("Enlistment application not found.");
        }

        EnlistmentDocument enlistmentDocument = enlistmentDocumentRepository
                .findByApplicationId_Id(enlistmentDetails.getId())
                .orElse(null);
        if (enlistmentDocument == null) {
            return ApiResponse.badRequest("Document UUIDs are not initialized. Save the draft first.");
        }

        if (dto.getUuid() == null ) {
            return ApiResponse.badRequest("document UUID is required");
        }

        String imageUUID = resolveEnlistmentImageUuid(enlistmentDocument, dto.getDocumentType());
        if (imageUUID == null || imageUUID.isBlank()) {
            return ApiResponse.badRequest("Requested document is not available");
        }

        GetImageDTO getImageDTO = new GetImageDTO(
                user.getId(),
                enlistmentDetails.getId(),
                enlistmentDetails.getApplicationUuid(),
                imageUUID
        );

        Response<Object> documentResponse;
        try {
            documentResponse = finClientDocument.getDocument(getImageDTO);
        } catch (RuntimeException ex) {
            return ApiResponse.internalServerError(ex.getMessage());
        }

        if (documentResponse == null) {
            return ApiResponse.badRequest("Document service returned no response");
        }
        if (!Boolean.TRUE.equals(documentResponse.getStatus())) {
            String message = documentResponse.getMessage() != null && !documentResponse.getMessage().isBlank()
                    ? documentResponse.getMessage()
                    : "Unable to fetch enlistment documents";
            return ApiResponse.badRequest(message);
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("documents", documentResponse.getData());

        return ApiResponse.success("Enlistment documents fetched successfully", response);
    }

    private EnlistmentDetails resolveEnlistmentForDocumentFetch(Users user, GetEnlistmentDocumentRequestDTO dto) {
        String applicationNo = trimToNull(dto.getApplicationNo());
        String applicationUuid = dto.getApplicationUuid();

        if (dto.getApplicationId() != null) {
            Optional<EnlistmentDetails> enlistmentDetails = enlistmentDetailsRepository.findById(dto.getApplicationId());
            if (enlistmentDetails.isPresent() && isOwnedByUser(enlistmentDetails.get(), user)) {
                return enlistmentDetails.get();
            }
        }

        if (applicationNo != null && applicationUuid != null) {
            Optional<EnlistmentDetails> enlistmentDetails = enlistmentDetailsRepository
                    .findByApplicationNoAndApplicationUuid(applicationNo, applicationUuid);
            if (enlistmentDetails.isPresent() && isOwnedByUser(enlistmentDetails.get(), user)) {
                return enlistmentDetails.get();
            }
        }

        if (applicationNo != null) {
            Optional<EnlistmentDetails> enlistmentDetails = enlistmentDetailsRepository.findByApplicationNo(applicationNo);
            if (enlistmentDetails.isPresent() && isOwnedByUser(enlistmentDetails.get(), user)) {
                return enlistmentDetails.get();
            }
        }

        if (applicationUuid != null) {
            Optional<EnlistmentDetails> enlistmentDetails = enlistmentDetailsRepository.findByApplicationUuid(applicationUuid);
            if (enlistmentDetails.isPresent() && isOwnedByUser(enlistmentDetails.get(), user)) {
                return enlistmentDetails.get();
            }
        }

        return null;
    }

    private boolean isOwnedByUser(EnlistmentDetails enlistmentDetails, Users user) {
        return enlistmentDetails.getUserId() != null
                && user.getId().equals(enlistmentDetails.getUserId().getId());
    }

    private String resolveEnlistmentImageUuid(EnlistmentDocument enlistmentDocument, EnlistmentDocumentType documentType) {
        if (documentType == null) {
            return null;
        }

        return switch (documentType) {
            case PAN_CARD -> enlistmentDocument.getPanCardDocUuid();
            case AADHAAR_CARD -> enlistmentDocument.getAadhaarCardDocUuid();
            case BANK_PASSBOOK -> enlistmentDocument.getBankDocumentUuid();
            case ENLISTMENT_DOCUMENT -> enlistmentDocument.getEnlistmentDocumentUuid();
        };
    }

    private void normalizeEnlistmentDetails(EnlistmentDetailsDTO dto) {
        dto.setApplicantName(trim(dto.getApplicantName()));
        dto.setFatherName(trimToNull(dto.getFatherName()));
        dto.setEnlistmentNumber(trim(dto.getEnlistmentNumber()));
        dto.setPanNumber(uppercaseTrim(dto.getPanNumber()));
        dto.setAadhaarNumber(trim(dto.getAadhaarNumber()));
        dto.setGstNumber(uppercaseTrimToNull(dto.getGstNumber()));
        dto.setMobileNumber(trim(dto.getMobileNumber()));
        dto.setEmailAddress(trimToNull(dto.getEmailAddress()));

        officeAddressService.normalizeOfficeAddress(dto.getOfficeAddress(), Boolean.TRUE.equals(dto.getIsOutsideTripura()));

        if (dto.getBankDetails() != null) {
            dto.getBankDetails().setAccountNumber(trimToNull(dto.getBankDetails().getAccountNumber()));
            dto.getBankDetails().setConfirmAccountNumber(trimToNull(dto.getBankDetails().getConfirmAccountNumber()));
            dto.getBankDetails().setIfscCode(uppercaseTrim(dto.getBankDetails().getIfscCode()));
            dto.getBankDetails().setBankBranchName(trimToNull(dto.getBankDetails().getBankBranchName()));
            dto.getBankDetails().setAccountHolderName(trimToNull(dto.getBankDetails().getAccountHolderName()));
        }
    }

    private EnlistmentOfficeAddressDetails buildOfficeAddressDetails(EnlistmentDetails enlistmentDetails,
                                                                     OfficeAddressDTO officeAddressDTO,
                                                                     EnlistmentDetailsDTO dto) {
        EnlistmentOfficeAddressDetails officeAddressDetails = new EnlistmentOfficeAddressDetails();
        officeAddressDetails.setApplicationId(enlistmentDetails);
        officeAddressDetails.setApplicationUuid(enlistmentDetails.getApplicationUuid());
        officeAddressDetails.setApplicationNo(enlistmentDetails.getApplicationNo());
        officeAddressService.populateOfficeAddressFields(officeAddressDetails, officeAddressDTO, Boolean.TRUE.equals(dto.getIsOutsideTripura()));
        return officeAddressDetails;
    }

    private BankDetails buildBankDetails(EnlistmentDetails enlistmentDetails, BankDetailsDTO bankDetailsDTO) {
        BankDetails bankDetails = new BankDetails();
        MasterBankDTO masterBank = finClientService.getBankId(bankDetailsDTO.getBankId());
        bankDetails.setApplicationId(enlistmentDetails);
        bankDetails.setApplicationUuid(enlistmentDetails.getApplicationUuid());
        bankDetails.setApplicationNo(enlistmentDetails.getApplicationNo());
        bankDetails.setBankId(masterBank.getId());
        bankDetails.setBankName(masterBank.getBankName());
        bankDetails.setBankAccountNumber(trimToNull(bankDetailsDTO.getAccountNumber()));
        bankDetails.setIfscCode(uppercaseTrim(bankDetailsDTO.getIfscCode()));
        bankDetails.setBankBranchName(trimToNull(bankDetailsDTO.getBankBranchName()));
        bankDetails.setAccountHolderName(trimToNull(bankDetailsDTO.getAccountHolderName()));
        bankDetails.setIsVerified(Boolean.FALSE);
        return bankDetails;
    }

    private ResponseEntity<ApiResponse<Object>> sendEnlistmentMobileOtp(Users user, String mobile) {
        String keySuffix = enlistmentMobileOtpKeySuffix(user, mobile);
        String lastSentKey = Constants.EBG_ENLISTMENT_MOBILE_OTP_LAST_SENT + keySuffix;
        if (redis.opsForValue().get(lastSentKey) != null) {
            Long ttl = redis.getExpire(lastSentKey, TimeUnit.SECONDS);
            return ApiResponse.badRequest(
                    ttl != null && ttl > 0
                            ? "Please wait " + ttl + "s before requesting another OTP"
                            : "Please wait before requesting another OTP");
        }

        String otp = commonUtilityService.generateOTP();
        String otpKey = Constants.EBG_ENLISTMENT_MOBILE_OTP + keySuffix;
        String verifiedKey = Constants.EBG_ENLISTMENT_MOBILE_VERIFIED + keySuffix;

        redis.delete(verifiedKey);
        redis.opsForValue().set(otpKey, authService.sha256(otp), smsProps.getOtpTtlMinutes(), TimeUnit.MINUTES);

        try {
            smsClient.sendWhatsapp(mobile, otp);
        } catch (RuntimeException ex) {
            redis.delete(otpKey);
            throw ex;
        }

        redis.opsForValue().set(lastSentKey, "1", smsProps.getResendCooldownSeconds(), TimeUnit.SECONDS);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("mobileNumber", authService.maskMobile(mobile));
        response.put("expiresInMinutes", smsProps.getOtpTtlMinutes());

        return ApiResponse.success("OTP sent to your mobile", response);
    }

    private ResponseEntity<ApiResponse<Object>> confirmEnlistmentMobileOtp(Users user, String mobile, String otp) {
        String keySuffix = enlistmentMobileOtpKeySuffix(user, mobile);
        String otpKey = Constants.EBG_ENLISTMENT_MOBILE_OTP + keySuffix;
        String attemptsKey = Constants.EBG_ENLISTMENT_MOBILE_OTP_ATTEMPTS + keySuffix;
        String verifiedKey = Constants.EBG_ENLISTMENT_MOBILE_VERIFIED + keySuffix;

        ResponseEntity<ApiResponse<Object>> otpStateResponse =
                commonUtilityService.validateOtpState(otpKey, attemptsKey, smsProps.getMaxAttempts());
        if (otpStateResponse != null) {
            return otpStateResponse;
        }

        String storedOtpHash = redis.opsForValue().get(otpKey);
        assert storedOtpHash != null;
        if (!storedOtpHash.equals(authService.sha256(otp))) {
            commonUtilityService.incrementOtpAttempts(attemptsKey, smsProps.getAttemptsTtlMinutes());
            return ApiResponse.badRequest("Invalid OTP");
        }

        redis.delete(otpKey);
        redis.delete(attemptsKey);
        redis.opsForValue().set(verifiedKey, "1", Constants.VERIFIED_TTL_MIN, TimeUnit.MINUTES);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("mobileNumber", authService.maskMobile(mobile));
        response.put("verified", true);

        return ApiResponse.success("Mobile number verified successfully", response);
    }

    private void createEnlistmentDocumentDraft(EnlistmentDetails enlistmentDetails) {
        EnlistmentDocument existing = enlistmentDocumentRepository
                .findByApplicationId_Id(enlistmentDetails.getId())
                .orElse(null);
        if (existing != null) {
            return;
        }

        EnlistmentDocument enlistmentDocument = new EnlistmentDocument();
        enlistmentDocument.setApplicationId(enlistmentDetails);
        enlistmentDocument.setApplicationUuid(enlistmentDetails.getApplicationUuid());
        enlistmentDocument.setApplicationNo(enlistmentDetails.getApplicationNo());
        enlistmentDocument.setPanCardDocUuid(authService.generateUUId());
        enlistmentDocument.setAadhaarCardDocUuid(authService.generateUUId());
        enlistmentDocument.setBankDocumentUuid(authService.generateUUId());
        enlistmentDocument.setEnlistmentDocumentUuid(authService.generateUUId());
        enlistmentDocumentRepository.save(enlistmentDocument);
    }

    private String uploadEnlistmentDocument(Users user, EnlistmentDetails enlistmentDetails, String base64Document,
                                            String documentLabel, String expectedDocumentUuid) {
        if (base64Document == null || base64Document.isBlank()) {
            throw new IllegalArgumentException(documentLabel + " file is required");
        }

        ImageDTO dto = ImageDTO.builder()
                .userId(user.getId())
                .applicationId(enlistmentDetails.getId())
                .applicationUUID(enlistmentDetails.getApplicationUuid())
                .contentType("Document")
                .fileName(documentLabel)
                .fileUUID(expectedDocumentUuid)
                .base64(base64Document.trim())
                .build();

        Response<Object> response;
        try {
            response = finClientDocument.uploadDocument(dto);
        } catch (RuntimeException ex) {
            throw new IllegalStateException(documentLabel + " upload failed", ex);
        }

        if (response == null || !Boolean.TRUE.equals(response.getStatus())) {
            String message = response != null && response.getMessage() != null && !response.getMessage().isBlank()
                    ? response.getMessage()
                    : documentLabel + " upload failed";
            throw new IllegalStateException(message);
        }

        return expectedDocumentUuid;
    }

    private boolean areAllEnlistmentDocumentsUploaded(EnlistmentDetails enlistmentDetails) {
        return Boolean.TRUE.equals(enlistmentDetails.getPanCard())
                && Boolean.TRUE.equals(enlistmentDetails.getAadhaarCard())
                && Boolean.TRUE.equals(enlistmentDetails.getBankPassbook())
                && Boolean.TRUE.equals(enlistmentDetails.getEnlistmentDocument());
    }

    private String uppercaseTrim(String value) {
        return value == null ? null : value.trim().toUpperCase(Locale.ROOT);
    }

    private String uppercaseTrimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim().toUpperCase(Locale.ROOT);
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }

    private String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private String normalizeEmail(String email) {
        String trimmed = trimToNull(email);
        return trimmed == null ? null : trimmed.toLowerCase(Locale.ROOT);
    }

    private String enlistmentMobileOtpKeySuffix(Users user, String mobile) {
        return user.getId() + ":" + user.getUserId() + ":" + mobile;
    }

    private String normalizeIndianMobile(String mobile) {
        if (mobile == null) {
            throw new IllegalArgumentException("Mobile number is required");
        }
        String normalized = mobile.trim();
        if (normalized.startsWith("+91")) {
            normalized = normalized.substring(3);
        }
        if (normalized.startsWith("0")) {
            normalized = normalized.substring(1);
        }
        if (!normalized.matches("^[6-9][0-9]{9}$")) {
            throw new IllegalArgumentException("Enter valid 10-digit mobile number");
        }
        return normalized;
    }

    private VerifyMobileDTO parseAndValidateFormRequest(String dataJson) {
        final VerifyMobileDTO req;
        try {
            req = objectMapper.readValue(dataJson, VerifyMobileDTO.class);
        } catch (Exception e) {
            return null;
        }

        Set<ConstraintViolation<VerifyMobileDTO>> violations = validator.validate(req);
        if (!violations.isEmpty()) {
            throw new IllegalArgumentException(ValidationUtil.getFirstErrorMessage(violations));
        }
        return req;
    }

    private String generateApplicationNo() {
        String timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        int suffix = ThreadLocalRandom.current().nextInt(1000, 10000);
        return "ENL-" + timestamp + "-" + suffix;
    }

    private GetUserEnlistmentDTO mapToGetUserEnlistmentDTO(EnlistmentDetails entity) {
        GetUserEnlistmentDTO dto = new GetUserEnlistmentDTO();
        dto.setApplicationId(entity.getId());
        dto.setApplicationUuid(entity.getApplicationUuid());
        dto.setApplicationNo(entity.getApplicationNo());
        dto.setVendorCode(entity.getVendorCode());
        dto.setClassOfContractor(entity.getClassOfContractor());
        dto.setClassOfContractorName(resolveClassOfContractorName(entity.getClassOfContractor()));
        dto.setEnlistmentNumber(entity.getEnlistmentNumber());
        dto.setExpiryDate(entity.getExpiryDate());
        dto.setApplicantName(entity.getApplicantName());
        dto.setDateOfBirth(entity.getDateOfBirth());
        dto.setFatherName(entity.getFatherName());
        dto.setPanNumber(entity.getPanNumber());
        dto.setGstNumber(entity.getGstNumber());
        dto.setMobileNumber(entity.getMobileNumber());
        dto.setEmailAddress(entity.getEmailAddress());
        dto.setIsOutsideTripura(entity.getIsOutsideTripura());
        dto.setPanCard(entity.getPanCard());
        dto.setAadhaarCard(entity.getAadhaarCard());
        dto.setBankPassbook(entity.getBankPassbook());
        dto.setEnlistmentDocument(entity.getEnlistmentDocument());
        dto.setSubmitted(entity.getIsSubmitted());
        dto.setSubmittedOn(entity.getSubmittedOn());
        dto.setIsVerified(entity.getIsVerified());
        dto.setVerifiedBy(entity.getVerifierName());
        dto.setVerifiedOn(entity.getVerifiedOn());
        dto.setRemarks(entity.getRemarks());
        dto.setApplicationStatus(entity.getApplicationStatus());
        dto.setOfficeAddress(mapOfficeAddress(entity.getId()));
        dto.setBankDetails(mapBankDetails(entity.getId()));
        dto.setDocuments(mapEnlistmentDocument(entity.getId()));
        return dto;
    }

    private String resolveClassOfContractorName(Long classOfContractor) {
        if (classOfContractor == null) {
            return null;
        }
        return finClientService.getClassById(classOfContractor).getName();
    }

    private OfficeAddressExtendDTO mapOfficeAddress(Long applicationId) {
        Optional<EnlistmentOfficeAddressDetails> officeAddress = officeAddressRepository.findByApplicationId_Id(applicationId);
        if (officeAddress.isEmpty()) {
            return null;
        }

        EnlistmentOfficeAddressDetails entity = officeAddress.get();
        OfficeAddressExtendDTO dto = new OfficeAddressExtendDTO();
        dto.setStateLgdCode(entity.getStateLgd());
        dto.setDistrictLgdCode(entity.getDistrictLgd());
        dto.setSubDistrictLgdCode(entity.getSubDivisionId());
        dto.setLocationType(entity.getLocationType());
        dto.setBlock(entity.getBlockName());
        dto.setMunicipalityCorporation(entity.getMunicipalCorporationName());
        dto.setMunicipality(entity.getMunicipalityName());
        dto.setNagarPanchayat(entity.getNagarPanchayatName());
        dto.setAdcBlock(entity.getAdcBlockName());
        dto.setVillageCouncil(entity.getVillageCouncilName());
        dto.setWard(entity.getWardName());
        dto.setGramPanchayat(entity.getGramPanchayatName());
        dto.setHabitatAreaHouse(entity.getHabitation());
        dto.setPoliceStation(entity.getPoliceStationName());
        dto.setPostOffice(entity.getPostOfficeName());
        dto.setTownVillageWard(entity.getTownVillageWardNo());
        dto.setFlatStreetArea(entity.getFlatNoStreetNo());
        dto.setPinCode(entity.getPinCode());
        dto.setAddressSame(Boolean.TRUE.equals(entity.getIsHeadOfficeSameAsRegdOffice()));
        dto.setHeadOfficeAddress(entity.getHeadOfficeAddress());
        dto.setStateName(resolveStateName(entity.getStateLgd()));
        dto.setDistrictName(resolveDistrictName(entity.getStateLgd(), entity.getDistrictLgd()));
        dto.setSubDistrictName(resolveSubDistrictName(entity.getSubDivisionId()));
        dto.setLocationTypeName(resolveLocationTypeName(entity.getLocationType()));
        return dto;
    }

    private GetBankDetailsDTO mapBankDetails(Long applicationId) {
        Optional<BankDetails> bankDetails = bankDetailsRepository.findByApplicationId_Id(applicationId);
        if (bankDetails.isEmpty()) {
            return null;
        }

        BankDetails entity = bankDetails.get();
        GetBankDetailsDTO dto = new GetBankDetailsDTO();
        dto.setBankId(entity.getBankId());
        dto.setBankName(entity.getBankName());
        dto.setAccountNumber(entity.getBankAccountNumber());
        dto.setIfscCode(entity.getIfscCode());
        dto.setBankBranchName(entity.getBankBranchName());
        dto.setAccountHolderName(entity.getAccountHolderName());
        return dto;
    }

    private GetEnlistmentDocumentDTO mapEnlistmentDocument(Long applicationId) {
        Optional<EnlistmentDocument> enlistmentDocument = enlistmentDocumentRepository.findByApplicationId_Id(applicationId);
        if (enlistmentDocument.isEmpty()) {
            return null;
        }

        EnlistmentDocument entity = enlistmentDocument.get();
        GetEnlistmentDocumentDTO dto = new GetEnlistmentDocumentDTO();
        dto.setBankDocumentUuid(entity.getBankDocumentUuid());
        dto.setAadhaarCardDocUuid(entity.getAadhaarCardDocUuid());
        dto.setPanCardDocUuid(entity.getPanCardDocUuid());
        dto.setEnlistmentDocumentUuid(entity.getEnlistmentDocumentUuid());
        return dto;
    }

    private String resolveStateName(Long stateLgd) {
        if (stateLgd == null) {
            return null;
        }
        return finClientService.stateLgd(stateLgd).getStateName();
    }

    private String resolveDistrictName(Long stateLgd, Long districtLgd) {
        if (stateLgd == null || districtLgd == null) {
            return null;
        }
        return finClientService.districtLgd(stateLgd, districtLgd).getDistrictName();
    }

    private String resolveSubDistrictName(Long subDistrictLgd) {
        if (subDistrictLgd == null) {
            return null;
        }
        return finClientService.subDistrictLgd(subDistrictLgd).getSubDistrictEnglishName();
    }

    private String resolveLocationTypeName(Long locationType) {
        if (locationType == null) {
            return null;
        }
        return finClientService.getLocationTypeById(locationType).getLocationTypeName();
    }

    @Override
    @Transactional
    public Object enlistmentStatusUpdate(EnlistmentStatusDTO dto) {
        if (dto == null) {
            return ApiResponse.badRequest("Request body is required");
        }

        String applicationNo = trimToNull(dto.getApplicationNo());
        String applicationUuid = trimToNull(dto.getApplicationUUID());
        String applicationStatus = trimToNull(dto.getApplicationStatus());

        if (applicationStatus == null) {
            return ApiResponse.badRequest("Application status is required");
        }
        if (dto.getApplicationId() == null && applicationNo == null && applicationUuid == null) {
            return ApiResponse.badRequest("Application identifier is required");
        }

        EnlistmentDetails enlistmentDetails = resolveEnlistmentForStatusUpdate(dto, applicationNo, applicationUuid);

        if (applicationNo != null && !applicationNo.equals(enlistmentDetails.getApplicationNo())) {
            return ApiResponse.badRequest("Application number does not match the selected enlistment");
        }
        if (applicationUuid != null && !applicationUuid.equals(enlistmentDetails.getApplicationUuid())) {
            return ApiResponse.badRequest("Application UUID does not match the selected enlistment");
        }

        enlistmentDetails.setApplicationStatus(applicationStatus);
        if (dto.getIsVerified() != null) {
            enlistmentDetails.setIsVerified(dto.getIsVerified());
        }
        if (dto.getVerifierId() != null) {
            enlistmentDetails.setVerifierId(dto.getVerifierId());
        }
        if (dto.getVerifierName() != null) {
            enlistmentDetails.setVerifierName(trimToNull(dto.getVerifierName()));
        }
        if (dto.getVerifiedDate() != null) {
            enlistmentDetails.setVerifiedOn(dto.getVerifiedDate());
        }
        if (dto.getRemarks() != null) {
            enlistmentDetails.setRemarks(trimToNull(dto.getRemarks()));
        }
        if (dto.getVendorId() != null) {
            enlistmentDetails.setVendorCode(trimToNull(dto.getVendorId()));
        }

        enlistmentDetailsRepository.save(enlistmentDetails);

        return ApiResponse.success("Enlistment status updated successfully");
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<ApiResponse<Object>> getEnlistmentPendingList(Long userId, String uuid) {
        return buildEnlistmentStatusList(userId, uuid, "PENDING", "Pending enlistments fetched successfully");
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<ApiResponse<Object>> getEnlistmentApprovedList(Long userId, String uuid) {
        return buildEnlistmentStatusList(userId, uuid, "APPROVED", "Approved enlistments fetched successfully");
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<ApiResponse<Object>> getEnlistmentRejectedList(Long userId, String uuid) {
        return buildEnlistmentStatusList(userId, uuid, "REJECTED", "Rejected enlistments fetched successfully");
    }

    private ResponseEntity<ApiResponse<Object>> buildEnlistmentStatusList(Long userId,
                                                                          String uuid,
                                                                          String status,
                                                                          String successMessage) {
        Users user = authService.getUserDetails(userId, uuid);
        List<GetUserEnlistmentDTO> response = enlistmentDetailsRepository
                .findByUserAndStatus(user.getId(), uuid, status)
                .stream()
                .map(this::mapToGetUserEnlistmentDTO)
                .toList();

        return ApiResponse.success(successMessage, response);
    }

    private EnlistmentDetails resolveEnlistmentForStatusUpdate(EnlistmentStatusDTO dto, String applicationNo,
                                                               String applicationUuid) {
        if (dto.getApplicationId() != null) {
            EnlistmentDetails enlistmentDetails = enlistmentDetailsRepository.findById(dto.getApplicationId())
                    .orElseThrow(() -> new IllegalArgumentException("Enlistment application not found"));

            if (applicationNo != null && !applicationNo.equals(enlistmentDetails.getApplicationNo())) {
                throw new IllegalArgumentException("Application number does not match the selected enlistment");
            }
            if (applicationUuid != null && !applicationUuid.equals(enlistmentDetails.getApplicationUuid())) {
                throw new IllegalArgumentException("Application UUID does not match the selected enlistment");
            }

            return enlistmentDetails;
        }

        if (applicationNo != null && applicationUuid != null) {
            return enlistmentDetailsRepository.findByApplicationNoAndApplicationUuid(applicationNo, applicationUuid)
                    .orElseThrow(() -> new IllegalArgumentException("Enlistment application not found"));
        }

        if (applicationNo != null) {
            return enlistmentDetailsRepository.findByApplicationNo(applicationNo)
                    .orElseThrow(() -> new IllegalArgumentException("Enlistment application not found"));
        }

        if (applicationUuid != null) {
            return enlistmentDetailsRepository.findByApplicationUuid(applicationUuid)
                    .orElseThrow(() -> new IllegalArgumentException("Enlistment application not found"));
        }

        throw new IllegalArgumentException("Enlistment application not found");
    }
}

