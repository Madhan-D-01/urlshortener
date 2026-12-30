package com.example.urlshortener.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.urlshortener.dto.auth.AuthResponse;
import com.example.urlshortener.dto.auth.LoginRequest;
import com.example.urlshortener.dto.auth.RegisterRequest;
import com.example.urlshortener.service.AuthService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

	private final AuthService authService;
	private final com.example.urlshortener.rate_limit.RateLimiterService rateLimiter;

	@PostMapping("/register")
	public AuthResponse register(@jakarta.validation.Valid @RequestBody RegisterRequest request,
			jakarta.servlet.http.HttpServletRequest http) {
		checkLimit(http);
		return authService.register(request);
	}

	@PostMapping("/login")
	public AuthResponse login(@RequestBody LoginRequest request, jakarta.servlet.http.HttpServletRequest http) {
		checkLimit(http);
		return authService.login(request);
	}

	private void checkLimit(jakarta.servlet.http.HttpServletRequest http) {
		if (!rateLimiter.isAllowed("auth:" + http.getRemoteAddr())) {
			throw new com.example.urlshortener.exception.RateLimitExceededException(
					"Too many attempts. Try again in a minute.");
		}
	}
}