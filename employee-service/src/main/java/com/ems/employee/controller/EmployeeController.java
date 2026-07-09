package com.ems.employee.controller;

import com.ems.employee.dto.ApiResponse;
import com.ems.employee.dto.EmployeeRequest;
import com.ems.employee.dto.EmployeeResponse;
import com.ems.employee.dto.PagedResponse;
import com.ems.employee.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoints for employee management, rooted at {@code /employees}.
 */
@Slf4j
@RestController
@RequestMapping("/employees")
@RequiredArgsConstructor
@Tag(name = "Employees", description = "Employee management operations")
public class EmployeeController {

    private final EmployeeService employeeService;

    @Operation(summary = "Create an employee",
            description = "Creates a new employee and auto-generates a unique employee code.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Employee created",
                    content = @Content(schema = @Schema(implementation = EmployeeResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation error", content = @Content),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Email already exists", content = @Content)
    })
    @PostMapping
    public ResponseEntity<ApiResponse<EmployeeResponse>> create(
            @Valid @RequestBody
            @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(examples = @ExampleObject(
                    value = "{\"firstName\":\"Ada\",\"lastName\":\"Lovelace\",\"email\":\"ada.lovelace@ems.com\","
                            + "\"phone\":\"+1-202-555-0143\",\"designation\":\"Senior Software Engineer\",\"departmentId\":1}")))
            EmployeeRequest request) {
        EmployeeResponse created = employeeService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Employee created successfully", created));
    }

    @Operation(summary = "Get an employee by id",
            description = "Returns a single employee enriched with department details from department-service.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Employee found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Employee not found", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<EmployeeResponse>> getById(
            @Parameter(description = "Employee id", example = "1") @PathVariable Long id) {
        EmployeeResponse employee = employeeService.getById(id);
        return ResponseEntity.ok(ApiResponse.success("Employee retrieved successfully", employee));
    }

    @Operation(summary = "List employees",
            description = "Returns a paginated, sortable list of employees. Use page, size and sort query params.")
    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<EmployeeResponse>>> getAll(
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        Page<EmployeeResponse> page = employeeService.getAll(pageable);
        return ResponseEntity.ok(ApiResponse.success("Employees retrieved successfully", PagedResponse.from(page)));
    }

    @Operation(summary = "Update an employee")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Employee updated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Employee not found", content = @Content),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Email already exists", content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<EmployeeResponse>> update(
            @Parameter(description = "Employee id", example = "1") @PathVariable Long id,
            @Valid @RequestBody EmployeeRequest request) {
        EmployeeResponse updated = employeeService.update(id, request);
        return ResponseEntity.ok(ApiResponse.success("Employee updated successfully", updated));
    }

//     @Operation(summary = "Delete an employee")
//     @ApiResponses({
//             @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Employee deleted"),
//             @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Employee not found", content = @Content)
//     })
//     @DeleteMapping("/{id}")
//     public ResponseEntity<ApiResponse<Void>> delete(
//             @Parameter(description = "Employee id", example = "1") @PathVariable Long id) {
//         employeeService.delete(id);
//         return ResponseEntity.ok(ApiResponse.success("Employee deleted successfully", null));
//     }

    @Operation(summary = "Search employees",
            description = "Case-insensitive search across first/last name, email, employee code and designation.")
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PagedResponse<EmployeeResponse>>> search(
            @Parameter(description = "Search keyword", example = "lovelace") @RequestParam String keyword,
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        Page<EmployeeResponse> page = employeeService.search(keyword, pageable);
        return ResponseEntity.ok(ApiResponse.success("Search completed successfully", PagedResponse.from(page)));
    }

    @Operation(summary = "List employees by department",
            description = "Returns employees belonging to the given department (used by payroll/leave services).")
    @GetMapping("/department/{departmentId}")
    public ResponseEntity<ApiResponse<PagedResponse<EmployeeResponse>>> getByDepartment(
            @Parameter(description = "Department id", example = "1") @PathVariable Long departmentId,
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        Page<EmployeeResponse> page = employeeService.getByDepartment(departmentId, pageable);
        return ResponseEntity.ok(ApiResponse.success("Employees retrieved successfully", PagedResponse.from(page)));
    }
}
