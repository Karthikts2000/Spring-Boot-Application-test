package com.ems.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Payload for authentication. {@code usernameOrEmail} accepts either the
 * username or the email of the account.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Login request payload")
public class LoginRequest {

    @NotBlank(message = "Username or email is required")
    @Schema(example = "admin", description = "Username or email")
    private String usernameOrEmail;

    @NotBlank(message = "Password is required")
    @Schema(example = "Admin@123", description = "Raw password")
    private String password;
}
