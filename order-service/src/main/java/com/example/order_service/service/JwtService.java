package com.example.order_service.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.List;

@Service
public class JwtService {
    private final SecretKey secretKey;

    public JwtService(@Value("${jwt.secret-base64}") String secret){
        byte[] keyBytes= Decoders.BASE64.decode(secret);
        this.secretKey= Keys.hmacShaKeyFor(keyBytes);
    }

    public Claims extractClaims(String token){
        return Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token).getPayload();
    }

    public String extractEmail(String token){
        return extractClaims(token).getSubject();
    }

    public List<String> extractRoles(String token){
        Object value=extractClaims(token).get("roles");
        if(!(value instanceof  List<?>roles)){
            return List.of();
        }
        return roles.stream().filter(String.class::isInstance)
                .map(String.class::cast).toList();
    }

}
