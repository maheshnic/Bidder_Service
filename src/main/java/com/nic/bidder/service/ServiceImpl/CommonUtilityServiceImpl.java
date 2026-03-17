package com.nic.bidder.service.ServiceImpl;

import com.nic.bidder.service.Response.ApiResponse;
import com.nic.bidder.service.Service.CommonUtilityService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.Random;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class CommonUtilityServiceImpl implements CommonUtilityService {

    private final StringRedisTemplate redisTemplate;

    @Override
    public String generateOTP() {
        Random otp = new Random();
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
}
