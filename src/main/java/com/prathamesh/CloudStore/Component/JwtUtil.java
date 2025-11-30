package com.prathamesh.CloudStore.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class JwtUtil {
    @Value("${jwt.secret}")
    private  String SECRET;

    public String generateToken(String username, Long userId) {
        return Jwts.builder()
                .setSubject(username)  // or store userId
                .claim("id", userId)   // best: keep both
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60)) // 1h
                .signWith(SignatureAlgorithm.HS256, SECRET)
                .compact();
    }

    public Claims extractAllClaims(String token) {
        return Jwts.parser()
                .setSigningKey(SECRET)
                .parseClaimsJws(token)
                .getBody();
    }

    public String extractUsername(String token) {
        return extractAllClaims(token).getSubject();
    }

    public boolean isTokenValid(String token) {
        try {
            //  Parse claims (this will also verify the signature using the secret)
            Claims claims = extractAllClaims(token);

            // Check if token is expired
            return !claims.getExpiration().before(new Date());

        } catch (Exception e) {
            // Token is invalid (signature mismatch, expired, malformed, etc.)
            return false;
        }
    }

}
