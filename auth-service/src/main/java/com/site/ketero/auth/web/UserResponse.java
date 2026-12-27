package com.site.ketero.auth.web;

import java.time.Instant;

import com.site.ketero.auth.user.Role;
import com.site.ketero.auth.user.User;

public record UserResponse(Long id, String email, String fullName, Role role, Instant createdAt) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getEmail(), user.getFullName(), user.getRole(),
                user.getCreatedAt());
    }
}