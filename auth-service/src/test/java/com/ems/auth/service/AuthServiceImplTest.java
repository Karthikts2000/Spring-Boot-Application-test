package com.ems.auth.service;

import com.ems.auth.dto.AuthResponse;
import com.ems.auth.dto.LoginRequest;
import com.ems.auth.dto.RegisterRequest;
import com.ems.auth.dto.UserDto;
import com.ems.auth.entity.Role;
import com.ems.auth.entity.User;
import com.ems.auth.exception.BusinessException;
import com.ems.auth.mapper.UserMapper;
import com.ems.auth.repository.UserRepository;
import com.ems.auth.security.JwtService;
import com.ems.auth.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;
    @Mock
    private AuthenticationManager authenticationManager;

    // Use a real mapper (simple, no external deps).
    private final UserMapper userMapper = new UserMapper();

    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        authService = new AuthServiceImpl(userRepository, passwordEncoder, jwtService,
                authenticationManager, userMapper);
    }

    @Test
    void register_success_returnsUserDto() {
        RegisterRequest request = RegisterRequest.builder()
                .username("jdoe")
                .email("jdoe@ems.com")
                .password("Secret@123")
                .role(Role.EMPLOYEE)
                .build();

        when(userRepository.existsByUsername("jdoe")).thenReturn(false);
        when(userRepository.existsByEmail("jdoe@ems.com")).thenReturn(false);
        when(passwordEncoder.encode("Secret@123")).thenReturn("hashed");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User u = invocation.getArgument(0);
            u.setId(1L);
            return u;
        });

        UserDto result = authService.register(request);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getUsername()).isEqualTo("jdoe");
        assertThat(result.getRole()).isEqualTo(Role.EMPLOYEE);
        verify(passwordEncoder).encode("Secret@123");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void register_duplicateUsername_throwsBusinessException() {
        RegisterRequest request = RegisterRequest.builder()
                .username("admin")
                .email("new@ems.com")
                .password("Secret@123")
                .role(Role.ADMIN)
                .build();

        when(userRepository.existsByUsername("admin")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Username already exists");

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void register_duplicateEmail_throwsBusinessException() {
        RegisterRequest request = RegisterRequest.builder()
                .username("newuser")
                .email("admin@ems.com")
                .password("Secret@123")
                .role(Role.HR)
                .build();

        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("admin@ems.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Email already exists");

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void login_success_returnsAuthResponse() {
        LoginRequest request = new LoginRequest("admin", "Admin@123");
        User user = User.builder()
                .id(1L)
                .username("admin")
                .email("admin@ems.com")
                .password("hashed")
                .role(Role.ADMIN)
                .build();

        when(userRepository.findByUsernameOrEmail("admin", "admin")).thenReturn(Optional.of(user));
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(new UsernamePasswordAuthenticationToken("admin", "Admin@123"));
        when(jwtService.generateToken("admin", "ADMIN")).thenReturn("jwt-token");
        when(jwtService.getExpirationMs()).thenReturn(3600000L);

        AuthResponse response = authService.login(request);

        assertThat(response.getToken()).isEqualTo("jwt-token");
        assertThat(response.getTokenType()).isEqualTo("Bearer");
        assertThat(response.getUsername()).isEqualTo("admin");
        assertThat(response.getRole()).isEqualTo("ADMIN");
        assertThat(response.getExpiresIn()).isEqualTo(3600000L);
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
    }
}
