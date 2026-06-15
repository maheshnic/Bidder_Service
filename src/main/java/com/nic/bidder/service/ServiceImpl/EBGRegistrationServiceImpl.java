package com.nic.bidder.service.ServiceImpl;

import com.nic.bidder.service.Component.SmsGatewayClient;
import com.nic.bidder.service.Component.SmsProperties;
import com.nic.bidder.service.Config.Constants;
import com.nic.bidder.service.DTO.CoreDetails.*;
import com.nic.bidder.service.DTO.Enlistment.OfficeAddressExtendDTO;
import com.nic.bidder.service.DTO.VerifyMobileDTO;
import com.nic.bidder.service.Entity.Application.ApplicationCoreDetails;
import com.nic.bidder.service.Entity.Application.OfficeAddressDetails;
import com.nic.bidder.service.Entity.Application.PowerOfAttorneyDetails;
import com.nic.bidder.service.Entity.Users;
import com.nic.bidder.service.Exception.BadRequestException;

import com.nic.bidder.service.Repository.Application.OfficeAddressDetailsRepository;
import com.nic.bidder.service.Repository.Application.PowerOfAttorneyDetailsRepository;
import com.nic.bidder.service.Response.ApiResponse;
import com.nic.bidder.service.Service.*;
import com.nic.bidder.service.Repository.Application.ApplicationCoreDetailsRepository;
import com.nic.bidder.service.Util.ValidationUtil;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DataIntegrityViolationException;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class EBGRegistrationServiceImpl implements EBGRegistrationService {

    private final ApplicationCoreDetailsRepository applicationCoreDetailsRepository;
    private final PowerOfAttorneyDetailsRepository powerOfAttorneyDetailsRepository;
    private final OfficeAddressDetailsRepository officeAddressDetailsRepository;
    private final EBGEnlistmentService ebgEnlistmentService;
    private final AuthService authService;
    private final FinClientService finClientService;
    private final CommonUtilityService commonUtilityService;
    private final CommonOfficeAddressService officeAddressService;
    private final StringRedisTemplate redis;
    private final SmsProperties smsProps;
    private final SmsGatewayClient smsClient;
    private final ObjectMapper objectMapper;
    private final Validator validator;

    @Override
    @Transactional
    public ResponseEntity<ApiResponse<Object>> applicationCoreDetails(Long userId, String uuid, String dataJson) {
        ApplicationCoreDetailsDTO dto;
        try {
            dto = objectMapper.readValue(dataJson, ApplicationCoreDetailsDTO.class);
        } catch (Exception ex) {
            return ApiResponse.badRequest("Invalid JSON data", null);
        }

        normalizeApplicationCoreDetails(dto);

        if (!Boolean.TRUE.equals(dto.getHasPowerOfAttorney())) {
            dto.setPowerOfAttorney(null);
        }

        Set<ConstraintViolation<ApplicationCoreDetailsDTO>> violations = validator.validate(dto);
        if (!violations.isEmpty()) {
            return ApiResponse.badRequest(ValidationUtil.getFirstErrorMessage(violations));
        }

        Users user = authService.getUserDetails(userId, uuid);
        String mobile = normalizeIndianMobile(dto.getMobileNumber());
        String verifiedKey = Constants.EBG_MOBILE_VERIFIED + ebgMobileOtpKeySuffix(user, mobile);
        if (redis.opsForValue().get(verifiedKey) == null) {
            return ApiResponse.badRequest("Mobile number is not verified. Please verify OTP first.");
        }

        if (dto.getEntityDetails() == null) {
            return ApiResponse.badRequest("Entity details are required.");
        }
        if (dto.getOfficeAddress() == null) {
            return ApiResponse.badRequest("Office address details are required.");
        }
        if (Boolean.TRUE.equals(dto.getHasPowerOfAttorney()) && dto.getPowerOfAttorney() == null) {
            return ApiResponse.badRequest("Power of attorney details are required.");
        }
        ResponseEntity<ApiResponse<Object>> officeValidationResponse = officeAddressService
                .validateOfficeAddress(dto.getOfficeAddress(), Boolean.TRUE.equals(dto.getIsOutsideTripura()));
        if (officeValidationResponse != null) {
            return officeValidationResponse;
        }

        if (applicationCoreDetailsRepository.existsByPanNumberIgnoreCase(dto.getPanNumber())) {
            return ApiResponse.badRequest("PAN number already exists.");
        }

        Long classOfContractorId = finClientService.getClassById(dto.getClassOfContractor()).getId();
        Long natureOfEntityId = finClientService.getNatureOfEntityById(dto.getNatureOfEntity()).getId();
        EntityDetailsDTO entityDetails = dto.getEntityDetails();
        boolean isIndividualEntity = isIndividualEntity(natureOfEntityId);

        if (isIndividualEntity) {
            if (entityDetails.getAppliedAs() == null) {
                return ApiResponse.badRequest("Applied as is required for Individual entity.");
            }
            if (isBlank(entityDetails.getTradeLicenceNo())) {
                return ApiResponse.badRequest("Trade licence number is required for Individual entity.");
            }
        } else {
            if (isBlank(entityDetails.getRegistrationNo())) {
                return ApiResponse.badRequest("Registration number is required for this entity type.");
            }
        }

        ApplicationCoreDetails applicationCoreDetails = new ApplicationCoreDetails();
        applicationCoreDetails.setUserId(user);
        applicationCoreDetails.setUserUuid(uuid);
        applicationCoreDetails.setApplicationUuid(authService.generateUUId());
        applicationCoreDetails.setApplicationNo(generateApplicationNo());
        applicationCoreDetails.setClassOfContractor(classOfContractorId);
        applicationCoreDetails.setApplicantName(trim(dto.getApplicantName()));
        applicationCoreDetails.setDateOfBirth(dto.getDateOfBirth());
        applicationCoreDetails.setFatherName(trimToNull(dto.getFatherName()));
        applicationCoreDetails.setPanNumber(trim(dto.getPanNumber()));
        applicationCoreDetails.setNatureOfEntity(natureOfEntityId);
        applicationCoreDetails.setContractorOrFirmName(trim(entityDetails.getContractorOrFirmName()));
        applicationCoreDetails.setAppliedAs(isIndividualEntity
                ? finClientService.getAppliedAsById(entityDetails.getAppliedAs()).getId()
                : null);
        applicationCoreDetails
                .setTradeLicenceNo(isIndividualEntity ? trimToNull(entityDetails.getTradeLicenceNo()) : null);
        applicationCoreDetails.setGstNumber(trimToNull(dto.getGstNumber()));
        applicationCoreDetails
                .setRegistrationNo(isIndividualEntity ? null : trimToNull(entityDetails.getRegistrationNo()));
        applicationCoreDetails.setIsOutsideTripura(Boolean.TRUE.equals(dto.getIsOutsideTripura()));
        applicationCoreDetails.setHasPowerOfAttorney(Boolean.TRUE.equals(dto.getHasPowerOfAttorney()));
        applicationCoreDetails.setMobileNumber(mobile);
        applicationCoreDetails.setEmailAddress(normalizeEmail(dto.getEmailAddress()));

        try {
            applicationCoreDetails = applicationCoreDetailsRepository.save(applicationCoreDetails);
            officeAddressDetailsRepository
                    .save(buildOfficeAddressDetails(applicationCoreDetails, dto.getOfficeAddress(), dto));
            if (Boolean.TRUE.equals(dto.getHasPowerOfAttorney())) {
                powerOfAttorneyDetailsRepository
                        .save(buildPowerOfAttorneyDetails(applicationCoreDetails, dto.getPowerOfAttorney()));
            }
        } catch (DataIntegrityViolationException ex) {
            return ApiResponse.badRequest("PAN number already exists.");
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("applicationNo", applicationCoreDetails.getApplicationNo());

        return ApiResponse.created("Application core details saved in Draft successfully", response);
    }

    private void normalizeApplicationCoreDetails(ApplicationCoreDetailsDTO dto) {
        dto.setApplicantName(trim(dto.getApplicantName()));
        dto.setFatherName(trimToNull(dto.getFatherName()));
        dto.setPanNumber(uppercaseTrim(dto.getPanNumber()));
        dto.setGstNumber(uppercaseTrimToNull(dto.getGstNumber()));
        dto.setMobileNumber(trim(dto.getMobileNumber()));
        dto.setEmailAddress(trimToNull(dto.getEmailAddress()));

        if (dto.getEntityDetails() != null) {
            dto.getEntityDetails().setContractorOrFirmName(trim(dto.getEntityDetails().getContractorOrFirmName()));
            dto.getEntityDetails().setRegistrationNo(trimToNull(dto.getEntityDetails().getRegistrationNo()));
            dto.getEntityDetails().setTradeLicenceNo(trimToNull(dto.getEntityDetails().getTradeLicenceNo()));
        }

        officeAddressService.normalizeOfficeAddress(dto.getOfficeAddress(),
                Boolean.TRUE.equals(dto.getIsOutsideTripura()));

        if (dto.getPowerOfAttorney() != null) {
            dto.getPowerOfAttorney()
                    .setPowerOfAttorneyName(trimToNull(dto.getPowerOfAttorney().getPowerOfAttorneyName()));
            dto.getPowerOfAttorney().setLiabilities(trimToNull(dto.getPowerOfAttorney().getLiabilities()));
            dto.getPowerOfAttorney()
                    .setRegistrationNumber(trimToNull(dto.getPowerOfAttorney().getRegistrationNumber()));
            dto.getPowerOfAttorney().setNationality(trimToNull(dto.getPowerOfAttorney().getNationality()));
        }
    }

    private OfficeAddressDetails buildOfficeAddressDetails(ApplicationCoreDetails applicationCoreDetails,
            OfficeAddressDTO officeAddressDTO,
            ApplicationCoreDetailsDTO dto) {
        OfficeAddressDetails officeAddressDetails = new OfficeAddressDetails();
        officeAddressDetails.setApplicationId(applicationCoreDetails);
        officeAddressDetails.setApplicationUuid(applicationCoreDetails.getApplicationUuid());
        officeAddressDetails.setApplicationNo(applicationCoreDetails.getApplicationNo());
        officeAddressService.populateOfficeAddressFields(officeAddressDetails, officeAddressDTO,
                Boolean.TRUE.equals(dto.getIsOutsideTripura()));
        return officeAddressDetails;
    }

    private PowerOfAttorneyDetails buildPowerOfAttorneyDetails(ApplicationCoreDetails applicationCoreDetails,
            PowerOfAttorneyDTO powerOfAttorneyDTO) {
        PowerOfAttorneyDetails powerOfAttorneyDetails = new PowerOfAttorneyDetails();
        powerOfAttorneyDetails.setApplicationId(applicationCoreDetails);
        powerOfAttorneyDetails.setApplicationUuid(applicationCoreDetails.getApplicationUuid());
        powerOfAttorneyDetails.setApplicationNo(applicationCoreDetails.getApplicationNo());

        powerOfAttorneyDetails.setAttorneyHolderName(trimToNull(powerOfAttorneyDTO.getPowerOfAttorneyName()));
        powerOfAttorneyDetails.setLiabilities(trimToNull(powerOfAttorneyDTO.getLiabilities()));
        powerOfAttorneyDetails.setRegistrationNo(trimToNull(powerOfAttorneyDTO.getRegistrationNumber()));
        powerOfAttorneyDetails.setNationalityName(trimToNull(powerOfAttorneyDTO.getNationality()));
        return powerOfAttorneyDetails;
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

    private boolean isIndividualEntity(Long natureOfEntityId) {
        return Long.valueOf(1L).equals(natureOfEntityId);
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

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private boolean isBlank(Long value) {
        return value == null;
    }

    private String normalizeEmail(String email) {
        String trimmed = trimToNull(email);
        return trimmed == null ? null : trimmed.toLowerCase(Locale.ROOT);
    }

    private String generateApplicationNo() {
        String timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        int suffix = ThreadLocalRandom.current().nextInt(1000, 10000);
        return "APP" + timestamp + suffix;
    }

    @Override
    @Transactional
    public ResponseEntity<ApiResponse<Object>> verifyEbgMobile(Long userId, String uuid, String dataJson) {
        VerifyMobileDTO dto = parseAndValidateFormRequest(dataJson);

        Users user = authService.getUserDetails(userId, uuid);
        String mobile = normalizeIndianMobile(dto.getMobileNumber());
        return sendEbgMobileOtp(user, mobile);
    }

    @Override
    @Transactional
    public ResponseEntity<ApiResponse<Object>> confirmEbgMobile(Long userId, String uuid, String dataJson) {
        VerifyMobileDTO dto = parseAndValidateFormRequest(dataJson);

        String otp = dto.getOtp() == null ? null : dto.getOtp().trim();
        if (otp == null || otp.isBlank()) {
            return ApiResponse.badRequest("OTP is required");
        }

        Users user = authService.getUserDetails(userId, uuid);
        String mobile = normalizeIndianMobile(dto.getMobileNumber());
        return confirmEbgMobileOtp(user, mobile, otp);
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<ApiResponse<List<GetUserApplicationDetailsDTO>>> getClassIIV(Long userId, String uuid) {
        Users user = authService.getUserDetails(userId, uuid);

        List<GetUserApplicationDetailsDTO> response = applicationCoreDetailsRepository
                .findByUserAndUserUuid(user, uuid)
                .stream()
                .map(this::mapToClassIIVResponse)
                .toList();

        return ApiResponse.success("Class I-IV details fetched successfully", response);
    }

    private GetUserApplicationDetailsDTO mapToClassIIVResponse(ApplicationCoreDetails details) {
        GetUserApplicationDetailsDTO dto = new GetUserApplicationDetailsDTO();
        dto.setApplicationId(details.getId());
        dto.setApplicationUuid(details.getApplicationUuid());
        dto.setApplicationNo(details.getApplicationNo());
        dto.setClassOfContractor(details.getClassOfContractor());
        dto.setClassOfContractorName(ebgEnlistmentService.resolveClassOfContractorName(details.getClassOfContractor()));
        dto.setApplicantName(details.getApplicantName());
        dto.setDateOfBirth(details.getDateOfBirth());
        dto.setFatherName(details.getFatherName());
        dto.setPanNumber(details.getPanNumber());
        dto.setGstNumber(details.getGstNumber());
        dto.setMobileNumber(details.getMobileNumber());
        dto.setEmailAddress(details.getEmailAddress());
        dto.setNatureOfEntity(details.getNatureOfEntity());
        dto.setEntityDetails(mapEntityDetails(details));
        dto.setIsOutsideTripura(details.getIsOutsideTripura());
        dto.setOfficeAddress(mapOfficeAddress(details.getId()));
        dto.setHasPowerOfAttorney(details.getHasPowerOfAttorney());
        dto.setPowerOfAttorney(mapPowerOfAttorney(details.getId()));
        return dto;
    }

    private EntityDetailsDTO mapEntityDetails(ApplicationCoreDetails details) {
        EntityDetailsDTO dto = new EntityDetailsDTO();
        dto.setContractorOrFirmName(details.getContractorOrFirmName());
        dto.setAppliedAs(details.getAppliedAs());
        dto.setRegistrationNo(details.getRegistrationNo());
        dto.setTradeLicenceNo(details.getTradeLicenceNo());
        return dto;
    }

    private OfficeAddressExtendDTO mapOfficeAddress(Long applicationId) {
        return officeAddressDetailsRepository.findByApplicationId_Id(applicationId)
                .map(entity -> {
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
                    dto.setIsAddressSame(entity.getIsHeadOfficeSameAsRegdOffice());
                    dto.setHeadOfficeAddress(entity.getHeadOfficeAddress());
                    dto.setStateName(entity.getStateName());
                    dto.setDistrictName(entity.getDistrictName());
                    dto.setSubDistrictName(entity.getSubDivisionName());
                    dto.setLocationTypeName(entity.getLocationTypeName());
                    return dto;
                })
                .orElse(null);
    }

    private PowerOfAttorneyDTO mapPowerOfAttorney(Long applicationId) {
        return powerOfAttorneyDetailsRepository.findByApplicationId_Id(applicationId)
                .map(entity -> {
                    PowerOfAttorneyDTO dto = new PowerOfAttorneyDTO();
                    dto.setApplicationId(entity.getApplicationId().getId());

                    dto.setApplicationUuid(entity.getApplicationUuid());

                    dto.setApplicationNo(entity.getApplicationNo());
                    dto.setPowerOfAttorneyName(entity.getAttorneyHolderName());
                    dto.setLiabilities(entity.getLiabilities());
                    dto.setRegistrationNumber(entity.getRegistrationNo());
                    dto.setNationality(entity.getNationalityName());
                    return dto;
                })
                .orElse(null);
    }

    private ResponseEntity<ApiResponse<Object>> sendEbgMobileOtp(Users user, String mobile) {
        String keySuffix = ebgMobileOtpKeySuffix(user, mobile);
        String lastSentKey = Constants.EBG_MOBILE_OTP_LAST_SENT + keySuffix;
        if (redis.opsForValue().get(lastSentKey) != null) {
            Long ttl = redis.getExpire(lastSentKey, TimeUnit.SECONDS);
            return ApiResponse.badRequest(
                    ttl != null && ttl > 0
                            ? "Please wait " + ttl + "s before requesting another OTP"
                            : "Please wait before requesting another OTP");
        }

        String otp = commonUtilityService.generateOTP();
        String otpKey = Constants.EBG_MOBILE_OTP + keySuffix;
        String verifiedKey = Constants.EBG_MOBILE_VERIFIED + keySuffix;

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

        log.info("EBG registration mobile OTP sent to userId={} mobile={}", user.getId(),
                authService.maskMobile(mobile));
        return ApiResponse.success("OTP sent to your mobile", response);
    }

    private ResponseEntity<ApiResponse<Object>> confirmEbgMobileOtp(Users user, String mobile, String otp) {
        String keySuffix = ebgMobileOtpKeySuffix(user, mobile);
        String otpKey = Constants.EBG_MOBILE_OTP + keySuffix;
        String attemptsKey = Constants.EBG_MOBILE_OTP_ATTEMPTS + keySuffix;
        String verifiedKey = Constants.EBG_MOBILE_VERIFIED + keySuffix;

        ResponseEntity<ApiResponse<Object>> otpStateResponse = commonUtilityService.validateOtpState(otpKey,
                attemptsKey, smsProps.getMaxAttempts());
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

        log.info("EBG registration mobile OTP verified for userId={} mobile={}", user.getId(),
                authService.maskMobile(mobile));
        return ApiResponse.success("Mobile number verified successfully", response);
    }

    private String ebgMobileOtpKeySuffix(Users user, String mobile) {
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
            log.error("Invalid JSON for VerifyMobileDTO", e);
            throw new BadRequestException("Invalid JSON data");
        }

        Set<ConstraintViolation<VerifyMobileDTO>> violations = validator.validate(req);
        if (!violations.isEmpty()) {
            throw new BadRequestException(ValidationUtil.getFirstErrorMessage(violations));
        }
        return req;
    }
}
