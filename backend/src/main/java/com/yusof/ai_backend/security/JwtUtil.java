package com.yusof.ai_backend.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

@Component
public class JwtUtil {

    //  CHANGE THIS TO A LONG RANDOM SECRET (at least 32 chars)
    private final String SECRET = "my-super-secret-key-for-jwt-which-is-very-long";

    private final Key key = Keys.hmacShaKeyFor(SECRET.getBytes());

    //  Token validity (1 day)
    private final long EXPIRATION = 1000 * 60 * 60 * 24;

    //  GENERATE TOKEN
    public String generateToken(String subject) {

        return Jwts.builder()
                .setSubject(subject) // usually email or userId
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    //  EXTRACT SUBJECT (email or userId)
    public String extract(String token) {
        return getClaims(token).getSubject();
    }

    //  EXTRACT USER ID (USED IN YOUR PROJECT)
    public Long extractUserId(String token) {
        return Long.parseLong(extract(token));
    }

    //  CHECK EXPIRATION
    public boolean isExpired(String token) {
        return getClaims(token).getExpiration().before(new Date());
    }

    // VALIDATE TOKEN
    public boolean validate(String token, String subject) {
        return extract(token).equals(subject) && !isExpired(token);
    }

    //INTERNAL: PARSE CLAIMS
    private Claims getClaims(String token) {

        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}