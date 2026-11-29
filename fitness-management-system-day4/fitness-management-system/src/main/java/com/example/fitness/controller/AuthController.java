package com.example.fitness.controller;

import com.example.fitness.dto.RegisterRequest;
import com.example.fitness.exception.DuplicateResourceException;
import com.example.fitness.model.AppUser;
import com.example.fitness.repository.AppUserRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** Public endpoint: anyone can create a normal (ROLE_USER) login account. */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(AppUserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> register(@Valid @RequestBody RegisterRequest request) {
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new DuplicateResourceException("Username already taken: " + request.getUsername());
        }
        userRepository.save(new AppUser(request.getUsername(),
                passwordEncoder.encode(request.getPassword()), "ROLE_USER"));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "User registered. Log in with Basic Auth as " + request.getUsername()));
    }
}
