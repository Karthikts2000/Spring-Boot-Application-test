package com.ems.department.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Standard envelope for successful API responses across all EMS services.
 *
 * @param <T> the type of the payload carried by {@link #data}
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Standard wrapper for successful API responses")
public class ApiResponse<T> {

    @Schema(description = "Indicates whether the operation succeeded", example = "true")
    private boolean success;

    @Schema(description = "Human-readable message", example = "Department created successfully")
    private String message;

    @Schema(description = "Response payload")
    private T data;

    @Schema(description = "Response timestamp")
    private LocalDateTime timestamp;

    /**
     * Convenience factory for a successful response.
     *
     * @param message descriptive message
     * @param data    payload
     * @param <T>     payload type
     * @return a populated {@link ApiResponse}
     */
    public static <T> ApiResponse<T> success(String message, T data) {
        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .timestamp(LocalDateTime.now())
                .build();
    }
}
