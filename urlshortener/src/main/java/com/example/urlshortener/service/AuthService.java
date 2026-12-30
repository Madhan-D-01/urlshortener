package com.example.urlshortener.service;
import com.example.urlshortener.dto.auth.AuthResponse;
import com.example.urlshortener.dto.auth.LoginRequest;
import com.example.urlshortener.dto.auth.RegisterRequest;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);
}