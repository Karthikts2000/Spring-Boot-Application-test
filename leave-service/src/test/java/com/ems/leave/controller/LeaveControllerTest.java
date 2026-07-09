package com.ems.leave.controller;

import com.ems.leave.dto.LeaveApplyRequest;
import com.ems.leave.dto.LeaveDecisionRequest;
import com.ems.leave.dto.LeaveResponse;
import com.ems.leave.entity.LeaveStatus;
import com.ems.leave.entity.LeaveType;
import com.ems.leave.service.LeaveService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Web-layer tests for {@link LeaveController} using MockMvc with a mocked service.
 */
@WebMvcTest(LeaveController.class)
class LeaveControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private LeaveService leaveService;

    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    @Test
    void applyLeave_returns201() throws Exception {
        LeaveApplyRequest request = LeaveApplyRequest.builder()
                .employeeId(1L)
                .leaveType(LeaveType.CASUAL)
                .startDate(LocalDate.now().plusDays(1))
                .endDate(LocalDate.now().plusDays(2))
                .reason("Personal")
                .build();

        LeaveResponse response = LeaveResponse.builder()
                .id(100L).employeeId(1L).leaveType(LeaveType.CASUAL)
                .status(LeaveStatus.PENDING).days(2)
                .appliedAt(LocalDateTime.now())
                .build();

        when(leaveService.applyLeave(any(LeaveApplyRequest.class))).thenReturn(response);

        mockMvc.perform(post("/leaves")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(100))
                .andExpect(jsonPath("$.data.status").value("PENDING"));
    }

    @Test
    void applyLeave_withInvalidBody_returns400() throws Exception {
        // Missing required fields (employeeId, leaveType, reason)
        LeaveApplyRequest request = LeaveApplyRequest.builder()
                .startDate(LocalDate.now().plusDays(1))
                .endDate(LocalDate.now().plusDays(2))
                .build();

        mockMvc.perform(post("/leaves")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void approveLeave_returns200() throws Exception {
        LeaveDecisionRequest decision = LeaveDecisionRequest.builder()
                .decidedBy("manager1").comment("Approved").build();

        LeaveResponse response = LeaveResponse.builder()
                .id(5L).employeeId(1L).leaveType(LeaveType.EARNED)
                .status(LeaveStatus.APPROVED).decidedBy("manager1")
                .decidedAt(LocalDateTime.now())
                .build();

        when(leaveService.approveLeave(eq(5L), any(LeaveDecisionRequest.class))).thenReturn(response);

        mockMvc.perform(put("/leaves/5/approve")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(decision)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("APPROVED"))
                .andExpect(jsonPath("$.data.decidedBy").value("manager1"));
    }
}
