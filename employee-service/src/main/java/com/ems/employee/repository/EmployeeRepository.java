package com.ems.employee.repository;

import com.ems.employee.entity.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Data-access layer for {@link Employee}.
 */
@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Long id);

    Optional<Employee> findByEmployeeCode(String employeeCode);

    Page<Employee> findByDepartmentId(Long departmentId, Pageable pageable);

    /**
     * Free-text search across the most commonly queried textual fields.
     *
     * @param keyword  case-insensitive substring to match
     * @param pageable paging / sorting parameters
     */
    @Query("""
            SELECT e FROM Employee e
            WHERE LOWER(e.firstName)    LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(e.lastName)     LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(e.email)        LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(e.employeeCode) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(e.designation)  LIKE LOWER(CONCAT('%', :keyword, '%'))
            """)
    Page<Employee> search(@Param("keyword") String keyword, Pageable pageable);
}
