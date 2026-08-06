package com.training.config;

import org.springframework.stereotype.Component;
import com.training.model.User;
import com.training.repository.UserRepository;
import jakarta.servlet.http.HttpSession;

@Component
public class SessionEmployee {
    public static final String USER_ID = "ALM_USER_ID";
    private final UserRepository users;
    public SessionEmployee(UserRepository users) { this.users = users; }
    public User require(HttpSession session) {
        Object value = session.getAttribute(USER_ID);
        if (!(value instanceof Integer)) throw new SecurityException("Employee login is required.");
        User user = users.findById((Integer)value)
                .orElseThrow(() -> new SecurityException("Employee session is invalid."));
        if (!"ACTIVE".equalsIgnoreCase(user.getStatus())) {
            session.invalidate();
            throw new SecurityException("Employee account is not active.");
        }
        return user;
    }

    public User requireAnyRole(HttpSession session, String... roles) {
        User user = require(session);
        for (String role : roles) {
            if (role.equalsIgnoreCase(user.getRole())) return user;
        }
        throw new com.training.exception.ForbiddenException("You are not permitted to perform this action.");
    }

    public void requireOwnerOrAdmin(HttpSession session, User owner) {
        User user = require(session);
        if ("ADMIN".equalsIgnoreCase(user.getRole()) || user.getUserId() == owner.getUserId()) return;
        throw new com.training.exception.ForbiddenException("You may only modify scenarios you created.");
    }
}
