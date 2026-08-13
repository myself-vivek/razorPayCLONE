package com.projectsByVivek.razorPayM.merchantService.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Component
public class JwtUtil {
    @Value("${jwt.jwt-secret-key}")
    public String key;

    public SecretKey getSecretKey(){
        return Keys.hmacShaKeyFor(key.getBytes(StandardCharsets.UTF_8));
    }

    public String generateAccessToken(String email, UUID merchantId, String roles){
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(email)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(60 * 60 * 24 * 12)))
                .claim("merchant_id",merchantId)
                .claim("roles", roles)
                .signWith(getSecretKey())
                .compact();
    }

    public Claims verifyAccessToken(String token){
        return Jwts
                .parser()
                .verifyWith(getSecretKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String extractRole(Claims claims){
        return claims.get("roles",String.class);
    }

    public String extractMerchantId(Claims claims){
        return claims.get("merchant_id",String.class);
    }
}
