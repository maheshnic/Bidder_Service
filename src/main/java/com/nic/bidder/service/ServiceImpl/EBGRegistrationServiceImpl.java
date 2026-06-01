package com.nic.bidder.service.ServiceImpl;

import com.nic.bidder.service.Component.SmsGatewayClient;
import com.nic.bidder.service.Component.SmsProperties;
import com.nic.bidder.service.Config.Constants;
import com.nic.bidder.service.DTO.ApplicationCoreDetailsDTO;
import com.nic.bidder.service.DTO.VerifyMobileDTO;
import com.nic.bidder.service.Entity.Application.ApplicationCoreDetails;
import com.nic.bidder.service.Entity.Users;
import com.nic.bidder.service.Exception.BadRequestException;
import com.nic.bidder.service.Repository.Appliction.ApplicationCoreDetailsRepository;
import com.nic.bidder.service.Response.ApiResponse;
import com.nic.bidder.service.Service.AuthService;
import com.nic.bidder.service.Service.CommonUtilityService;
import com.nic.bidder.service.Service.EBGRegistrationService;
import com.nic.bidder.service.Service.FinClientService;
import com.nic.bidder.service.Util.ValidationUtil;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class EBGRegistrationServiceImpl implements EBGRegistrationService {

    private final ApplicationCoreDetailsRepository applicationCoreDetailsRepository;
    private final AuthService authService;
    private final FinClientService finClientService;
    private final CommonUtilityService commonUtilityService;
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

        if (applicationCoreDetailsRepository.existsByPanNumber(dto.getPanNumber())) {
            return ApiResponse.badRequest("PAN number already exists.");
        }

        Long classOfContractorId = finClientService.getClassById(dto.getClassOfContractor()).getId();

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
        applicationCoreDetails.setNatureOfEntity(finClientService.getNatureOfEntityById(dto.getNatureOfEntity()).getId());
        applicationCoreDetails.setFirmName(trim(dto.getFirmName()));
        applicationCoreDetails.setAppliedAs(finClientService.getAppliedAsById(dto.getAppliedAs()).getId());
        applicationCoreDetails.setTradeLicenceNo(trimToNull(dto.getTradeLicenceNo()));
        applicationCoreDetails.setGstNumber(trimToNull(dto.getGstNumber()));
        applicationCoreDetails.setRegistrationNo(trimToNull(dto.getRegistrationNo()));
        applicationCoreDetails.setIsOutsideTripura(Boolean.TRUE.equals(dto.getIsOutsideTripura()));
        applicationCoreDetails.setHasPowerOfAttorney(Boolean.TRUE.equals(dto.getHasPowerOfAttorney()));
        applicationCoreDetails.setMobileNumber(mobile);
        applicationCoreDetails.setEmailAddress(normalizeEmail(dto.getEmailAddress()));

        applicationCoreDetailsRepository.save(applicationCoreDetails);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("applicationNo", applicationCoreDetails.getApplicationNo());
        response.put("applicationUuid", applicationCoreDetails.getApplicationUuid());

        return ApiResponse.created("Application core details saved in Draft successfully", response);
    }

    private void normalizeApplicationCoreDetails(ApplicationCoreDetailsDTO dto) {
        dto.setApplicantName(trim(dto.getApplicantName()));
        dto.setFatherName(trimToNull(dto.getFatherName()));
        dto.setPanNumber(uppercaseTrim(dto.getPanNumber()));
        dto.setFirmName(trim(dto.getFirmName()));
        dto.setTradeLicenceNo(trimToNull(dto.getTradeLicenceNo()));
        dto.setGstNumber(uppercaseTrimToNull(dto.getGstNumber()));
        dto.setRegistrationNo(trimToNull(dto.getRegistrationNo()));
        dto.setMobileNumber(trim(dto.getMobileNumber()));
        dto.setEmailAddress(trimToNull(dto.getEmailAddress()));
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

    private String generateApplicationNo() {
        String timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        int suffix = ThreadLocalRandom.current().nextInt(1000, 10000);
        return "APP-" + timestamp + "-" + suffix;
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

        log.info("EBG registration mobile OTP sent to userId={} mobile={}", user.getId(), authService.maskMobile(mobile));
        return ApiResponse.success("OTP sent to your mobile", response);
    }

    private ResponseEntity<ApiResponse<Object>> confirmEbgMobileOtp(Users user, String mobile, String otp) {
        String keySuffix = ebgMobileOtpKeySuffix(user, mobile);
        String otpKey = Constants.EBG_MOBILE_OTP + keySuffix;
        String attemptsKey = Constants.EBG_MOBILE_OTP_ATTEMPTS + keySuffix;
        String verifiedKey = Constants.EBG_MOBILE_VERIFIED + keySuffix;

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

        log.info("EBG registration mobile OTP verified for userId={} mobile={}", user.getId(), authService.maskMobile(mobile));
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
