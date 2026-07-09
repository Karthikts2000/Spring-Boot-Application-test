package com.ems.payroll.client;

import com.ems.payroll.dto.ApiResponse;
import com.ems.payroll.dto.EmployeeDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Fallback for {@link EmployeeClient} triggered when employee-service is
 * unreachable or the circuit breaker is open. Returns a placeholder so payroll
 * reads can still degrade gracefully; a {@code null} id signals "unresolved".
 */
@Slf4j
@Component
public class EmployeeClientFallback implements EmployeeClient {

    @Override
    public ApiResponse<EmployeeDto> getEmployeeById(Long id) {
        log.warn("Falling back for employee-service getEmployeeById({}) - service unavailable", id);
        // id=null signals "unresolved" to the service layer.
        return ApiResponse.success("fallback", EmployeeDto.builder()
                .id(null)
                .employeeCode("UNKNOWN")
                .firstName("Unknown")
                .lastName("Employee")
                .email("unknown@ems.com")
                .designation("N/A")
                .build());
    }
}
