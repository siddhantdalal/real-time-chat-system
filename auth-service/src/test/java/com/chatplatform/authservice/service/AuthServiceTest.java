package com.chatplatform.authservice.service;

import com.chatplatform.authservice.dto.AuthResponse;
import com.chatplatform.authservice.dto.LoginRequest;
import com.chatplatform.authservice.dto.RegisterRequest;
import com.chatplatform.authservice.entity.User;
import com.chatplatform.authservice.repository.UserRepository;
import com.chatplatform.common.exception.BadRequestException;
import com.chatplatform.common.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthService authService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(UUID.randomUUID())
                .email("test@chat.com")
                .password("encoded_password")
                .firstName("Test")
                .lastName("User")
                .build();
    }

    @Test
    void register_Success() {
        RegisterRequest request = new RegisterRequest("test@chat.com", "password123", "Test", "User");

        when(userRepository.existsByEmail("test@chat.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encoded_password");
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(jwtUtil.generateToken(any(UUID.class), anyString())).thenReturn("jwt-token");

        AuthResponse response = authService.register(request);

        assertNotNull(response);
        assertEquals("jwt-token", response.getToken());
        assertEquals("test@chat.com", response.getUser().getEmail());
    }

    @Test
    void register_DuplicateEmail_ThrowsException() {
        RegisterRequest request = new RegisterRequest("test@chat.com", "password123", "Test", "User");
        when(userRepository.existsByEmail("test@chat.com")).thenReturn(true);

        assertThrows(BadRequestException.class, () -> authService.register(request));
    }

    @Test
    void login_Success() {
        LoginRequest request = new LoginRequest("test@chat.com", "password123");

        when(userRepository.findByEmail("test@chat.com")).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("password123", "encoded_password")).thenReturn(true);
        when(jwtUtil.generateToken(any(UUID.class), anyString())).thenReturn("jwt-token");

        AuthResponse response = authService.login(request);

        assertNotNull(response);
        assertEquals("jwt-token", response.getToken());
    }

    @Test
    void login_InvalidEmail_ThrowsException() {
        LoginRequest request = new LoginRequest("wrong@chat.com", "password123");
        when(userRepository.findByEmail("wrong@chat.com")).thenReturn(Optional.empty());

        assertThrows(BadRequestException.class, () -> authService.login(request));
    }

    @Test
    void login_InvalidPassword_ThrowsException() {
        LoginRequest request = new LoginRequest("test@chat.com", "wrongpassword");

        when(userRepository.findByEmail("test@chat.com")).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("wrongpassword", "encoded_password")).thenReturn(false);

        assertThrows(BadRequestException.class, () -> authService.login(request));
    }
}
