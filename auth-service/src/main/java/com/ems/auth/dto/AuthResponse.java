package com.ems.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response returned after a successful login, carrying the issued JWT.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Authentication response containing the JWT")
public class AuthResponse {

    @Schema(description = "Signed JWT access token")
    private String token;

    @Builder.Default
    @Schema(example = "Bearer", description = "Token type")
    private String tokenType = "Bearer";

    @Schema(example = "admin", description = "Authenticated username")
    private String username;

    @Schema(example = "ADMIN", description = "User role")
    private String role;

    @Schema(example = "3600000", description = "Token time-to-live in milliseconds")
    private Long expiresIn;
}
