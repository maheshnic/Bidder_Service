package com.nic.bidder.service.ServiceImpl;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.nic.bidder.service.Service.CaptchaTokenService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class CaptchaTokenServiceImpl implements CaptchaTokenService {

    private static final long EXPIRATION_TIME_SECONDS = 5 * 60;

    @Value("${spring.key}")
    private String secretKey;

    private final Cache<String, Boolean> usedTokens = Caffeine.newBuilder()
            .expireAfterWrite(EXPIRATION_TIME_SECONDS + 60, TimeUnit.SECONDS)
            .maximumSize(10_000) // tune as needed
            .build();

    private SecretKey getSigningKey() {
        byte[] keyBytes = Base64.getDecoder().decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    @Override
    public String generateCaptchaToken(String captchaText) {
        String captchaId = UUID.randomUUID().toString();
        Instant now = Instant.now();

        return Jwts.builder()
                .id(captchaId)
                .claim("captchaText", captchaText)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(EXPIRATION_TIME_SECONDS)))
                .issuer("captcha")
                .audience().add("ebg-bidder-service").and()
                .signWith(getSigningKey())
                .compact();
    }

    @Override
    public String validateCaptchaToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(getSigningKey())
                    .requireIssuer("captcha")
                    .requireAudience("ebg-bidder-service")
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            String tokenId = claims.getId();
            if (tokenId == null || tokenId.isBlank()) {
                log.warn("Captcha token missing ID");
                return null;
            }

            String captchaText = claims.get("captchaText", String.class);
            if (captchaText == null || captchaText.isBlank()) {
                log.warn("Captcha text missing for tokenId={}", tokenId);
                return null;
            }

            // one-time-use enforcement using Caffeine (time-limited)
            Boolean existing = usedTokens.asMap().putIfAbsent(tokenId, Boolean.TRUE);
            if (existing != null) {
                log.warn("Captcha token reused: tokenId={}", tokenId);
                return null;
            }

            return captchaText;

        } catch (ExpiredJwtException e) {
            String id = (e.getClaims() != null) ? e.getClaims().getId() : "unknown";
            log.warn("Expired captcha token: tokenId={}", id);
            return null;
        } catch (JwtException e) {
            log.warn("Invalid captcha token: {}", e.getMessage());
            return null;
        } catch (Exception e) {
            log.error("Unexpected error validating captcha token", e);
            return null;
        }
    }
}
