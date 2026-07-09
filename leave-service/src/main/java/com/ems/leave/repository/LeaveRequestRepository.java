package com.ems.leave.repository;

import com.ems.leave.entity.LeaveRequest;
import com.ems.leave.entity.LeaveStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Data access for {@link LeaveRequest} entities.
 */
@Repository
public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {

    /** Paginated leave history for a single employee. */
    Page<LeaveRequest> findByEmployeeId(Long employeeId, Pageable pageable);

    /** Paginated list filtered by status (used by HR views). */
    Page<LeaveRequest> findByStatus(LeaveStatus status, Pageable pageable);

    /**
     * All approved requests for an employee overlapping the given year window.
     * Used to compute consumed leave for the balance calculation.
     */
    List<LeaveRequest> findByEmployeeIdAndStatusAndStartDateBetween(
            Long employeeId, LeaveStatus status, LocalDate from, LocalDate to);
}
