package com.example.urlshortener.service;

import com.example.urlshortener.dto.auth.AuthResponse;
import com.example.urlshortener.dto.auth.LoginRequest;
import com.example.urlshortener.dto.auth.RegisterRequest;
import com.example.urlshortener.entity.User;
import com.example.urlshortener.exception.DuplicateShortCodeException;
import com.example.urlshortener.exception.ResourceNotFoundException;
import com.example.urlshortener.repository.UserRepository;
import com.example.urlshortener.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final JwtService jwtService;
    private final UserRepository userRepository;     
    private final PasswordEncoder passwordEncoder;     

    @Override
    public AuthResponse register(RegisterRequest request) {

       
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateShortCodeException(
                    "Username already taken: " + request.getUsername());
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateShortCodeException(
                    "Email already registered: " + request.getEmail());
        }

      
        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword())) // ← encode!
                .role("ROLE_USER")
                .build();

        userRepository.save(user);

       
        String token = jwtService.generateToken(request.getUsername());

        return AuthResponse.builder()
                .username(request.getUsername())
                .token(token)
                .build();
    }

    @Override
    public AuthResponse login(LoginRequest request) {

        
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found: " + request.getUsername()));

       
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new ResourceNotFoundException("Invalid credentials");
        }

        
        String token = jwtService.generateToken(user.getUsername());

        return AuthResponse.builder()
                .username(user.getUsername())
                .token(token)
                .build();
    }
}