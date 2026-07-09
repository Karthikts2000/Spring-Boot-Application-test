package com.ems.employee.client;

import com.ems.employee.dto.ApiResponse;
import com.ems.employee.dto.DepartmentDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Declarative REST client for department-service, resolved through Eureka.
 *
 * <p>Wrapped by {@link DepartmentClientFallbackFactory} so that a department-service
 * outage degrades gracefully instead of failing employee lookups.
 */
@FeignClient(
        name = "department-service",
        fallbackFactory = DepartmentClientFallbackFactory.class
)
public interface DepartmentClient {

    /**
     * Fetch a department by id.
     *
     * @param id department identifier
     * @return the department details
     */
    @GetMapping("/departments/{id}")
    ApiResponse<DepartmentDto> getDepartmentById(@PathVariable("id") Long id);
}
