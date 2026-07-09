package com.ems.department.repository;

import com.ems.department.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for {@link Department} entities.
 */
@Repository
public interface DepartmentRepository extends JpaRepository<Department, Long> {

    /**
     * @param departmentName the name to check
     * @return {@code true} if a department with the given name already exists
     */
    boolean existsByDepartmentName(String departmentName);
}
