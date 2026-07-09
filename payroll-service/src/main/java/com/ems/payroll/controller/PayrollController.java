package com.ems.payroll.controller;

import com.ems.payroll.dto.ApiResponse;
import com.ems.payroll.dto.PayrollRequest;
import com.ems.payroll.dto.PayrollResponse;
import com.ems.payroll.dto.PayrollSummaryResponse;
import com.ems.payroll.service.PayrollService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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

import java.util.List;

/**
 * REST endpoints for payroll generation and management under {@code /payroll}.
 */
@Slf4j
@RestController
@RequestMapping("/payroll")
@RequiredArgsConstructor
@Tag(name = "Payroll", description = "Payroll generation and management operations")
public class PayrollController {

    private final PayrollService payrollService;

    @Operation(summary = "Generate payroll",
            description = "Validates the employee, rejects duplicates, computes salary and persists a payroll record.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201",
                    description = "Payroll generated",
                    content = @Content(schema = @Schema(implementation = PayrollSummaryResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request", content = @Content),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Employee not found", content = @Content),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Duplicate payroll", content = @Content)
    })
    @PostMapping
    public ResponseEntity<ApiResponse<PayrollSummaryResponse>> generatePayroll(
            @Valid @RequestBody PayrollRequest request) {
        PayrollSummaryResponse summary = payrollService.generatePayroll(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Payroll generated successfully", summary));
    }

    @Operation(summary = "Get payroll history for an employee",
            description = "Returns payroll history; paginated when page/size params are supplied.")
    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<ApiResponse<?>> getPayrollHistory(
            @PathVariable Long employeeId,
            @RequestParam(name = "paginated", defaultValue = "false") boolean paginated,
            Pageable pageable) {
        if (paginated) {
            Page<PayrollResponse> page = payrollService.getPayrollHistory(employeeId, pageable);
            return ResponseEntity.ok(ApiResponse.success("Payroll history retrieved", page));
        }
        List<PayrollResponse> history = payrollService.getPayrollHistory(employeeId);
        return ResponseEntity.ok(ApiResponse.success("Payroll history retrieved", history));
    }

    @Operation(summary = "Get a payroll by id")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PayrollResponse>> getPayrollById(@PathVariable Long id) {
        PayrollResponse response = payrollService.getPayrollById(id);
        return ResponseEntity.ok(ApiResponse.success("Payroll retrieved", response));
    }

    @Operation(summary = "Update a payroll", description = "Recomputes salary from the supplied values.")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<PayrollResponse>> updatePayroll(
            @PathVariable Long id,
            @Valid @RequestBody PayrollRequest request) {
        PayrollResponse response = payrollService.updatePayroll(id, request);
        return ResponseEntity.ok(ApiResponse.success("Payroll updated successfully", response));
    }

    @Operation(summary = "Delete a payroll by id")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deletePayroll(@PathVariable Long id) {
        payrollService.deletePayroll(id);
        return ResponseEntity.ok(ApiResponse.success("Payroll deleted successfully", null));
    }
}
