package com.awal.demo.userPart.auth.service;

import java.util.Date;
import java.util.UUID;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

    public final SecretKey secretKey; 
    public final long expirationDate; 
    
    public JwtService(@Value("${jwt.secret}") String secretBase64, @Value("${jwt.expiration}")long expirationDate)
    {
        byte[] secretBytes = Decoders.BASE64.decode(secretBase64);
        this.secretKey = Keys.hmacShaKeyFor(secretBytes);
        this.expirationDate = expirationDate;
    }

    public String generateRefreshToken()
    {
        return UUID.randomUUID().toString();
    }

    public String generateToken(String id, String role)
    {
        Date now = new Date();

        return Jwts.builder()
            .subject(id)
            .claim("role", role)
            .issuedAt(now)
            .expiration(new Date(now.getTime() + expirationDate))
            .signWith(secretKey)
            .compact();
    }

    public Claims extractAllClaims(String token)
    {
        return Jwts.parser()
        .verifyWith(secretKey)
        .build()
        .parseSignedClaims(token)
        .getPayload();
    }

    public Long extractUserId(String token)
    {
        return Long.parseLong(extractAllClaims(token).getSubject());
    }

    public boolean validateToken(String token)
    {
        try
        {
            extractAllClaims(token);
            return true;
        }
        catch(JwtException e)
        {
            return false;
        }
    }
}
