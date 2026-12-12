package com.connect.service;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Date;
import java.util.List;

import javax.crypto.SecretKey;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.connect.config.AuthProperties;
import com.connect.entity.Student;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

/** Issues and validates signed session JWTs. */
@Service
public class JwtService {

    private static final Logger log = LoggerFactory.getLogger(JwtService.class);
    private static final SecureRandom RANDOM = new SecureRandom();

    private final SecretKey primaryKey;
    private final List<SecretKey> validKeys;
    private final long expirationSeconds;

    public JwtService(AuthProperties authProperties) {
        String secret = authProperties.jwtSecret();
        SecretKey configuredKey = (secret == null || secret.isBlank()) ? null
                : Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));

        // The persistent file key is always accepted as well, so switching
        // between an env-provided secret and the dev fallback never signs users
        // out mid-session. New tokens always use the configured primary key.
        SecretKey fileKey = keyFromFile(authProperties.jwtSecretFile(), configuredKey == null);

        if (configuredKey != null) {
            this.primaryKey = configuredKey;
            this.validKeys = fileKey == null ? List.of(configuredKey) : List.of(configuredKey, fileKey);
        } else {
            if (fileKey == null) throw new IllegalStateException("No JWT signing key is available");
            this.primaryKey = fileKey;
            this.validKeys = List.of(fileKey);
            log.info("Using persistent local signing key at {} (sessions survive restarts)",
                    authProperties.jwtSecretFile());
        }
        this.expirationSeconds = authProperties.jwtExpirationSeconds();
    }

    private static SecretKey keyFromFile(String file, boolean createIfMissing) {
        Path path = Paths.get(file == null || file.isBlank() ? "./.jwt-secret" : file);
        try {
            String stored = null;
            if (Files.exists(path)) stored = Files.readString(path).trim();
            if ((stored == null || stored.isBlank()) && createIfMissing) {
                byte[] bytes = new byte[48];
                RANDOM.nextBytes(bytes);
                stored = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
                Path parent = path.toAbsolutePath().getParent();
                if (parent != null) Files.createDirectories(parent);
                Files.writeString(path, stored);
            }
            return (stored == null || stored.isBlank()) ? null
                    : Keys.hmacShaKeyFor(stored.getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read or create the JWT signing key file: " + path, e);
        }
    }

    /** Mint a JWT whose subject is the student's id, with the email as a claim. */
    public String issueToken(Student student) {
        Instant now = Instant.now();
        Instant expiry = now.plusSeconds(expirationSeconds);
        return Jwts.builder()
                .subject(String.valueOf(student.getId()))
                .claim("email", student.getEmail())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiry))
                .signWith(primaryKey)
                .compact();
    }

    /** Seconds until an issued token expires (useful for the client). */
    public long getExpirationSeconds() {
        return expirationSeconds;
    }

    /** Validates signature and expiry against every still-trusted signing key. */
    public Jws<Claims> parse(String token) {
        JwtException last = null;
        for (SecretKey key : new ArrayList<>(validKeys)) {
            try {
                return Jwts.parser().verifyWith(key).build().parseSignedClaims(token);
            } catch (JwtException e) {
                last = e;
            }
        }
        throw last != null ? last : new JwtException("No signing key available");
    }
}
