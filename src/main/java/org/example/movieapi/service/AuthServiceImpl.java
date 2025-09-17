package org.example.movieapi.service;

import lombok.RequiredArgsConstructor;
import org.example.movieapi.entity.User;
import org.example.movieapi.entity.Role;
import org.example.movieapi.dto.AuthRequest;
import org.example.movieapi.dto.AuthResponse;
import org.example.movieapi.dto.RegisterRequest;
import org.example.movieapi.dto.RegisterResponse;
import org.example.movieapi.repository.RoleRepository;
import org.example.movieapi.repository.UserRepository;
import org.example.movieapi.security.CustomUserDetails;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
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
            AuthResponse response = new AuthResponse(jwtService.generateToken((CustomUserDetails) userService.loadUserByUsername(request.getUsername())));
            return response;
        }
        throw new RuntimeException("invalid credentials");
    }

    @Override
    public RegisterResponse register(RegisterRequest request) {

        Role role = roleRepository.findByName("USER").get();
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
