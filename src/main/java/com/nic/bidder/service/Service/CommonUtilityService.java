package com.nic.bidder.service.Service;

import com.nic.bidder.service.Response.ApiResponse;
import org.springframework.http.ResponseEntity;

public interface CommonUtilityService {

    /**
     * Generate 6-digit OTP
     * @return 6-digit OTP string
     */
    String generateOTP();

    /**
     * Check rate limit for operations (3 times in 30 minutes)
     * @param rateLimitKey Redis key for rate limiting
     * @param operation Operation name for error message
     * @return ApiResponse if rate limit exceeded, null if allowed
     */
    ResponseEntity<ApiResponse<Object>> checkRateLimit(String rateLimitKey, String operation);

    /**
     * Increment rate limit counter
     * @param rateLimitKey Redis key for rate limiting
     */
    void incrementRateLimit(String rateLimitKey);

    /**
     * Validate OTP state in Redis before comparing the provided OTP.
     * Returns bad request response when the OTP is missing or attempts are exhausted.
     * Returns null when verification can continue.
     */
    ResponseEntity<ApiResponse<Object>> validateOtpState(String otpKey, String attemptsKey, int maxAttempts);

    /**
     * Record a failed OTP attempt, creating the attempts counter with TTL on first failure.
     */
    void incrementOtpAttempts(String attemptsKey, int attemptsTtlMinutes);
}
