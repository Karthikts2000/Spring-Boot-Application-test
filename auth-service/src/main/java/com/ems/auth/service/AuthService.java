package com.ems.auth.service;

import com.ems.auth.dto.AuthResponse;
import com.ems.auth.dto.LoginRequest;
import com.ems.auth.dto.RegisterRequest;
import com.ems.auth.dto.UserDto;
import com.ems.auth.dto.ValidateTokenResponse;

/**
 * Authentication and user-account operations.
 */
public interface AuthService {

    /** Register a new user, hashing the password and enforcing uniqueness. */
    UserDto register(RegisterRequest request);

    /** Authenticate credentials and issue a JWT. */
    AuthResponse login(LoginRequest request);

    /** Validate a raw JWT string and return the extracted identity. */
    ValidateTokenResponse validateToken(String token);

    /** Load the profile for the given username. */
    UserDto getCurrentUser(String username);
}
