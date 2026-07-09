package com.ems.auth.controller;

import com.ems.auth.dto.AuthResponse;
import com.ems.auth.dto.RegisterRequest;
import com.ems.auth.dto.UserDto;
import com.ems.auth.entity.Role;
import com.ems.auth.security.CustomUserDetailsService;
import com.ems.auth.security.JwtAuthenticationFilter;
import com.ems.auth.security.JwtService;
import com.ems.auth.service.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Web-layer slice test for {@link AuthController}. Security filters are disabled
 * so the controller mapping and (de)serialization can be tested in isolation.
 */
@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthService authService;

    // Mocked so any imported security configuration can be satisfied.
    @MockBean
    private JwtService jwtService;
    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;
    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void register_happyPath_returns201() throws Exception {
        RegisterRequest request = RegisterRequest.builder()
                .username("jdoe")
                .email("jdoe@ems.com")
                .password("Secret@123")
                .role(Role.EMPLOYEE)
                .build();

        UserDto response = UserDto.builder()
                .id(1L)
                .username("jdoe")
                .email("jdoe@ems.com")
                .role(Role.EMPLOYEE)
                .build();

        when(authService.register(any(RegisterRequest.class))).thenReturn(response);

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.username").value("jdoe"))
                .andExpect(jsonPath("$.role").value("EMPLOYEE"));
    }

    @Test
    void register_invalidPayload_returns400() throws Exception {
        // Missing username/password -> validation failure.
        RegisterRequest request = RegisterRequest.builder()
                .email("not-an-email")
                .build();

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void login_happyPath_returnsToken() throws Exception {
        AuthResponse response = AuthResponse.builder()
                .token("jwt-token")
                .tokenType("Bearer")
                .username("admin")
                .role("ADMIN")
                .expiresIn(3600000L)
                .build();

        when(authService.login(any())).thenReturn(response);

        String body = "{\"usernameOrEmail\":\"admin\",\"password\":\"Admin@123\"}";

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt-token"))
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.username").value("admin"))
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }
}
