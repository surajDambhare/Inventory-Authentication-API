package com.actions.inventory.service;

import com.actions.inventory.model.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtService {

     private final SecretKey signingKey;
     private final Duration tokenExpiration;

     public JwtService(@Value("${app.jwt.secret}") String secret, @Value("${app.jwt.expiration-minutes}") long expirationMinutes) {
          this.signingKey = createSigningKey(secret);
          this.tokenExpiration = Duration.ofMinutes(expirationMinutes);
     }

     public String create(User user) {
            Instant issuedAt = Instant.now();
            Instant expiresAt = issuedAt.plus(tokenExpiration);

            return Jwts.builder()
                    .subject(user.getEmail())
                    .claim("role", user.getRole().name())
                    .issuedAt(Date.from(issuedAt))
                    .expiration(Date.from(expiresAt))
                    .id(UUID.randomUUID().toString())
                    .signWith(signingKey)
                    .compact();
     }

     public Jws<Claims> parse(String token) {
          return Jwts.parser()
                  .verifyWith(signingKey)
                  .build()
                  .parseSignedClaims(token);
     }

     public String getEmailFromToken(String token) {
          return parse(token).getPayload().getSubject();
     }

     public String getTokenId(String token) {
          return parse(token).getPayload().getId();
     }

     public long getExpirationInSeconds() {
          return tokenExpiration.toSeconds();
     }

     private SecretKey createSigningKey(String secret) {
         byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);

         if (keyBytes.length < 32) {
          throw new IllegalArgumentException( "JWT secret must be at least 32 bytes for HS256");
         }

         return Keys.hmacShaKeyFor(keyBytes);
     }
}