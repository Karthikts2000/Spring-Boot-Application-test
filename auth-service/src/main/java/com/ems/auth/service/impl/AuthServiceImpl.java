package com.ems.auth.service.impl;

import com.ems.auth.dto.AuthResponse;
import com.ems.auth.dto.LoginRequest;
import com.ems.auth.dto.RegisterRequest;
import com.ems.auth.dto.UserDto;
import com.ems.auth.dto.ValidateTokenResponse;
import com.ems.auth.entity.User;
import com.ems.auth.exception.BusinessException;
import com.ems.auth.exception.ResourceNotFoundException;
import com.ems.auth.mapper.UserMapper;
import com.ems.auth.repository.UserRepository;
import com.ems.auth.security.JwtService;
import com.ems.auth.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Default implementation of {@link AuthService}.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final UserMapper userMapper;

    @Override
    @Transactional
    public UserDto register(RegisterRequest request) {
        log.info("Registering new user '{}'", request.getUsername());

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BusinessException("Username already exists: " + request.getUsername());
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Email already exists: " + request.getEmail());
        }

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .build();

        User saved = userRepository.save(user);
        log.info("User '{}' registered with id {}", saved.getUsername(), saved.getId());
        return userMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        log.info("Authenticating '{}'", request.getUsernameOrEmail());

        // Resolve the actual username first (login may use email).
        User user = userRepository.findByUsernameOrEmail(
                        request.getUsernameOrEmail(), request.getUsernameOrEmail())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found: " + request.getUsernameOrEmail()));

        // Delegate credential verification to Spring Security.
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(user.getUsername(), request.getPassword()));

        String token = jwtService.generateToken(user.getUsername(), user.getRole().name());
        log.info("Issued JWT for '{}'", user.getUsername());

        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .username(user.getUsername())
                .role(user.getRole().name())
                .expiresIn(jwtService.getExpirationMs())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public ValidateTokenResponse validateToken(String token) {
        try {
            String username = jwtService.extractUsername(token);
            if (username != null && jwtService.isTokenValid(token, username)) {
                return ValidateTokenResponse.builder()
                        .valid(true)
                        .username(username)
                        .role(jwtService.extractRole(token))
                        .build();
            }
        } catch (Exception ex) {
            log.debug("Token validation failed: {}", ex.getMessage());
        }
        return ValidateTokenResponse.builder().valid(false).build();
    }

    @Override
    @Transactional(readOnly = true)
    public UserDto getCurrentUser(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
        return userMapper.toDto(user);
    }
}
