package com.ems.notification.controller;

import com.ems.notification.dto.NotificationResponse;
import com.ems.notification.entity.NotificationChannel;
import com.ems.notification.entity.NotificationStatus;
import com.ems.notification.entity.NotificationType;
import com.ems.notification.service.NotificationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Web-layer test for {@link NotificationController} covering the employee-created events endpoint.
 */
@WebMvcTest(NotificationController.class)
class NotificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private NotificationService notificationService;

    @Test
    void employeeCreated_returns201AndProcessedNotification() throws Exception {
        // given
        NotificationResponse response = new NotificationResponse(
                1L, "jane.doe@ems.com", NotificationType.EMPLOYEE_CREATED, NotificationChannel.EMAIL,
                "Welcome to EMS, Jane Doe!", "Hello Jane Doe...", NotificationStatus.SENT,
                LocalDateTime.now(), LocalDateTime.now());
        when(notificationService.notifyEmployeeCreated(any())).thenReturn(response);

        Map<String, Object> body = Map.of(
                "employeeId", 101,
                "employeeCode", "EMP-101",
                "name", "Jane Doe",
                "email", "jane.doe@ems.com");

        // when / then
        mockMvc.perform(post("/notifications/events/employee-created")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.type").value("EMPLOYEE_CREATED"))
                .andExpect(jsonPath("$.data.channel").value("EMAIL"))
                .andExpect(jsonPath("$.data.status").value("SENT"));
    }

    @Test
    void employeeCreated_withInvalidEmail_returns400() throws Exception {
        Map<String, Object> body = Map.of(
                "employeeId", 101,
                "employeeCode", "EMP-101",
                "name", "Jane Doe",
                "email", "not-an-email");

        mockMvc.perform(post("/notifications/events/employee-created")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}
