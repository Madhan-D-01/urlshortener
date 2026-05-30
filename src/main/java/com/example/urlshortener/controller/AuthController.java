package com.example.urlshortener.controller;

import org.springframework.web.bind.annotation.PostMapping;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.urlshortener.dto.auth.AuthResponse;
import com.example.urlshortener.dto.auth.LoginRequest;
import com.example.urlshortener.dto.auth.RegisterRequest;
import com.example.urlshortener.service.AuthService;

import io.swagger.v3.oas.annotations.parameters.RequestBody;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public AuthResponse register(
            @RequestBody
            RegisterRequest request) {

        return authService.register(
                request);
    }

    @PostMapping("/login")
    public AuthResponse login(
            @RequestBody
            LoginRequest request) {

        return authService.login(
                request);
    }
}