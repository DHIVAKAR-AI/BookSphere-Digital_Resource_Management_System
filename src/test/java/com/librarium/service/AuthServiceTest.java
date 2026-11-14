package com.librarium.service;

import com.librarium.dto.AuthResponseDTO;
import com.librarium.dto.LoginRequestDTO;
import com.librarium.dto.SignupRequestDTO;
import com.librarium.entity.User;
import com.librarium.exception.BadRequestException;
import com.librarium.repository.UserRepository;
import com.librarium.service.impl.AuthServiceImpl;
import com.librarium.util.PasswordUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AuthServiceImpl authService;

    private User sampleUser;

    @BeforeEach
    void setUp() {
        String hashedPassword = PasswordUtil.hashPassword("secret123");
        sampleUser = new User("johndoe", "john@example.com", hashedPassword, "John Doe", "STUDENT");
        sampleUser.setId(1L);
    }

    @Test
    @DisplayName("Should login successfully with valid credentials")
    void testLogin_Success() {
        LoginRequestDTO request = new LoginRequestDTO("johndoe", "secret123");
        when(userRepository.findByUsernameOrEmail("johndoe")).thenReturn(Optional.of(sampleUser));

        AuthResponseDTO response = authService.login(request);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("johndoe", response.getUsername());
        assertNotNull(response.getToken());
    }

    @Test
    @DisplayName("Should throw BadRequestException for invalid password")
    void testLogin_InvalidPassword() {
        LoginRequestDTO request = new LoginRequestDTO("johndoe", "wrongpassword");
        when(userRepository.findByUsernameOrEmail("johndoe")).thenReturn(Optional.of(sampleUser));

        assertThrows(BadRequestException.class, () -> authService.login(request));
    }

    @Test
    @DisplayName("Should throw BadRequestException for non-existent user")
    void testLogin_UserNotFound() {
        LoginRequestDTO request = new LoginRequestDTO("nonexistent", "secret123");
        when(userRepository.findByUsernameOrEmail("nonexistent")).thenReturn(Optional.empty());

        assertThrows(BadRequestException.class, () -> authService.login(request));
    }

    @Test
    @DisplayName("Should signup new user successfully")
    void testSignup_Success() {
        SignupRequestDTO request = new SignupRequestDTO("Jane Doe", "janedoe", "jane@example.com", "mypassword", "STUDENT");
        when(userRepository.existsByUsernameIgnoreCase("janedoe")).thenReturn(false);
        when(userRepository.existsByEmailIgnoreCase("jane@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User u = invocation.getArgument(0);
            u.setId(2L);
            return u;
        });

        AuthResponseDTO response = authService.signup(request);

        assertNotNull(response);
        assertEquals(2L, response.getId());
        assertEquals("janedoe", response.getUsername());
        assertNotNull(response.getToken());
    }

    @Test
    @DisplayName("Should throw BadRequestException when username is duplicate")
    void testSignup_DuplicateUsername() {
        SignupRequestDTO request = new SignupRequestDTO("Jane Doe", "johndoe", "jane@example.com", "mypassword", "STUDENT");
        when(userRepository.existsByUsernameIgnoreCase("johndoe")).thenReturn(true);

        assertThrows(BadRequestException.class, () -> authService.signup(request));
        verify(userRepository, never()).save(any(User.class));
    }
}

