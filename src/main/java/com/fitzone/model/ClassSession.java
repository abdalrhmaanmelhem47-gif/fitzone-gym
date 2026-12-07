package com.fitzone.model;

import java.time.LocalDateTime;

public record ClassSession(int id, String name, int trainerId, int capacity,
                           int durationMinutes, LocalDateTime startTime) {
}
