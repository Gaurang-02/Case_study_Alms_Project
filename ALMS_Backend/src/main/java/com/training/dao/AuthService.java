package com.training.dao;

import java.util.Locale;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.training.dto.AuthUserResponse;
import com.training.dto.LoginRequest;
import com.training.dto.SignupRequest;
import com.training.exception.DuplicateResourceException;
import com.training.model.User;
import com.training.repository.UserRepository;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public synchronized AuthUserResponse signup(SignupRequest request) {
        String fullName = requireText(request.fullName(),
                "Full name is required.");
        String email = normalizeEmail(request.email());
        String department = requireText(request.department(),
                "Department is required.");
        String password = requireText(request.password(),
                "Password is required.");

        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException(
                    "Enter a valid official email address.");
        }

        if (password.length() < 8
                || !password.matches(".*[A-Za-z].*")
                || !password.matches(".*\\d.*")) {
            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters, one letter and one number.");
        }

        if (userRepository.existsByUsernameIgnoreCase(email)) {
            throw new DuplicateResourceException(
                    "An employee account with this email already exists.");
        }

        int userId = userRepository.findMaximumUserId() + 1;
        String employeeId = generateEmployeeId(userId);

        User user = new User(
                userId,
                employeeId,
                fullName,
                email,
                passwordEncoder.encode(password),
                "ALM_ANALYST",
                department,
                "ACTIVE"
        );

        return toResponse(userRepository.save(user));
    }

    @Transactional
    public AuthUserResponse login(LoginRequest request) {
        String email = normalizeEmail(request.email());
        String password = requireText(request.password(),
                "Password is required.");

        User user = userRepository.findByUsernameIgnoreCase(email)
                .orElseThrow(() -> new IllegalArgumentException(
                        "The employee email or password is incorrect."));

        if (!"ACTIVE".equalsIgnoreCase(user.getStatus())) {
            throw new IllegalArgumentException(
                    "This employee account is not active.");
        }

        if (!isPasswordValid(password, user.getPassword())) {
            throw new IllegalArgumentException(
                    "The employee email or password is incorrect.");
        }

        if (!user.getPassword().startsWith("$2")) {
            user.setPassword(passwordEncoder.encode(password));
            userRepository.save(user);
        }

        return toResponse(user);
    }

    @Transactional(readOnly = true)
    public AuthUserResponse getByUserId(int userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "The authenticated employee no longer exists."));

        if (!"ACTIVE".equalsIgnoreCase(user.getStatus())) {
            throw new SecurityException("Employee account is not active.");
        }

        return toResponse(user);
    }

    private String generateEmployeeId(int userId) {
        int candidate = userId;
        String employeeId;

        do {
            employeeId = String.format(
                    Locale.ROOT,
                    "ALM%06d",
                    candidate++
            );
        } while (userRepository.existsByEmployeeIdIgnoreCase(employeeId));

        return employeeId;
    }

    private boolean isPasswordValid(String raw, String stored) {
        return stored != null
                && (stored.startsWith("$2")
                ? passwordEncoder.matches(raw, stored)
                : stored.equals(raw));
    }

    private AuthUserResponse toResponse(User user) {
        return new AuthUserResponse(
                user.getUserId(),
                user.getEmployeeId(),
                user.getFullName(),
                user.getUsername(),
                user.getRole(),
                user.getDepartment(),
                user.getStatus()
        );
    }

    private String normalizeEmail(String value) {
        return requireText(value, "Employee email is required.")
                .toLowerCase(Locale.ROOT);
    }

    private String requireText(String value, String message) {
        String trimmedValue = value == null ? "" : value.trim();

        if (trimmedValue.isEmpty()) {
            throw new IllegalArgumentException(message);
        }

        return trimmedValue;
    }
}
