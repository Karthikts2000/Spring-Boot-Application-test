package com.ems.employee.client;

import com.ems.employee.dto.ApiResponse;
import com.ems.employee.dto.DepartmentDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * Fallback for {@link DepartmentClient}. When department-service is unreachable
 * (circuit open, timeout, connection refused, etc.) a placeholder department is
 * returned so employee reads still succeed.
 */
@Slf4j
@Component
public class DepartmentClientFallbackFactory implements FallbackFactory<DepartmentClient> {

    @Override
    public DepartmentClient create(Throwable cause) {
        log.warn("department-service unavailable, serving fallback department. Reason: {}", cause.getMessage());
        return id -> ApiResponse.success("fallback", DepartmentDto.builder()
                .id(id)
                .departmentName("Unknown/Unavailable")
                .managerName("N/A")
                .location("N/A")
                .build());
    }
}
