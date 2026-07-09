package com.ems.payroll.client;

import com.ems.payroll.dto.ApiResponse;
import com.ems.payroll.dto.EmployeeDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Feign client for the employee-service. Used to validate the employee exists and
 * enrich payroll summaries with employee name/code.
 *
 * <p>A circuit-breaker backed {@link EmployeeClientFallback} provides a placeholder
 * response when employee-service is unavailable.</p>
 */
@FeignClient(name = "employee-service", fallback = EmployeeClientFallback.class)
public interface EmployeeClient {

    /**
     * Fetches an employee by id from employee-service.
     *
     * @param id employee identifier
     * @return the employee details
     */
    @GetMapping("/employees/{id}")
    ApiResponse<EmployeeDto> getEmployeeById(@PathVariable("id") Long id);
}
