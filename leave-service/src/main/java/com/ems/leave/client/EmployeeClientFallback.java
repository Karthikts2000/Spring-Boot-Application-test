package com.ems.leave.client;

import com.ems.leave.dto.ApiResponse;
import com.ems.leave.dto.EmployeeDto;
import org.springframework.stereotype.Component;

/**
 * Circuit-breaker fallback for {@link EmployeeClient}. Returns a placeholder
 * employee (with a null id) so callers can detect that the employee-service
 * was unreachable and react accordingly.
 */
@Component
public class EmployeeClientFallback implements EmployeeClient {

    @Override
    public ApiResponse<EmployeeDto> getEmployeeById(Long id) {
        return ApiResponse.success("fallback", EmployeeDto.builder()
                .id(null)                 // null id signals "could not resolve"
                .employeeCode("UNKNOWN")
                .firstName("Unknown")
                .lastName("Employee")
                .email("unknown@ems.local")
                .build());
    }
}
