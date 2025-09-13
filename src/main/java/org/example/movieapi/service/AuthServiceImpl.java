package org.example.movieapi.service;


import lombok.RequiredArgsConstructor;
import org.example.movieapi.dto.AuthRequest;
import org.example.movieapi.dto.AuthResponse;
import org.example.movieapi.dto.RegisterRequest;
import org.example.movieapi.dto.RegisterResponse;
import org.example.movieapi.entity.Role;
import org.example.movieapi.entity.User;
import org.example.movieapi.repository.RoleRepository;
import org.example.movieapi.repository.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final JWTService jwtService;
    private final AuthenticationManager authenticationManager;
    private final UserService userService;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public AuthResponse login(AuthRequest request) {
        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        if (authentication.isAuthenticated()) {
            AuthResponse response = new AuthResponse(jwtService.generateToken(userService.loadUserByUsername(request.getUsername())));
            return response;
        }
        throw new RuntimeException("invalid credentials");
    }

    @Override
    public RegisterResponse register(RegisterRequest request) {


        Role role = roleRepository.findByName("USER")
                .orElse(Role
                        .builder()
                        .name("USER")
                        .build()
                );
        userRepository.findByUsername(request.getUsername()).ifPresent(user -> {
                    throw new RuntimeException("user already exists");
                }
        );

        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .roles(Set.of(role))
                .build();
        userRepository.save(user);
        return RegisterResponse.builder()
                .username(user.getUsername())
                .build();
    }
}
