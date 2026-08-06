package com.training.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.training.dao.AuthService;
import com.training.dto.AuthUserResponse;
import com.training.dto.LoginRequest;
import com.training.dto.SignupRequest;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final String USER_ID = com.training.config.SessionEmployee.USER_ID;
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/signup")
    public ResponseEntity<AuthUserResponse> signup(@RequestBody SignupRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.signup(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthUserResponse> login(@RequestBody LoginRequest request, HttpSession session) {
        AuthUserResponse user = authService.login(request);
        session.setAttribute(USER_ID, user.id());
        session.setMaxInactiveInterval(request.rememberMe() ? 30 * 24 * 60 * 60 : 30 * 60);
        return ResponseEntity.ok(user);
    }

    @GetMapping("/me")
    public ResponseEntity<AuthUserResponse> me(HttpSession session) {
        Object userId = session.getAttribute(USER_ID);
        if (!(userId instanceof Integer)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(authService.getByUserId((Integer) userId));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpSession session) {
        session.invalidate();
        return ResponseEntity.noContent().build();
    }
}
