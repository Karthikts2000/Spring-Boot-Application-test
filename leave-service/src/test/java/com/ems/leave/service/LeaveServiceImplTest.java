package com.ems.leave.service;

import com.ems.leave.client.EmployeeClient;
import com.ems.leave.config.LeaveProperties;
import com.ems.leave.dto.ApiResponse;
import com.ems.leave.dto.EmployeeDto;
import com.ems.leave.dto.LeaveApplyRequest;
import com.ems.leave.dto.LeaveBalanceResponse;
import com.ems.leave.dto.LeaveDecisionRequest;
import com.ems.leave.dto.LeaveResponse;
import com.ems.leave.entity.LeaveRequest;
import com.ems.leave.entity.LeaveStatus;
import com.ems.leave.entity.LeaveType;
import com.ems.leave.exception.BusinessException;
import com.ems.leave.exception.ResourceNotFoundException;
import com.ems.leave.exception.ValidationException;
import com.ems.leave.mapper.LeaveMapper;
import com.ems.leave.repository.LeaveRequestRepository;
import com.ems.leave.service.impl.LeaveServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for the leave workflow business logic.
 */
@ExtendWith(MockitoExtension.class)
class LeaveServiceImplTest {

    @Mock
    private LeaveRequestRepository repository;
    @Mock
    private EmployeeClient employeeClient;
    @Mock
    private LeaveProperties leaveProperties;

    // Use the real mapper — it contains meaningful mapping/day-count logic.
    private final LeaveMapper mapper = new LeaveMapper();

    private LeaveServiceImpl service;

    private EmployeeDto employee;

    @BeforeEach
    void setUp() {
        service = new LeaveServiceImpl(repository, employeeClient, mapper, leaveProperties);
        employee = EmployeeDto.builder()
                .id(1L).employeeCode("EMP001")
                .firstName("Ada").lastName("Lovelace").email("ada@ems.local")
                .build();
    }

    @Test
    void applyLeave_validatesEmployeeAndPersistsPending() {
        LeaveApplyRequest request = LeaveApplyRequest.builder()
                .employeeId(1L)
                .leaveType(LeaveType.CASUAL)
                .startDate(LocalDate.now().plusDays(1))
                .endDate(LocalDate.now().plusDays(3))
                .reason("Family event")
                .build();

        when(employeeClient.getEmployeeById(1L)).thenReturn(ApiResponse.success("ok", employee));
        when(repository.save(any(LeaveRequest.class)))
                .thenAnswer(inv -> {
                    LeaveRequest r = inv.getArgument(0);
                    r.setId(100L);
                    return r;
                });

        LeaveResponse response = service.applyLeave(request);

        ArgumentCaptor<LeaveRequest> captor = ArgumentCaptor.forClass(LeaveRequest.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getStatus()).isEqualTo(LeaveStatus.PENDING);

        assertThat(response.getId()).isEqualTo(100L);
        assertThat(response.getStatus()).isEqualTo(LeaveStatus.PENDING);
        assertThat(response.getDays()).isEqualTo(3); // inclusive
        assertThat(response.getEmployeeCode()).isEqualTo("EMP001");
        assertThat(response.getEmployeeName()).isEqualTo("Ada Lovelace");
    }

    @Test
    void applyLeave_whenEmployeeMissing_throwsNotFound() {
        LeaveApplyRequest request = LeaveApplyRequest.builder()
                .employeeId(99L)
                .leaveType(LeaveType.SICK)
                .startDate(LocalDate.now())
                .endDate(LocalDate.now())
                .reason("Flu")
                .build();

        // Simulate fallback placeholder (null id)
        when(employeeClient.getEmployeeById(99L))
                .thenReturn(ApiResponse.success("fallback", EmployeeDto.builder().id(null).build()));

        assertThatThrownBy(() -> service.applyLeave(request))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void applyLeave_whenEndBeforeStart_throwsValidation() {
        LeaveApplyRequest request = LeaveApplyRequest.builder()
                .employeeId(1L)
                .leaveType(LeaveType.CASUAL)
                .startDate(LocalDate.now().plusDays(5))
                .endDate(LocalDate.now().plusDays(2))
                .reason("Trip")
                .build();

        assertThatThrownBy(() -> service.applyLeave(request))
                .isInstanceOf(ValidationException.class);
        verify(employeeClient, never()).getEmployeeById(anyLong());
        verify(repository, never()).save(any());
    }

    @Test
    void approveLeave_transitionsPendingToApproved() {
        LeaveRequest pending = LeaveRequest.builder()
                .id(5L).employeeId(1L).leaveType(LeaveType.EARNED)
                .startDate(LocalDate.now()).endDate(LocalDate.now())
                .status(LeaveStatus.PENDING)
                .build();

        when(repository.findById(5L)).thenReturn(java.util.Optional.of(pending));
        when(repository.save(any(LeaveRequest.class))).thenAnswer(inv -> inv.getArgument(0));
        when(employeeClient.getEmployeeById(1L)).thenReturn(ApiResponse.success("ok", employee));

        LeaveResponse response = service.approveLeave(5L,
                LeaveDecisionRequest.builder().decidedBy("manager1").build());

        assertThat(response.getStatus()).isEqualTo(LeaveStatus.APPROVED);
        assertThat(response.getDecidedBy()).isEqualTo("manager1");
        assertThat(response.getDecidedAt()).isNotNull();
    }

    @Test
    void approveLeave_whenAlreadyApproved_throwsBusiness() {
        LeaveRequest approved = LeaveRequest.builder()
                .id(6L).employeeId(1L).leaveType(LeaveType.EARNED)
                .startDate(LocalDate.now()).endDate(LocalDate.now())
                .status(LeaveStatus.APPROVED)
                .build();

        when(repository.findById(6L)).thenReturn(java.util.Optional.of(approved));

        assertThatThrownBy(() -> service.approveLeave(6L,
                LeaveDecisionRequest.builder().decidedBy("manager1").build()))
                .isInstanceOf(BusinessException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void rejectLeave_transitionsPendingToRejected() {
        LeaveRequest pending = LeaveRequest.builder()
                .id(7L).employeeId(1L).leaveType(LeaveType.SICK)
                .startDate(LocalDate.now()).endDate(LocalDate.now())
                .status(LeaveStatus.PENDING)
                .build();

        when(repository.findById(7L)).thenReturn(java.util.Optional.of(pending));
        when(repository.save(any(LeaveRequest.class))).thenAnswer(inv -> inv.getArgument(0));
        when(employeeClient.getEmployeeById(1L)).thenReturn(ApiResponse.success("ok", employee));

        LeaveResponse response = service.rejectLeave(7L,
                LeaveDecisionRequest.builder().decidedBy("hr1").comment("Insufficient balance").build());

        assertThat(response.getStatus()).isEqualTo(LeaveStatus.REJECTED);
        assertThat(response.getDecidedBy()).isEqualTo("hr1");
    }

    @Test
    void getBalances_computesUsedAndRemaining() {
        // Two approved CASUAL requests: 3 days + 2 days = 5 used, entitlement 12 -> 7 remaining.
        LeaveRequest c1 = LeaveRequest.builder()
                .leaveType(LeaveType.CASUAL)
                .startDate(LocalDate.of(2026, 2, 1)).endDate(LocalDate.of(2026, 2, 3))
                .status(LeaveStatus.APPROVED).build();
        LeaveRequest c2 = LeaveRequest.builder()
                .leaveType(LeaveType.CASUAL)
                .startDate(LocalDate.of(2026, 3, 10)).endDate(LocalDate.of(2026, 3, 11))
                .status(LeaveStatus.APPROVED).build();

        when(repository.findByEmployeeIdAndStatusAndStartDateBetween(
                anyLong(), any(), any(), any())).thenReturn(List.of(c1, c2));
        when(leaveProperties.entitlementFor(LeaveType.CASUAL)).thenReturn(12);
        when(leaveProperties.entitlementFor(LeaveType.SICK)).thenReturn(10);
        when(leaveProperties.entitlementFor(LeaveType.EARNED)).thenReturn(15);
        when(leaveProperties.entitlementFor(LeaveType.MATERNITY)).thenReturn(182);
        when(leaveProperties.entitlementFor(LeaveType.UNPAID)).thenReturn(0);

        LeaveBalanceResponse balance = service.getBalances(1L);

        LeaveBalanceResponse.Balance casual = balance.getBalances().stream()
                .filter(b -> b.getLeaveType() == LeaveType.CASUAL)
                .findFirst().orElseThrow();

        assertThat(casual.getUsed()).isEqualTo(5);
        assertThat(casual.getEntitlement()).isEqualTo(12);
        assertThat(casual.getRemaining()).isEqualTo(7);
        assertThat(balance.getBalances()).hasSize(LeaveType.values().length);
    }
}
