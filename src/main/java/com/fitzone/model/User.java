package com.fitzone.model;

public record User(int id, String username, String passwordHash, Role role,
                   int failedAttempts, boolean locked) {
}
