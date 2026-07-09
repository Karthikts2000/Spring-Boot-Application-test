package com.ems.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Result of a token validation request. Consumed by the API Gateway to
 * authorize downstream calls.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Token validation result")
public class ValidateTokenResponse {

    @Schema(example = "true", description = "Whether the token is valid and unexpired")
    private boolean valid;

    @Schema(example = "admin", description = "Username extracted from the token (null if invalid)")
    private String username;

    @Schema(example = "ADMIN", description = "Role extracted from the token (null if invalid)")
    private String role;
}
