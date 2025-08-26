package com.eshop.shared.security;

import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.text.ParseException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Slf4j
@Component
public class JwtUtil {

    private final String jwtSecret;
    private final long jwtExpirationHours;

    public JwtUtil(@Value("${jwt.secret}") String jwtSecret,
                   @Value("${jwt.expiration-hours:24}") long jwtExpirationHours) {
        this.jwtSecret = jwtSecret;
        this.jwtExpirationHours = jwtExpirationHours;
    }

    public String generateToken(UUID userId, String email, List<String> roles) {
        try {
            Instant now = Instant.now();
            Instant expiration = now.plus(jwtExpirationHours, ChronoUnit.HOURS);

            JWTClaimsSet claimsSet = new JWTClaimsSet.Builder()
                    .subject(userId.toString())
                    .claim("email", email)
                    .claim("roles", roles)
                    .issueTime(Date.from(now))
                    .expirationTime(Date.from(expiration))
                    .build();

            SignedJWT signedJWT = new SignedJWT(
                    new JWSHeader(JWSAlgorithm.HS256),
                    claimsSet
            );

            signedJWT.sign(new MACSigner(jwtSecret.getBytes()));
            return signedJWT.serialize();

        } catch (Exception e) {
            log.error("Error generating JWT token", e);
            throw new RuntimeException("Failed to generate JWT token", e);
        }
    }

    public JWTClaimsSet validateToken(String token) {
        try {
            SignedJWT signedJWT = SignedJWT.parse(token);
            
            JWSVerifier verifier = new MACVerifier(jwtSecret.getBytes());
            if (!signedJWT.verify(verifier)) {
                throw new RuntimeException("Invalid JWT signature");
            }

            JWTClaimsSet claims = signedJWT.getJWTClaimsSet();
            
            // Check expiration
            Date expiration = claims.getExpirationTime();
            if (expiration != null && expiration.before(new Date())) {
                throw new RuntimeException("JWT token has expired");
            }

            return claims;

        } catch (ParseException | JOSEException e) {
            log.error("Error validating JWT token", e);
            throw new RuntimeException("Invalid JWT token", e);
        }
    }

    public UUID extractUserId(String token) {
        JWTClaimsSet claims = validateToken(token);
        try {
            return UUID.fromString(claims.getSubject());
        } catch (Exception e) {
            throw new RuntimeException("Invalid user ID in JWT token", e);
        }
    }

    public String extractEmail(String token) {
        JWTClaimsSet claims = validateToken(token);
        try {
            return claims.getStringClaim("email");
        } catch (ParseException e) {
            throw new RuntimeException("Invalid email in JWT token", e);
        }
    }

    @SuppressWarnings("unchecked")
    public List<String> extractRoles(String token) {
        JWTClaimsSet claims = validateToken(token);
        try {
            return (List<String>) claims.getClaim("roles");
        } catch (Exception e) {
            throw new RuntimeException("Invalid roles in JWT token", e);
        }
    }
}