package org.example.movieapi.controller;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.movieapi.dto.AuthRequest;
import org.example.movieapi.dto.AuthResponse;
import org.example.movieapi.dto.RegisterRequest;
import org.example.movieapi.dto.RegisterResponse;
import org.example.movieapi.service.AuthServiceImpl;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {


    private final AuthServiceImpl authService;


    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody AuthRequest request) {
        return authService.login(request);
    }

    @PostMapping("/register")
    public RegisterResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }
}