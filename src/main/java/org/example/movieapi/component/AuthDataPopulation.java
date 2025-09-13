package org.example.movieapi.component;

import lombok.RequiredArgsConstructor;
import org.example.movieapi.entity.Role;
import org.example.movieapi.entity.User;
import org.example.movieapi.repository.RoleRepository;
import org.example.movieapi.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@RequiredArgsConstructor
public class AuthDataPopulation implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        Role userRole = roleRepository.findByName("USER")
                .orElseGet(() -> roleRepository.save(
                        Role.builder()
                                .name("USER")
                                .build()
                ));

        Role adminRole = roleRepository.findByName("ADMIN")
                .orElseGet(() -> roleRepository.save(
                        Role.builder()
                                .name("ADMIN")
                                .build()
                ));

        userRepository.findByUsername("user")
                .orElseGet(() -> userRepository.save(
                        User.builder()
                                .roles(Set.of(userRole))
                                .username("user")
                                .password(passwordEncoder.encode("1234"))
                                .build()
                ));

        userRepository.findByUsername("admin")
                .orElseGet(() -> userRepository.save(
                        User.builder()
                                .roles(Set.of(userRole, adminRole))
                                .username("admin")
                                .password(passwordEncoder.encode("1234"))
                                .build()
                ));
    }
}
