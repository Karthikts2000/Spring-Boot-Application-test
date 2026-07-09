package com.ems.auth.controller;

import com.ems.auth.dto.AuthResponse;
import com.ems.auth.dto.LoginRequest;
import com.ems.auth.dto.RegisterRequest;
import com.ems.auth.dto.UserDto;
import com.ems.auth.dto.ValidateTokenResponse;
import com.ems.auth.exception.AuthenticationException;
import com.ems.auth.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoints for authentication and token validation.
 */
@Slf4j
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Registration, login and JWT validation")
public class AuthController {

    private static final String BEARER_PREFIX = "Bearer ";

    private final AuthService authService;

    @Operation(summary = "Register a new user",
            description = "Creates a user account with a BCrypt-hashed password.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "User created",
                    content = @Content(schema = @Schema(implementation = UserDto.class))),
            @ApiResponse(responseCode = "400", description = "Validation error", content = @Content),
            @ApiResponse(responseCode = "409", description = "Username or email already exists", content = @Content)
    })
    @PostMapping("/register")
    public ResponseEntity<UserDto> register(@Valid @RequestBody RegisterRequest request) {
        UserDto created = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Operation(summary = "Authenticate and obtain a JWT",
            description = "Validates credentials and returns a signed JWT.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Authenticated",
                    content = @Content(schema = @Schema(implementation = AuthResponse.class))),
            @ApiResponse(responseCode = "401", description = "Bad credentials", content = @Content)
    })
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @Operation(summary = "Validate a JWT (query parameter)",
            description = "Used by the API Gateway to authorize downstream requests.")
    @ApiResponse(responseCode = "200", description = "Validation result",
            content = @Content(schema = @Schema(implementation = ValidateTokenResponse.class)))
    @GetMapping("/validate")
    public ResponseEntity<ValidateTokenResponse> validateByQuery(@RequestParam("token") String token) {
        return ResponseEntity.ok(authService.validateToken(token));
    }

    @Operation(summary = "Validate a JWT (Authorization header)",
            description = "Alternative validation endpoint reading the Bearer token from the header.")
    @ApiResponse(responseCode = "200", description = "Validation result",
            content = @Content(schema = @Schema(implementation = ValidateTokenResponse.class)))
    @PostMapping("/validate")
    public ResponseEntity<ValidateTokenResponse> validateByHeader(
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        String token = extractBearer(authorization);
        return ResponseEntity.ok(authService.validateToken(token));
    }

    @Operation(summary = "Current user profile", security = @SecurityRequirement(name = "bearerAuth"),
            description = "Returns the profile of the authenticated user derived from the JWT.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Profile",
                    content = @Content(schema = @Schema(implementation = UserDto.class))),
            @ApiResponse(responseCode = "401", description = "Unauthenticated", content = @Content)
    })
    @GetMapping("/me")
    public ResponseEntity<UserDto> me(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AuthenticationException("No authenticated user in context");
        }
        return ResponseEntity.ok(authService.getCurrentUser(authentication.getName()));
    }

    private String extractBearer(String authorization) {
        if (StringUtils.hasText(authorization) && authorization.startsWith(BEARER_PREFIX)) {
            return authorization.substring(BEARER_PREFIX.length());
        }
        throw new AuthenticationException("Missing or malformed Authorization header");
    }
}
