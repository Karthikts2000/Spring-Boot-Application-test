package com.ems.payroll.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Persistent payroll record for a single employee for a single salary month.
 *
 * <p>A unique constraint on {@code (employee_id, salary_month)} prevents generating
 * duplicate payroll entries for the same employee in the same month.</p>
 */
@Entity
@Table(
        name = "payrolls",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_payroll_employee_month",
                columnNames = {"employee_id", "salary_month"}
        )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payroll {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "employee_id", nullable = false)
    private Long employeeId;

    /** Base salary supplied at generation time. */
    @Column(name = "basic_salary", nullable = false, precision = 15, scale = 2)
    private BigDecimal basicSalary;

    /** Total allowances (HRA + other), computed from basic salary. */
    @Column(name = "allowances", nullable = false, precision = 15, scale = 2)
    private BigDecimal allowances;

    /** Bonus amount (supplied or defaulted). */
    @Column(name = "bonus", nullable = false, precision = 15, scale = 2)
    private BigDecimal bonus;

    /** Tax deducted, computed on gross earnings. */
    @Column(name = "tax", nullable = false, precision = 15, scale = 2)
    private BigDecimal tax;

    /** Net take-home = basic + allowances + bonus - tax. */
    @Column(name = "net_salary", nullable = false, precision = 15, scale = 2)
    private BigDecimal netSalary;

    /** Salary month in {@code yyyy-MM} format, e.g. "2026-07". */
    @Column(name = "salary_month", nullable = false, length = 7)
    private String salaryMonth;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
