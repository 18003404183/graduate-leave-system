package com.homework.leave.service;

import com.homework.leave.model.UserRole;

public record AuthSession(Long userId, String username, String displayName, UserRole role, Long studentId) {

    public boolean isStudent() {
        return role == UserRole.STUDENT;
    }

    public boolean isAdmin() {
        return role == UserRole.ADMIN;
    }
}
