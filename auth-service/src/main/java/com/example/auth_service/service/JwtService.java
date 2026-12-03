
package com.example.auth_service.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.List;
import java.util.Locale;

@Service
public class JwtService {

    private final SecretKey secretKey;
    private final long expirationMs;

    public JwtService(
            @Value("${jwt.secret-base64}") String secret,
            @Value("${jwt.expiration-ms}") long expirationMs) {

        this.secretKey = Keys.hmacShaKeyFor(
                Decoders.BASE64.decode(secret));

        this.expirationMs = expirationMs;
    }

    public String generateToken(String email, String role) {

        String authority = role.toUpperCase(Locale.ROOT);

        if (!authority.startsWith("ROLE_")) {
            authority = "ROLE_" + authority;
        }

        return Jwts.builder()
                .subject(email)
                .claim("roles", List.of(authority))
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis()
                        + expirationMs))
                .signWith(secretKey)
                .compact();
    }

    public String extractEmail(String token) {
        return extractClaims(token).getSubject();
    }

    public boolean isValid(String token) {
        try {
            extractClaims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isValid(String token, UserDetails userDetails) {
        try {
            String email = extractEmail(token);

            return email.equals(userDetails.getUsername())
                    && isValid(token);
        } catch (Exception e) {
            return false;
        }
    }

    private Claims extractClaims(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}










//package com.example.auth_service.service;
//
//import io.jsonwebtoken.Jwts;
//import io.jsonwebtoken.io.Decoders;
//import io.jsonwebtoken.security.Keys;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.security.core.userdetails.UserDetails;
//import org.springframework.stereotype.Service;
//
//import javax.crypto.SecretKey;
//import java.nio.charset.StandardCharsets;
//import java.util.Date;
//import java.util.List;
//
//@Service
//public class JwtService {
//
//    private final SecretKey secretKey;
//    private final long expirationMs;
//
//    public JwtService(
//            @Value("${jwt.secret-base64}") String secret,
//            @Value("${jwt.expiration-ms}") long expirationMs) {
//
//        this.secretKey = Keys.hmacShaKeyFor(
//                Decoders.BASE64.decode(secret));
//
//        this.expirationMs = expirationMs;
//    }
////    private final String secret="change-this-to-a-long-random-secret-key-123456789";
////    private final SecretKey key= Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
//
//    public String generateToken(String email,String role){
//        return Jwts.builder().subject(email).claim("roles", List.of("ROLE_" + role.toUpperCase())).issuedAt(new Date()).expiration(new Date(System.currentTimeMillis() + expirationMs))
//                .signWith(secretKey).compact();
//    }
//    public String extractEmail(String token){
//        return Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token).getPayload().getSubject();
//    }
//    public boolean isValid(String token){
//        try{
//            Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token);
//            return true;
//        }catch(Exception e){
//            return false;
//        }
//    }
//    public boolean isValid(String token, UserDetails userDetails) {
//
//        String email = extractEmail(token);
//
//        return email.equals(userDetails.getUsername());
//    }
//
//
//}
