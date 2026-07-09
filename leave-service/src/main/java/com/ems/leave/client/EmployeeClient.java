package com.ems.leave.client;

import com.ems.leave.dto.ApiResponse;
import com.ems.leave.dto.EmployeeDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Declarative HTTP client for the employee-service. Resolved via Eureka by
 * service name; failures fall back to {@link EmployeeClientFallback}.
 */
@FeignClient(name = "employee-service", fallback = EmployeeClientFallback.class)
public interface EmployeeClient {

    /**
     * Fetch a single employee by id.
     *
     * @param id employee identifier
     * @return the employee, or a placeholder (id = null) if the service is unavailable
     */
    @GetMapping("/employees/{id}")
    ApiResponse<EmployeeDto> getEmployeeById(@PathVariable("id") Long id);
}
