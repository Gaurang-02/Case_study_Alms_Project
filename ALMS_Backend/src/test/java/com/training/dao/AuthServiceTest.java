package com.training.dao;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.training.dto.AuthUserResponse;
import com.training.dto.LoginRequest;
import com.training.dto.SignupRequest;
import com.training.exception.DuplicateResourceException;
import com.training.model.User;
import com.training.repository.UserRepository;

/**
 * Unit tests for {@link AuthService}. All repository interactions are mocked so no
 * database is required.
 */
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AuthService authService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void signup_successful() {
        SignupRequest req = new SignupRequest(null, "John Doe", "john@example.com", "IT", "Passw0rd1");
        // No existing user with this email
        when(userRepository.existsByUsernameIgnoreCase("john@example.com")).thenReturn(false);
        // Max existing userId is 0, so new id will be 1
        when(userRepository.findMaximumUserId()).thenReturn(0);
        // Save returns the passed user
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        AuthUserResponse resp = authService.signup(req);
        assertNotNull(resp);
        assertEquals("john@example.com", resp.email());
        assertTrue(resp.id() > 0);
        assertEquals("ALM_ANALYST", resp.role());
        // Password should be stored encoded (starts with $2)
        verify(userRepository).save(argThat(u -> u.getPassword().startsWith("$2")));
    }

    @Test
    void signup_duplicateEmail_throwsException() {
        SignupRequest req = new SignupRequest(null, "John Doe", "john@example.com", "IT", "Passw0rd1");
        when(userRepository.existsByUsernameIgnoreCase("john@example.com")).thenReturn(true);
        assertThrows(DuplicateResourceException.class, () -> authService.signup(req));
    }

    @Test
    void login_successful() {
        // Password stored as BCrypt hash
        String raw = "Passw0rd1";
        String encoded = new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder().encode(raw);
        User user = new User(1, "ALM000001", "John Doe", "john@example.com", encoded, "ALM_ANALYST", "IT", "ACTIVE");
        when(userRepository.findByUsernameIgnoreCase("john@example.com")).thenReturn(Optional.of(user));

        LoginRequest req = new LoginRequest("john@example.com", raw, false);
        AuthUserResponse resp = authService.login(req);
        assertEquals(user.getUserId(), resp.id());
        assertEquals(user.getEmployeeId(), resp.employeeId());
    }

    @Test
    void login_wrongPassword_throwsException() {
        String raw = "Passw0rd1";
        String encoded = new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder().encode(raw);
        User user = new User(1, "ALM000001", "John Doe", "john@example.com", encoded, "ALM_ANALYST", "IT", "ACTIVE");
        when(userRepository.findByUsernameIgnoreCase("john@example.com")).thenReturn(Optional.of(user));

        LoginRequest req = new LoginRequest("john@example.com", "WrongPass", false);
        assertThrows(IllegalArgumentException.class, () -> authService.login(req));
    }
}
