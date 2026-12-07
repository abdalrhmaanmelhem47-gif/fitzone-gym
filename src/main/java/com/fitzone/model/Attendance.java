package com.fitzone.model;

import java.time.LocalDateTime;

public record Attendance(int id, int memberId, LocalDateTime checkInTime) {
}
