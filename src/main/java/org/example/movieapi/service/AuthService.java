package org.example.movieapi.service;


import org.example.movieapi.dto.AuthRequest;
import org.example.movieapi.dto.AuthResponse;
import org.example.movieapi.dto.RegisterRequest;
import org.example.movieapi.dto.RegisterResponse;

public interface AuthService {
    AuthResponse login(AuthRequest request);

    RegisterResponse register(RegisterRequest request);
}
