package com.training.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.training.model.User;
import com.training.config.SessionEmployee;
import com.training.repository.UserRepository;
import com.training.exception.DuplicateResourceException;
import com.training.exception.ResourceNotFoundException;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepository;
    private final SessionEmployee employee;

    public UserController(UserRepository userRepository, SessionEmployee employee) {
        this.userRepository = userRepository;
        this.employee = employee;
    }

    @GetMapping
    public ResponseEntity<List<User>> getAllUsers(jakarta.servlet.http.HttpSession session) {
        employee.requireAnyRole(session, "ADMIN");
        return ResponseEntity.ok(userRepository.findAll());
    }

    @GetMapping("/{userId}")
    public ResponseEntity<User> getUserById(@PathVariable int userId, jakarta.servlet.http.HttpSession session) {
        employee.requireAnyRole(session, "ADMIN");
        return userRepository.findById(userId)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException("User " + userId + " was not found."));
    }

    @PostMapping
    public ResponseEntity<User> createUser(@RequestBody User user, jakarta.servlet.http.HttpSession session) {
        employee.requireAnyRole(session, "ADMIN");
        if (userRepository.existsById(user.getUserId())) {
            throw new DuplicateResourceException("User " + user.getUserId() + " already exists.");
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(userRepository.save(user));
    }

    @PutMapping("/{userId}")
    public ResponseEntity<User> updateUser(@PathVariable int userId, @RequestBody User user, jakarta.servlet.http.HttpSession session) {
        employee.requireAnyRole(session, "ADMIN");
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User " + userId + " was not found.");
        }
        user.setUserId(userId);
        return ResponseEntity.ok(userRepository.save(user));
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> deleteUser(@PathVariable int userId, jakarta.servlet.http.HttpSession session) {
        employee.requireAnyRole(session, "ADMIN");
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User " + userId + " was not found.");
        }
        userRepository.deleteById(userId);
        return ResponseEntity.noContent().build();
    }
}
