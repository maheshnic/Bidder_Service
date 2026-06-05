package com.nic.bidder.service.Util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

@Service
public class JwtUtil {

    @Value("${spring.key}")
    private String secretBase64;

    private static final long expirationSeconds = 60 * 60;
    private static final long refreshGraceSeconds = 15 * 60;

    private final RedisTemplate<String, String> redis;

    public JwtUtil(RedisTemplate<String, String> redisTemplate) {
        this.redis = redisTemplate;
    }

    /* ==================== Core helpers ==================== */

    private SecretKey key() {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(secretBase64));
    }

    private Claims parse(String token) {
        return Jwts.parser().verifyWith(key()).build()
                .parseSignedClaims(token).getPayload();
    }

    private Claims parseAllowExpired(String token) {
        try {
            return parse(token);
        } catch (ExpiredJwtException ex) {
            return ex.getClaims();
        }
    }

    public <T> T extractClaim(String token, Function<Claims, T> resolver) {
        return resolver.apply(parse(token));
    }

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public String extractUsernameAllowExpired(String token) {
        return parseAllowExpired(token).getSubject();
    }

    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    public boolean isExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    public String extractJti(String token) {
        return extractClaim(token, Claims::getId);
    }

    /** Optional helpers for app logic */
    public Long extractUserId(String token) {
        Number n = extractClaim(token, c -> c.get("uid", Number.class));
        return n == null ? null : n.longValue();
    }
    public String extractUUID(String token) {
        return extractClaim(token, c -> c.get("uuid", String.class));
    }
    public String extractName(String token) {
        return extractClaim(token, c -> c.get("uname", String.class));
    }
    public Long extractRoleId(String token) {
        Number n = extractClaim(token, c -> c.get("rid", Number.class));
        return n == null ? null : n.longValue();
    }
    public String extractRoleName(String token) {
        return extractClaim(token, c -> c.get("rname", String.class));
    }
    public String extractSessionId(String token) {
        return extractClaim(token, c -> c.get("sid", String.class));
    }

    public String extractJtiAllowExpired(String token) {
        return parseAllowExpired(token).getId();
    }

    /* ==================== Issue / Validate / Revoke ==================== */

    /**
     * Generates a JWT and:
     *  - whitelists its JTI in Redis (jwt:jti:&lt;jti&gt;)
     *  - enforces single active session per user (jwt:user:&lt;username&gt;:jti)
     */
    public String generateToken(String username,
                                Long userId,
                                String uuid,
                                String name,
                                Long roleId,
                                String roleName,
                                String sessionId) {

        Instant now = Instant.now();
        String jti = UUID.randomUUID().toString();

        String jwt = Jwts.builder()
                .id(jti)
                .subject(username)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(expirationSeconds)))
                .claim("uid", userId)
                .claim("uuid", uuid)
                .claim("uname", name)
                .claim("rid", roleId)
                .claim("rname", roleName)
                .claim("sid", sessionId)
                .signWith(key(), Jwts.SIG.HS256)
                .compact();

        // Whitelist this JTI
        String jtiKey = "jwt:jti:" + jti;
        redis.opsForValue().set(jtiKey, "1", expirationSeconds + refreshGraceSeconds, TimeUnit.SECONDS);

        // Enforce single active session per username
        String userJtiKey = "jwt:user:" + username + ":jti";
        String prevJti = redis.opsForValue().get(userJtiKey);
        if (prevJti != null) {
            redis.delete("jwt:jti:" + prevJti);
        }
        redis.opsForValue().set(userJtiKey, jti, expirationSeconds + refreshGraceSeconds, TimeUnit.SECONDS);

        return jwt;
    }

    /**
     * Validates token against expected username and Redis whitelist.
     * Returns true only if subject matches, token not expired, and JTI is whitelisted.
     */
    public boolean validateToken(String token, String expectedUsername) {
        try {
            String username = extractUsername(token);
            if (!expectedUsername.equals(username) || isExpired(token)) {
                return false;
            }
            String jti = extractJti(token);
            Boolean allowed = redis.hasKey("jwt:jti:" + jti);
            return allowed != null && allowed;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Validates a token for refresh purposes.
     * The token may be expired, but it must still be signed correctly, match the user,
     * and remain present in the Redis whitelist.
     */
    public boolean validateRefreshToken(String token, String expectedUsername) {
        try {
            Claims claims = parseAllowExpired(token);
            String username = claims.getSubject();
            if (!expectedUsername.equals(username)) {
                return false;
            }

            String jti = claims.getId();
            if (jti == null || jti.isBlank()) {
                return false;
            }

            Boolean allowed = redis.hasKey("jwt:jti:" + jti);
            return allowed != null && allowed;
        } catch (Exception e) {
            return false;
        }
    }

    /** Logout/revoke helper */
    public void revokeToken(String token) {
        try {
            String jti = extractJti(token);
            redis.delete("jwt:jti:" + jti);
            String username = extractUsernameAllowExpired(token);
            if (username != null && !username.isBlank()) {
                redis.delete("jwt:user:" + username + ":jti");
            }
        } catch (Exception ignored) {}
    }
}
