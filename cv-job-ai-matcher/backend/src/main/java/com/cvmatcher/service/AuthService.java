package com.cvmatcher.service;

import com.cvmatcher.dto.request.LoginRequest;
import com.cvmatcher.dto.request.RegisterRequest;
import com.cvmatcher.dto.response.AuthResponse;
import com.cvmatcher.exception.BadRequestException;
import com.cvmatcher.exception.UnauthorizedException;
import com.cvmatcher.model.User;
import com.cvmatcher.repository.UserRepository;
import com.cvmatcher.util.TextCleaner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public AuthResponse register(RegisterRequest request) {
        if (TextCleaner.isBlank(request.username()) || TextCleaner.isBlank(request.password()) || request.role() == null) {
            throw new BadRequestException("Username, password and role are required");
        }
        if (userRepository.existsByUsername(request.username())) {
            throw new BadRequestException("Username already exists");
        }
        User user = new User();
        user.setUsername(TextCleaner.clean(request.username()));
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(request.role());
        User saved = userRepository.save(user);
        log.info("User registered. id={}, role={}", saved.getId(), saved.getRole());
        return new AuthResponse(saved.getId(), saved.getUsername(), saved.getRole(), "Registration successful");
    }

    public AuthResponse login(LoginRequest request) {
        if (TextCleaner.isBlank(request.username()) || TextCleaner.isBlank(request.password())) {
            throw new BadRequestException("Username and password are required");
        }
        User user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid credentials");
        }
        log.info("User login successful. id={}, role={}", user.getId(), user.getRole());
        return new AuthResponse(user.getId(), user.getUsername(), user.getRole(), "Login successful");
    }
}
