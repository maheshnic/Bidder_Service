package com.nic.bidder.service.ServiceImpl;

import com.nic.bidder.service.Response.ApiResponse;
import com.nic.bidder.service.Service.CommonUtilityService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class CommonUtilityServiceImpl implements CommonUtilityService {

    private final StringRedisTemplate redisTemplate;

    @Override
    public String generateOTP() {
        SecureRandom otp = new SecureRandom();
        return String.format("%06d", otp.nextInt(1000000));
    }

    @Override
    public ResponseEntity<ApiResponse<Object>> checkRateLimit(String rateLimitKey, String operation) {
        String countStr = redisTemplate.opsForValue().get(rateLimitKey);
        int currentCount = countStr != null ? Integer.parseInt(countStr) : 0;

        if (currentCount >= 3) {
            Long ttl = redisTemplate.getExpire(rateLimitKey, TimeUnit.MINUTES);
            String waitTime = ttl != null && ttl > 0 ? ttl + " minutes" : "30 minutes";
            return ApiResponse.badRequest(
                    "Too many " + operation + " requests. Please try again after " + waitTime,
                    "RATE_LIMIT_EXCEEDED"
            );
        }
        return null;
    }

    @Override
    public void incrementRateLimit(String rateLimitKey) {
        String countStr = redisTemplate.opsForValue().get(rateLimitKey);
        int currentCount = countStr != null ? Integer.parseInt(countStr) : 0;

        if (currentCount == 0) {
            redisTemplate.opsForValue().set(rateLimitKey, "1", 30, TimeUnit.MINUTES);
        } else {
            redisTemplate.opsForValue().increment(rateLimitKey);
        }
    }

    @Override
    public ResponseEntity<ApiResponse<Object>> validateOtpState(String otpKey, String attemptsKey, int maxAttempts) {
        String storedOtpHash = redisTemplate.opsForValue().get(otpKey);
        if (storedOtpHash == null || storedOtpHash.isBlank()) {
            return ApiResponse.badRequest("OTP expired or invalid. Please request a new OTP.");
        }

        String attemptsStr = redisTemplate.opsForValue().get(attemptsKey);
        int attempts = attemptsStr != null ? Integer.parseInt(attemptsStr) : 0;
        if (attempts >= maxAttempts) {
            Long ttl = redisTemplate.getExpire(attemptsKey, TimeUnit.MINUTES);
            return ApiResponse.badRequest(
                    ttl != null && ttl > 0
                            ? "Maximum OTP attempts reached. Please try again after " + ttl + " minute(s)."
                            : "Maximum OTP attempts reached. Please request a new OTP.");
        }
        return null;
    }

    @Override
    public void incrementOtpAttempts(String attemptsKey, int attemptsTtlMinutes) {
        String attemptsStr = redisTemplate.opsForValue().get(attemptsKey);
        int attempts = attemptsStr != null ? Integer.parseInt(attemptsStr) : 0;

        if (attempts == 0) {
            redisTemplate.opsForValue().set(attemptsKey, "1", attemptsTtlMinutes, TimeUnit.MINUTES);
        } else {
            redisTemplate.opsForValue().increment(attemptsKey);
        }
    }
}
