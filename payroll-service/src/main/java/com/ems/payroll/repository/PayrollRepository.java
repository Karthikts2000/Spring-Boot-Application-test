package com.ems.payroll.repository;

import com.ems.payroll.entity.Payroll;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA repository for {@link Payroll} entities.
 */
@Repository
public interface PayrollRepository extends JpaRepository<Payroll, Long> {

    /** Guards against duplicate payroll for the same employee/month. */
    boolean existsByEmployeeIdAndSalaryMonth(Long employeeId, String salaryMonth);

    /** Full payroll history for an employee (unpaged). */
    List<Payroll> findByEmployeeIdOrderBySalaryMonthDesc(Long employeeId);

    /** Paginated payroll history for an employee. */
    Page<Payroll> findByEmployeeId(Long employeeId, Pageable pageable);
}
