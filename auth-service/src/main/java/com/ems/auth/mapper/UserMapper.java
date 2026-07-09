package com.ems.auth.mapper;

import com.ems.auth.dto.UserDto;
import com.ems.auth.entity.User;
import org.springframework.stereotype.Component;

/**
 * Plain (non-MapStruct) mapper between {@link User} and {@link UserDto}.
 */
@Component
public class UserMapper {

    /** Convert an entity to its public DTO. Returns {@code null} for null input. */
    public UserDto toDto(User user) {
        if (user == null) {
            return null;
        }
        return UserDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }

    /**
     * Convert a DTO to an entity. The password is intentionally not mapped and
     * must be set (hashed) by the caller.
     */
    public User toEntity(UserDto dto) {
        if (dto == null) {
            return null;
        }
        return User.builder()
                .id(dto.getId())
                .username(dto.getUsername())
                .email(dto.getEmail())
                .role(dto.getRole())
                .build();
    }
}
