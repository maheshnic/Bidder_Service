package com.nic.bidder.service.Service;

import com.nic.bidder.service.Entity.Bidder;
import com.nic.bidder.service.Entity.Users;
import com.nic.bidder.service.Response.ApiResponse;
import org.springframework.http.ResponseEntity;

public interface AuthService {

    void validateCaptchaStateless(String userCaptcha, String captchaTokenFromPart, String encryptedFlag);

    void requireEncrypted(String encryptedFlag);

    ResponseEntity<ApiResponse<Object>> verifyMobile(String dataJson);

    ResponseEntity<ApiResponse<Object>> confirmMobileOtp(String dataJson);

    ResponseEntity<ApiResponse<Object>> register(String dataJson);

    ResponseEntity<ApiResponse<Object>> authenticate(String dataJson);

    ResponseEntity<ApiResponse<Object>> forgotUsername(String dataJson);

    ResponseEntity<ApiResponse<Object>> forgotPassword(String dataJson);

    ResponseEntity<ApiResponse<Object>> verifyOtp(String dataJson);

    ResponseEntity<ApiResponse<Object>> resetPassword(String dataJson);

    ResponseEntity<ApiResponse<Object>> logout(String token);

    ResponseEntity<ApiResponse<Object>> refreshToken(String token);

    Users getUser(String username);

    Users getUserDetails(Long userId, String uuid);

    String generateUUId();

    Bidder getBidder(Users identifier);

    String maskMobile(String mobile);

    String extractToken(String authorizationHeader);

    String sha256(String input);
}
