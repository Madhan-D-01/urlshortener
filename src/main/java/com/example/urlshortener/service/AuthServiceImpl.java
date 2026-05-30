package com.example.urlshortener.service;
import com.example.urlshortener.dto.auth.AuthResponse;
import com.example.urlshortener.dto.auth.LoginRequest;
import com.example.urlshortener.dto.auth.RegisterRequest;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    @Override
    public AuthResponse register(
            RegisterRequest request) {

        return AuthResponse.builder()
                .username(request.getUsername())
                .token("dummy-token")
                .build();
    }

    @Override
    public AuthResponse login(
            LoginRequest request) {

        return AuthResponse.builder()
                .username(request.getUsername())
                .token("dummy-token")
                .build();
    }
}