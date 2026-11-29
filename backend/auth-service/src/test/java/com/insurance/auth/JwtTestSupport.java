package com.insurance.auth;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;

import javax.crypto.SecretKey;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.test.context.DynamicPropertyRegistry;

final class JwtTestSupport {

    private static final String SECRET = createSecret();
    private static final SecretKey KEY =
            Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));

    private JwtTestSupport() {
    }

    static void registerProperties(DynamicPropertyRegistry registry) {
        registry.add("jwt.secret", () -> SECRET);
        registry.add("jwt.expiration", () -> "3600000");
    }

    static String token(String role) {
        return token(role, Instant.now().plusSeconds(300));
    }

    static String expiredToken(String role) {
        return token(role, Instant.now().minusSeconds(30));
    }

    static String wrongAlgorithmToken(String role) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject("claims@example.test")
                .claim("role", role)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(300)))
                .signWith(KEY, Jwts.SIG.HS384)
                .compact();
    }

    private static String token(String role, Instant expiresAt) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject("claims@example.test")
                .claim("role", role)
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiresAt))
                .signWith(KEY, Jwts.SIG.HS256)
                .compact();
    }

    private static String createSecret() {
        byte[] bytes = new byte[48];
        new SecureRandom().nextBytes(bytes);
        return Base64.getEncoder().encodeToString(bytes);
    }
}
