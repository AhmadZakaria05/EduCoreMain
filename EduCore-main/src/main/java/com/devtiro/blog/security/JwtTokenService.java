package com.devtiro.blog.security;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;

@Component
public class JwtTokenService {
    private static final String ALGORITHM = "HmacSHA256";
    private final ObjectMapper objectMapper;
    private final byte[] secret;
    private final long expirationSeconds;

    public JwtTokenService(ObjectMapper objectMapper,
                           @Value("${educore.security.jwt-secret}") String secret,
                           @Value("${educore.security.jwt-expiration-seconds:900}") long expirationSeconds) {
        this.objectMapper = objectMapper;
        this.secret = secret.getBytes(StandardCharsets.UTF_8);
        if (this.secret.length < 32) throw new IllegalArgumentException("JWT secret must be at least 32 bytes");
        if (expirationSeconds <= 0) throw new IllegalArgumentException("JWT expiration must be positive");
        this.expirationSeconds = expirationSeconds;
    }

    public String issue(Long adminId) {
        long now = Instant.now().getEpochSecond();
        try {
            String header = encode(objectMapper.writeValueAsBytes(Map.of("alg", "HS256", "typ", "JWT")));
            String payload = encode(objectMapper.writeValueAsBytes(Map.of(
                    "sub", adminId.toString(), "iat", now, "exp", now + expirationSeconds)));
            String content = header + "." + payload;
            return content + "." + encode(sign(content));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Could not encode access token", e);
        }
    }

    public Long verifyAndReadAdminId(String token) {
        String[] parts = token.split("\\.", -1);
        if (parts.length != 3) throw new InvalidAccessTokenException();
        String content = parts[0] + "." + parts[1];
        byte[] supplied;
        try {
            supplied = Base64.getUrlDecoder().decode(parts[2]);
        } catch (IllegalArgumentException e) {
            throw new InvalidAccessTokenException();
        }
        if (!MessageDigest.isEqual(sign(content), supplied)) throw new InvalidAccessTokenException();
        try {
            JsonNode header = objectMapper.readTree(Base64.getUrlDecoder().decode(parts[0]));
            JsonNode claims = objectMapper.readTree(Base64.getUrlDecoder().decode(parts[1]));
            if (!"HS256".equals(header.path("alg").asText())
                    || !"JWT".equals(header.path("typ").asText())
                    || claims.path("exp").asLong(0) <= Instant.now().getEpochSecond()) {
                throw new InvalidAccessTokenException();
            }
            return Long.valueOf(claims.path("sub").asText());
        } catch (IOException | IllegalArgumentException e) {
            throw new InvalidAccessTokenException();
        }
    }

    public long expirationSeconds() {
        return expirationSeconds;
    }

    private byte[] sign(String content) {
        try {
            Mac mac = Mac.getInstance(ALGORITHM);
            mac.init(new SecretKeySpec(secret, ALGORITHM));
            return mac.doFinal(content.getBytes(StandardCharsets.US_ASCII));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Could not sign access token", e);
        }
    }

    private String encode(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
