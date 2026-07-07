package com.example.logindemo.service;

import com.example.logindemo.dto.LoginRequest;
import com.example.logindemo.dto.LoginResponse;
import com.example.logindemo.entity.User;
import com.example.logindemo.repository.UserRepository;
import com.example.logindemo.util.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private BCryptPasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthService authService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setPassword("$2a$10$hashedpassword");
        testUser.setNickname("Test User");
    }

    @Test
    void login_Success() {
        // Given
        LoginRequest request = new LoginRequest();
        request.setUsername("testuser");
        request.setPassword("password123");

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("password123", testUser.getPassword())).thenReturn(true);
        when(jwtUtil.generateToken(1L, "testuser")).thenReturn("mock.jwt.token");
        when(jwtUtil.getExpiration()).thenReturn(7200L);

        // When
        LoginResponse response = authService.login(request);

        // Then
        assertNotNull(response);
        assertEquals("mock.jwt.token", response.getToken());
        assertEquals(7200L, response.getExpiresIn());
        assertEquals("testuser", response.getUsername());
        verify(userRepository).findByUsername("testuser");
        verify(passwordEncoder).matches("password123", testUser.getPassword());
        verify(jwtUtil).generateToken(1L, "testuser");
    }

    @Test
    void login_UserNotFound_ThrowsException() {
        // Given
        LoginRequest request = new LoginRequest();
        request.setUsername("nonexistent");
        request.setPassword("password123");

        when(userRepository.findByUsername("nonexistent")).thenReturn(Optional.empty());
        // Mock the dummy password check to prevent timing attacks
        when(passwordEncoder.matches(eq("password123"), anyString())).thenReturn(false);

        // When & Then
        BadCredentialsException exception = assertThrows(BadCredentialsException.class,
                () -> authService.login(request));
        assertEquals("用户名或密码错误", exception.getMessage());
        verify(userRepository).findByUsername("nonexistent");
        verify(passwordEncoder).matches(eq("password123"), anyString());
        verify(jwtUtil, never()).generateToken(any(), any());
    }

    @Test
    void login_WrongPassword_ThrowsException() {
        // Given
        LoginRequest request = new LoginRequest();
        request.setUsername("testuser");
        request.setPassword("wrongpassword");

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("wrongpassword", testUser.getPassword())).thenReturn(false);

        // When & Then
        BadCredentialsException exception = assertThrows(BadCredentialsException.class,
                () -> authService.login(request));
        assertEquals("用户名或密码错误", exception.getMessage());
        verify(userRepository).findByUsername("testuser");
        verify(passwordEncoder).matches("wrongpassword", testUser.getPassword());
        verify(jwtUtil, never()).generateToken(any(), any());
    }
}
