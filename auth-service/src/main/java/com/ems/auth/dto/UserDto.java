package com.ems.auth.dto;

import com.ems.auth.entity.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Public representation of a {@link com.ems.auth.entity.User}. Never exposes
 * the password hash.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "User profile")
public class UserDto {

    @Schema(example = "1")
    private Long id;

    @Schema(example = "jdoe")
    private String username;

    @Schema(example = "jdoe@ems.com")
    private String email;

    @Schema(example = "EMPLOYEE")
    private Role role;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
