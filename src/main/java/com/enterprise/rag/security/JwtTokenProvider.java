package com.enterprise.rag.security;

import com.enterprise.rag.config.JwtProperties;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@Component
public class JwtTokenProvider {

    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final String JWT_ALGORITHM = "HS256";
    private static final String ISSUER = "enterprise-rag";
    private static final int MIN_SECRET_BYTES = 32;
    private static final long MIN_EXPIRATION_MINUTES = 1;
    private static final long MAX_EXPIRATION_MINUTES = 60L * 24 * 30;

    private static final Base64.Encoder BASE64_URL_ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder BASE64_URL_DECODER = Base64.getUrlDecoder();

    private final ObjectMapper objectMapper;
    private final byte[] secret;
    private final long expirationSeconds;
    private final String encodedHeader;

    public JwtTokenProvider(JwtProperties properties, ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        this.secret = resolveSecret(properties.getSecret());
        this.expirationSeconds = resolveExpirationSeconds(properties.getExpirationMinutes());
        this.encodedHeader = encodeJson(Map.of("alg", JWT_ALGORITHM, "typ", "JWT"));
    }

    public long getExpirationSeconds() {
        return expirationSeconds;
    }

    public String generateToken(Long userId, String username) {
        long now = Instant.now().getEpochSecond();
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("iss", ISSUER);
        payload.put("sub", username);
        payload.put("uid", userId);
        payload.put("iat", now);
        payload.put("exp", now + expirationSeconds);

        String encodedPayload = encodeJson(payload);
        String signingInput = encodedHeader + "." + encodedPayload;
        String signature = BASE64_URL_ENCODER.encodeToString(sign(signingInput));
        return signingInput + "." + signature;
    }

    public ParsedToken parseToken(String token) {
        if (token == null || token.isBlank()) {
            throw new JwtException("Token 不能为空");
        }
        String[] parts = token.trim().split("\\.");
        if (parts.length != 3 || parts[0].isBlank() || parts[1].isBlank() || parts[2].isBlank()) {
            throw new JwtException("Token 格式错误");
        }
        try {
            Map<String, Object> header = objectMapper.readValue(
                    BASE64_URL_DECODER.decode(parts[0]),
                    new TypeReference<Map<String, Object>>() {
                    }
            );
            if (!JWT_ALGORITHM.equals(header.get("alg"))) {
                throw new JwtException("Token 算法不受支持");
            }

            byte[] providedSignature = BASE64_URL_DECODER.decode(parts[2]);
            byte[] expectedSignature = sign(parts[0] + "." + parts[1]);
            if (!MessageDigest.isEqual(expectedSignature, providedSignature)) {
                throw new JwtException("Token 签名校验失败");
            }

            Map<String, Object> payload = objectMapper.readValue(
                    BASE64_URL_DECODER.decode(parts[1]),
                    new TypeReference<Map<String, Object>>() {
                    }
            );

            Object issuer = payload.get("iss");
            if (issuer != null && !ISSUER.equals(issuer)) {
                throw new JwtException("Token 签发方不正确");
            }
            Object subject = payload.get("sub");
            Object userId = payload.get("uid");
            Object expiresAt = payload.get("exp");
            if (!(subject instanceof String username) || username.isBlank()
                    || !(userId instanceof Number uid) || !(expiresAt instanceof Number exp)) {
                throw new JwtException("Token 载荷不完整");
            }

            long expiresAtSeconds = exp.longValue();
            long now = Instant.now().getEpochSecond();
            if (expiresAtSeconds <= now) {
                throw new JwtException("Token 已过期");
            }
            return new ParsedToken(uid.longValue(), username, expiresAtSeconds);
        } catch (JwtException ex) {
            throw ex;
        } catch (IllegalArgumentException | NullPointerException ex) {
            throw new JwtException("Token 格式错误");
        } catch (Exception ex) {
            throw new JwtException("Token 解析失败");
        }
    }

    private byte[] resolveSecret(String configuredSecret) {
        if (configuredSecret != null && !configuredSecret.isBlank()) {
            byte[] keyBytes = configuredSecret.getBytes(StandardCharsets.UTF_8);
            if (keyBytes.length >= MIN_SECRET_BYTES) {
                return keyBytes;
            }
            log.warn("JWT_SECRET 长度不足 {} 字节，已改生成本次运行的临时密钥", MIN_SECRET_BYTES);
        } else {
            log.warn("未配置 JWT_SECRET，已生成本次运行的临时密钥；重启后旧 Token 将失效");
        }
        byte[] randomKey = new byte[MIN_SECRET_BYTES];
        new SecureRandom().nextBytes(randomKey);
        return randomKey;
    }

    private long resolveExpirationSeconds(long expirationMinutes) {
        long minutes = expirationMinutes;
        if (minutes < MIN_EXPIRATION_MINUTES) {
            minutes = 720;
        }
        if (minutes > MAX_EXPIRATION_MINUTES) {
            minutes = MAX_EXPIRATION_MINUTES;
        }
        return minutes * 60;
    }

    private String encodeJson(Map<String, Object> value) {
        try {
            return BASE64_URL_ENCODER.encodeToString(objectMapper.writeValueAsBytes(value));
        } catch (JacksonException ex) {
            throw new IllegalStateException("Token 编码失败", ex);
        }
    }

    private byte[] sign(String signingInput) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(new SecretKeySpec(secret, HMAC_ALGORITHM));
            return mac.doFinal(signingInput.getBytes(StandardCharsets.US_ASCII));
        } catch (Exception ex) {
            throw new IllegalStateException("Token 签名失败", ex);
        }
    }

    public record ParsedToken(Long userId, String username, long expiresAt) {
    }
}
