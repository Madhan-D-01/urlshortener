package com.example.urlshortener.security;


import java.util.Date;

import org.springframework.stereotype.Service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

    private final String SECRET =
            "mySuperSecretKeyForJwtAuthentication";

    public String generateToken(
            String username) {

        return Jwts.builder()
                .subject(username)
                .issuedAt(
                    new Date()
                )
                .expiration(
                    new Date(
                        System.currentTimeMillis()
                        + 86400000
                    )
                )
                .signWith(
                    Keys.hmacShaKeyFor(
                        SECRET.getBytes()
                    )
                )
                .compact();
    }
}