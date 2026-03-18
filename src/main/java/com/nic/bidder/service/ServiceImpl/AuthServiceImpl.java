package com.nic.bidder.service.ServiceImpl;

import com.nic.bidder.service.Component.SmsGatewayClient;
import com.nic.bidder.service.Component.SmsProperties;
import com.nic.bidder.service.Config.Constants;
import com.nic.bidder.service.DTO.*;
import com.nic.bidder.service.Entity.Bidder;
import com.nic.bidder.service.Entity.Master.District;
import com.nic.bidder.service.Entity.Master.Roles;
import com.nic.bidder.service.Entity.Master.States;
import com.nic.bidder.service.Entity.Users;
import com.nic.bidder.service.Exception.*;
import com.nic.bidder.service.Repository.BidderRepository;
import com.nic.bidder.service.Repository.Master.DistrictRepository;
import com.nic.bidder.service.Repository.Master.RolesRepository;
import com.nic.bidder.service.Repository.Master.StatesRepository;
import com.nic.bidder.service.Repository.UsersRepository;
import com.nic.bidder.service.Response.ApiResponse;
import com.nic.bidder.service.Service.AuthService;
import com.nic.bidder.service.Service.CaptchaTokenService;
import com.nic.bidder.service.Service.CommonUtilityService;
import com.nic.bidder.service.Util.JwtUtil;
import com.nic.bidder.service.Util.PasswordUtil;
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

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final CaptchaTokenService captchaTokenService;
    private final UsersRepository usersRepository;
    private final StringRedisTemplate redis;
    private final CommonUtilityService commonUtilityService;
    private final RolesRepository rolesRepository;
    private final StatesRepository statesRepository;
    private final DistrictRepository districtRepository;
    private final BidderRepository bidderRepository;
    private final JwtUtil jwtUtil;
    private final ObjectMapper mapper;
    private final Validator validator;
    private final SmsProperties smsProps;
    private final SmsGatewayClient smsClient;
    private final ObjectMapper objectMapper;

    @Override
    public void validateCaptchaStateless(String userCaptcha, String captchaTokenFromPart, String encryptedFlag) {
        String captchaToken = getCaptchaToken(captchaTokenFromPart, encryptedFlag);
        if (userCaptcha == null || userCaptcha.isBlank()) {
            throw new CaptchaException("Invalid captcha. Please try again", "INVALID_CAPTCHA");
        }

        String expectedHash = captchaTokenService.validateCaptchaToken(captchaToken);
        if (expectedHash == null || expectedHash.isBlank()) {
            throw new CaptchaException("Captcha token expired or invalid. Please refresh.", "CAPTCHA_TOKEN_EXPIRED");
        }

        if (!userCaptcha.equals(expectedHash)) {
            throw new CaptchaException("Invalid captcha. Please try again", "INVALID_CAPTCHA");
        }
    }

    private String getCaptchaToken(String captchaTokenFromPart, String encryptedFlag) {

        this.requireEncrypted(encryptedFlag);

        if (captchaTokenFromPart == null || captchaTokenFromPart.isBlank()) {
            throw new CaptchaException("Captcha token not found. Please refresh.", "CAPTCHA_TOKEN_EXPIRED");
        }
        return captchaTokenFromPart;
    }

    @Override
    public void requireEncrypted(String encryptedFlag) {
        if (encryptedFlag == null) {
            throw new IllegalArgumentException("Missing X-Encrypted header");
        }
        String v = encryptedFlag.trim();
        if (!(v.equalsIgnoreCase("true") || v.equals("1"))) {
            throw new IllegalArgumentException("Invalid X-Encrypted header (expected 'true' or '1')");
        }
    }

    @Override
    @Transactional
    public ResponseEntity<ApiResponse<Object>> verifyMobile(String dataJson) {
        VerifyMobileDTO dto = parseAndValidateFormRequest(dataJson);
        String mobile = normalizeMobile(dto.getMobileNumber());

        if (usersRepository.existsByContactNumber(mobile)) {
            return ApiResponse.badRequest("Contact Number already exists.");
        }
        String lastSentKey = Constants.OTP_LAST_SENT + mobile;
        if (redis.opsForValue().get(lastSentKey) != null) {
            Long ttl = redis.getExpire(lastSentKey, TimeUnit.SECONDS);
            return ApiResponse.badRequest(
                    ttl > 0 ? "Please wait " + ttl + "s before requesting another OTP"
                            : "Please wait before requesting another OTP");
        }

        final String otp = commonUtilityService.generateOTP();
        final String otpHash = sha256(otp);
        final String otpKey = Constants.OTP_KEY + mobile;
        redis.opsForValue().set(otpKey, otpHash, smsProps.getOtpTtlMinutes(), TimeUnit.MINUTES);

        try {
            smsClient.sendWhatsapp(mobile, otp);
        } catch (RuntimeException ex) {
            redis.delete(otpKey);
            throw ex;
        }

        redis.opsForValue().set(lastSentKey, "1", smsProps.getResendCooldownSeconds(), TimeUnit.SECONDS);

        log.info("OTP sent to {}", maskMobile(mobile));
        return ApiResponse.success("OTP sent to your mobile");
    }

    @Override
    @Transactional
    public ResponseEntity<ApiResponse<Object>> confirmMobileOtp(String dataJson) {
        VerifyMobileDTO dto = parseAndValidateFormRequest(dataJson);
        String mobile = normalizeMobile(dto.getMobileNumber());
        String otp = dto.getOtp();

        if (otp == null || otp.isBlank()) {
            throw new BadRequestException("OTP is required");
        }

        if (usersRepository.existsByContactNumber(mobile)) {
            return ApiResponse.badRequest("Contact Number already exists.");
        }

        final String otpKey = Constants.OTP_KEY + mobile;
        final String attemptsKey = Constants.OTP_ATTEMPTS + mobile;
        final String verifiedKey = Constants.OTP_VERIFIED + mobile;

        String storedOtpHash = redis.opsForValue().get(otpKey);
        if (storedOtpHash == null || storedOtpHash.isBlank()) {
            return ApiResponse.badRequest("OTP expired or invalid. Please request a new OTP.");
        }

        String attemptsStr = redis.opsForValue().get(attemptsKey);
        int attempts = attemptsStr != null ? Integer.parseInt(attemptsStr) : 0;
        if (attempts >= smsProps.getMaxAttempts()) {
            Long ttl = redis.getExpire(attemptsKey, TimeUnit.MINUTES);
            return ApiResponse.badRequest(
                    ttl != null && ttl > 0
                            ? "Maximum OTP attempts reached. Please try again after " + ttl + " minute(s)."
                            : "Maximum OTP attempts reached. Please request a new OTP.");
        }

        String providedOtpHash = sha256(otp.trim());
        if (!storedOtpHash.equals(providedOtpHash)) {
            if (attempts == 0) {
                redis.opsForValue().set(attemptsKey, "1", smsProps.getAttemptsTtlMinutes(), TimeUnit.MINUTES);
            } else {
                redis.opsForValue().increment(attemptsKey);
            }
            return ApiResponse.badRequest("Invalid OTP");
        }

        redis.delete(otpKey);
        redis.delete(attemptsKey);
        redis.opsForValue().set(verifiedKey, "1", Constants.VERIFIED_TTL_MIN, TimeUnit.MINUTES);

        log.info("Mobile OTP verified for {}", maskMobile(mobile));
        return ApiResponse.success("Mobile number verified successfully");
    }

    @Override
    @Transactional
    public ResponseEntity<ApiResponse<Object>> register(String dataJson) {
        RegisterDTO dto = parseAndValidateRegisterRequest(dataJson);

        String mobile = normalizeMobile(dto.getContactNumber());
        String email = dto.getEmailAddress().trim().toLowerCase();

        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            return ApiResponse.badRequest("Password and confirm password do not match");
        }

        validateUniqueNess(email, mobile);
        String username = generateUniqueUsername(dto.getFirstName());
        String passwordHash = PasswordUtil.hashPassword(dto.getPassword());

        final String verifiedKey = Constants.OTP_VERIFIED + mobile;
        if (redis.opsForValue().get(verifiedKey) == null) {
            return ApiResponse.badRequest("Mobile number is not verified. Please verify OTP first.");
        }

        Optional<States> state = statesRepository.findByStateLgdCode(dto.getStateLgdCode());
        if (state.isEmpty()) {
            return ApiResponse.badRequest("Invalid state code");
        }

        Optional<District> district = districtRepository.findByDistrictLgdCode(dto.getDistrictLgdCode());
        if (district.isEmpty()) {
            return ApiResponse.badRequest("Invalid district code");
        }

        Optional<Roles> roles = rolesRepository.findById(dto.getRoleId());
        if (roles.isEmpty()) {
            return ApiResponse.badRequest("Invalid role id");
        }

        Users user = new Users();
        user.setUserId(generateUserId());
        user.setFirstName(dto.getFirstName().trim());
        user.setMiddleName(dto.getMiddleName() != null ? dto.getMiddleName().trim() : null);
        user.setLastName(dto.getLastName().trim());
        user.setEmailAddress(email);
        user.setContactNumber(mobile);
        user.setRoleId(roles.get());
        user.setUsername(username);
        user.setPasswordHash(passwordHash);
        user.setIsActive(Boolean.TRUE);

        usersRepository.save(user);

        Bidder bidder = new Bidder();
        bidder.setUserId(user);
        bidder.setBidderUuid(user.getUserId());
        bidder.setStateLgdCode(state.get().getStateLgdCode());
        bidder.setDistrictLgdCode(district.get().getDistrictLgdCode());
        bidder.setProfileUpdate(false);
        bidderRepository.save(bidder);
        redis.delete(verifiedKey);

        try {
            smsClient.sendWhatsapp(mobile, username);
            log.info("Username sent via WhatsApp to {} after registration", this.maskMobile(mobile));
        } catch (Exception ex) {
            log.warn("Failed sending registration WhatsApp message to {}: {}", this.maskMobile(mobile), ex.getMessage());
        }

        log.info("User registered successfully for mobile {}", maskMobile(mobile));
        return ApiResponse.created("Bidder registration successfully");
    }

    private void validateUniqueNess(String emailAddress, String contactNumber) {
        if (usersRepository.existsByEmailAddress(emailAddress)) {
            throw new EmailAlreadyExistsException();
        } else if (usersRepository.existsByContactNumber(contactNumber)) {
            throw new ContactNumberAlreadyExistsException();
        }
    }

    private String generateUniqueUsername(String firstName) {
        String base = (firstName == null ? "" : firstName)
                .replaceAll("[^A-Za-z0-9]", "")
                .toLowerCase();
        if (base.isBlank()) base = "user";

        SecureRandom rnd = new SecureRandom();
        for (int i = 0; i < 30; i++) { // try up to 30 times
            int suffix = 1000 + rnd.nextInt(9000); // 4-digit
            String candidate = base + suffix;
            if (!usersRepository.existsByUsername(candidate)) {
                return candidate;
            }
        }
        return base + (System.currentTimeMillis() % 10000);
    }

    private static String normalizeMobile(String mobile) {
        if (mobile == null) {
            throw new IllegalArgumentException("mobile is null");
        }
        String m = mobile.trim();
        if (m.startsWith("+91")) m = m.substring(3);
        if (m.startsWith("0")) m = m.substring(1);
        return m;
    }

    private static String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] d = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(d.length * 2);
            for (byte b : d) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }

    private VerifyMobileDTO parseAndValidateFormRequest(String dataJson) {
        log.info("Received ApplicationFormRequestDTO JSON: {}", dataJson);
        final VerifyMobileDTO req;
        try {
            req = mapper.readValue(dataJson, VerifyMobileDTO.class);
            log.info("Parsed ApplicationFormRequestDTO - mobile: {}", req.getMobileNumber());
        } catch (Exception e) {
            log.error("Invalid JSON for ApplicationFormRequestDTO", e);
            throw new BadRequestException("Invalid JSON data");
        }

        Set<ConstraintViolation<VerifyMobileDTO>> violations = validator.validate(req);
        if (!violations.isEmpty()) {
            String errorMessage = ValidationUtil.getFirstErrorMessage(violations);
            log.error("Validation failed for ApplicationFormRequestDTO: {}", errorMessage);
            throw new BadRequestException(errorMessage);
        }
        return req;
    }

    private RegisterDTO parseAndValidateRegisterRequest(String dataJson) {
        log.info("Received RegisterDTO JSON: {}", dataJson);
        final RegisterDTO req;
        try {
            req = objectMapper.readValue(dataJson, RegisterDTO.class);
            log.info("Parsed RegisterDTO - mobile: {}", req.getContactNumber());
        } catch (Exception e) {
            log.error("Invalid JSON for RegisterDTO", e);
            throw new BadRequestException("Invalid JSON data");
        }

        Set<ConstraintViolation<RegisterDTO>> violations = validator.validate(req);
        if (!violations.isEmpty()) {
            String errorMessage = ValidationUtil.getFirstErrorMessage(violations);
            log.error("Validation failed for RegisterDTO: {}", errorMessage);
            throw new BadRequestException(errorMessage);
        }
        return req;
    }

    @Override
    @Transactional
    public ResponseEntity<ApiResponse<Object>> authenticate(String dataJson) {
        final ValidateDTO dto;
        try {
            dto = objectMapper.readValue(dataJson, ValidateDTO.class);
            log.debug("Login attempt for username={}", dto.getUsername());
        } catch (Exception e) {
            return ApiResponse.badRequest("Invalid JSON", null);
        }

        String username = dto.getUsername() != null ? dto.getUsername().trim() : null;
        String password = dto.getPassword();
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            return ApiResponse.badRequest("Username and password are required");
        }

        Users user = this.getUser(username);

        if (user == null) {
            return ApiResponse.unauthorized("Invalid username or password");
        }

        if (user.getIsActive() == null || !user.getIsActive()) {
            return ApiResponse.forbidden("User account is inactive");
        }

        if (!PasswordUtil.validatePassword(password, user.getPasswordHash())) {
            return ApiResponse.unauthorized("Invalid username or password");
        }

        Optional<Bidder> bidder = bidderRepository.findByUserId(user);
        boolean profileUpdated = bidder.map(Bidder::getProfileUpdate).orElse(false);

        String fullName = ((user.getFirstName() == null ? "" : user.getFirstName().trim()) + " " +
                (user.getLastName() == null ? "" : user.getLastName().trim())).trim();
        if (fullName.isBlank()) {
            fullName = user.getUsername();
        }

        Long roleId = user.getRoleId() != null ? user.getRoleId().getId() : null;
        String roleName = user.getRoleId() != null ? user.getRoleId().getName() : null;
        String sessionId = this.generateUserId();

        String token = jwtUtil.generateToken(
                user.getUsername(),
                user.getId(),
                user.getUserId(),
                fullName,
                roleId,
                roleName,
                profileUpdated,
                sessionId
        );

        log.info("Authentication successful for username={}", user.getUsername());
        return ApiResponse.success("Authenticated successfully", token);
    }

    @Override
    @Transactional
    public ResponseEntity<ApiResponse<Object>> forgotUsername(String dataJson) {
        final ForgotUsernameDTO dto;
        try {
            dto = objectMapper.readValue(dataJson, ForgotUsernameDTO.class);
            log.debug("Forgot username attempt for contact number={}", dto.getContactNumber());
        } catch (Exception e) {
            log.error("Error parsing forgot username request: {}", e.getMessage());
            return ApiResponse.badRequest("Invalid JSON format", null);
        }

        String mobile = normalizeMobile(dto.getContactNumber());
        if (mobile.isBlank()) {
            return ApiResponse.badRequest("Contact number is required");
        }

        String rateLimitKey = Constants.OTP_LIMIT + mobile;
        ResponseEntity<ApiResponse<Object>> rateLimitResponse =
                commonUtilityService.checkRateLimit(rateLimitKey, "forgot username");
        if (rateLimitResponse != null) {
            return rateLimitResponse;
        }

        Optional<Users> userOpt = usersRepository.findByContactNumber(mobile);
        if (userOpt.isEmpty()) {
            return ApiResponse.notFound("User not found");
        }

        commonUtilityService.incrementRateLimit(rateLimitKey);

        Users user = userOpt.get();
        if (user.getIsActive() == null || !user.getIsActive()) {
            return ApiResponse.forbidden("User account is inactive");
        }

        try {
            smsClient.sendWhatsapp(mobile, user.getUsername());
            log.info("Username sent via WhatsApp to {}", this.maskMobile(mobile));
        } catch (Exception ex) {
            log.warn("Failed sending WhatsApp message to {}: {}", this.maskMobile(mobile), ex.getMessage());
        }

        return ApiResponse.success("If mobile number exists, username has been sent on WhatsApp");
    }

    @Override
    @Transactional
    public ResponseEntity<ApiResponse<Object>> forgotPassword(String dataJson) {
        final ForgotPasswordDTO dto;
        try {
            dto = objectMapper.readValue(dataJson, ForgotPasswordDTO.class);
            log.debug("Forgot password attempt for username={}", dto.getUsername());
        } catch (Exception e) {
            log.error("Error parsing forgot password request: {}", e.getMessage());
            return ApiResponse.badRequest("Invalid JSON format", null);
        }

        String username = dto.getUsername() != null ? dto.getUsername().trim() : null;
        if (username == null || username.isBlank()) {
            return ApiResponse.badRequest("Username is required");
        }

        Users user = this.getUser(username);
        if (user.getIsActive() == null || !user.getIsActive()) {
            return ApiResponse.forbidden("User account is inactive");
        }

        String rateLimitKey = Constants.REDIS_PASSWORD_OTP_LIMIT_PREFIX + user.getContactNumber();
        ResponseEntity<ApiResponse<Object>> rateLimitResponse = commonUtilityService.checkRateLimit(rateLimitKey, "forgot password");
        if (rateLimitResponse != null) {
            return rateLimitResponse;
        }

        commonUtilityService.incrementRateLimit(rateLimitKey);

        String otp = commonUtilityService.generateOTP();
        String token = this.generateUserId();
        String redisKey = "pwd_reset:" + token;

        Map<String, String> resetData = new HashMap<>();
        resetData.put("otp", otp);
        resetData.put("username", username);
        resetData.put("mobileNumber", user.getContactNumber());
        resetData.put("userUUId", user.getUserId());
        resetData.put("userId", user.getId().toString());
        resetData.put("step", "OTP_VERIFICATION");

        redis.opsForHash().putAll(redisKey, resetData);
        redis.expire(redisKey, 5, TimeUnit.MINUTES);

        try {
            smsClient.sendWhatsapp(user.getContactNumber(), otp);
            log.info("Password reset OTP sent to {}", maskMobile(user.getContactNumber()));
        } catch (RuntimeException ex) {
            redis.delete(redisKey);
            throw ex;
        }

        Map<String, String> response = new HashMap<>();
        response.put("resetToken", token);
        response.put("mobileNumber", maskMobile(user.getContactNumber()));

        return ApiResponse.success("OTP sent to your registered mobile number", response);
    }

    @Override
    @Transactional
    public ResponseEntity<ApiResponse<Object>> verifyOtp(String dataJson) {
        final VerifyOtpDTO dto;
        try {
            dto = objectMapper.readValue(dataJson, VerifyOtpDTO.class);
            log.debug("Forgot password OTP verification attempt for token={}", dto.getToken());
        } catch (Exception e) {
            log.error("Error parsing verify otp request: {}", e.getMessage());
            return ApiResponse.badRequest("Invalid JSON format", null);
        }

        String token = dto.getToken() != null ? dto.getToken().trim() : null;
        String otp = dto.getOtp() != null ? dto.getOtp().trim() : null;
        if (token == null || token.isBlank()) {
            return ApiResponse.badRequest("Reset token is required");
        }
        if (otp == null || otp.isBlank()) {
            return ApiResponse.badRequest("OTP is required");
        }

        String redisKey = "pwd_reset:" + token;
        Object storedOtpObj = redis.opsForHash().get(redisKey, "otp");
        Object stepObj = redis.opsForHash().get(redisKey, "step");

        if (storedOtpObj == null || stepObj == null) {
            return ApiResponse.badRequest("Reset token expired or invalid");
        }

        String currentStep = String.valueOf(stepObj);
        if (!"OTP_VERIFICATION".equals(currentStep)) {
            return ApiResponse.badRequest("OTP already verified or invalid reset flow");
        }

        String storedOtp = String.valueOf(storedOtpObj);
        if (!storedOtp.equals(otp)) {
            return ApiResponse.badRequest("Invalid OTP");
        }

        redis.opsForHash().put(redisKey, "step", "PASSWORD_RESET");
        redis.opsForHash().delete(redisKey, "otp");
        redis.expire(redisKey, 10, TimeUnit.MINUTES);

        log.info("Password reset OTP verified for token={}", token);
        return ApiResponse.success("OTP verified successfully", token);
    }

    @Override
    @Transactional
    public ResponseEntity<ApiResponse<Object>> resetPassword(String dataJson) {
        final ResetPasswordDTO dto;
        try {
            dto = objectMapper.readValue(dataJson, ResetPasswordDTO.class);
            log.debug("Reset password attempt for token={}", dto.getToken());
        } catch (Exception e) {
            log.error("Error parsing reset password request: {}", e.getMessage());
            return ApiResponse.badRequest("Invalid JSON format", null);
        }

        String token = dto.getToken() != null ? dto.getToken().trim() : null;
        String newPassword = dto.getNewPassword();
        String confirmPassword = dto.getConfirmPassword();

        if (token == null || token.isBlank()) {
            return ApiResponse.badRequest("Reset token is required");
        }
        if (newPassword == null || newPassword.isBlank() || confirmPassword == null || confirmPassword.isBlank()) {
            return ApiResponse.badRequest("New password and confirm password are required");
        }
        if (!newPassword.equals(confirmPassword)) {
            return ApiResponse.badRequest("Password and confirm password do not match");
        }

        String redisKey = "pwd_reset:" + token;
        Object stepObj = redis.opsForHash().get(redisKey, "step");
        Object userIdObj = redis.opsForHash().get(redisKey, "userId");
        Object userUuidObj = redis.opsForHash().get(redisKey, "userUUId");

        if (stepObj == null || userIdObj == null || userUuidObj == null) {
            return ApiResponse.badRequest("Reset token expired or invalid");
        }

        String currentStep = String.valueOf(stepObj);
        if (!"PASSWORD_RESET".equals(currentStep)) {
            return ApiResponse.badRequest("OTP verification required before password reset");
        }

        final long userId;
        try {
            userId = Long.parseLong(String.valueOf(userIdObj));
        } catch (NumberFormatException ex) {
            return ApiResponse.badRequest("Invalid reset token data");
        }

        String userUuid = String.valueOf(userUuidObj);
        Users user = this.getUserDetails(userId, userUuid);

        if (user.getIsActive() == null || !user.getIsActive()) {
            return ApiResponse.forbidden("User account is inactive");
        }

        String passwordHash = PasswordUtil.hashPassword(newPassword);
        user.setPasswordHash(passwordHash);
        usersRepository.save(user);

        redis.delete(redisKey);

        log.info("Password reset successful for username={}", user.getUsername());
        return ApiResponse.success("Password reset successfully");
    }

    @Override
    @Transactional
    public ResponseEntity<ApiResponse<Object>> logout(String token) {
        String username = jwtUtil.extractUsername(token);
        if (username == null || username.isBlank()) {
            return ApiResponse.badRequest("Invalid token");
        }

        jwtUtil.revokeToken(token);

        log.info("User {} logged out successfully", username);
        return ApiResponse.success("Logout successful");
    }

    @Override
    @Transactional
    public ResponseEntity<ApiResponse<Object>> refreshToken(String token) {
        String username = jwtUtil.extractUsername(token);
        if (username == null || username.isBlank() || !jwtUtil.validateToken(token, username)) {
            return ApiResponse.unauthorized("Invalid or expired token");
        }

        Users user = this.getUser(username);
        if (user == null || !Boolean.TRUE.equals(user.getIsActive())) {
            return ApiResponse.unauthorized("User not found or inactive");
        }

        jwtUtil.revokeToken(token);
        Bidder bidder = this.getBidder(user);
        if (bidder == null) {
            return ApiResponse.unauthorized("User not found");
        }

        Boolean profileUpdate = bidder.getProfileUpdate();
        String fullName = (user.getFirstName()
                + " "
                + (user.getMiddleName() != null ? user.getMiddleName() + " " : "")
                + user.getLastName()).trim();

        Long roleId = user.getRoleId() != null ? user.getRoleId().getId() : null;
        String roleName = user.getRoleId() != null ? user.getRoleId().getName() : null;
        String newSessionId = UUID.randomUUID().toString();
        String newToken = jwtUtil.generateToken(
                username, user.getId(), user.getUserId(), fullName, roleId, roleName, profileUpdate, newSessionId
        );

        Instant exp = jwtUtil.extractExpiration(newToken).toInstant();
        String expiresAt = DateTimeFormatter.ISO_OFFSET_DATE_TIME
                .withZone(ZoneId.systemDefault())
                .format(exp);

        Map<String, Object> refreshData = new HashMap<>();
        refreshData.put("token", newToken);
        refreshData.put("expiresAt", expiresAt);

        log.debug("Token refreshed for user: {}", username);
        return ApiResponse.success("Token refreshed successfully", refreshData);
    }

    @Override
    public Users getUser(String username) {
        return this.usersRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("User not found"));
    }

    @Override
    public Users getUserDetails(Long userId, String uuid) {
        return this.usersRepository.findByIdAndUserId(userId, uuid)
                .orElseThrow(() -> new NotFoundException("User not found"));
    }

    @Override
    public String generateUserId() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    @Override
    public Bidder getBidder(Users identifier) {
        return bidderRepository.findByUserId(identifier)
                .orElseThrow(() -> new NotFoundException("Bidder not found"));
    }

    @Override
    public String maskMobile(String mobile) {
        if (mobile.length() < 4) {
            return "****";
        }
        return "******" + mobile.substring(mobile.length() - 4);
    }

    @Override
    public String extractToken(String authorizationHeader) {
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            return authorizationHeader.substring(7);
        }
        return null;
    }
}
