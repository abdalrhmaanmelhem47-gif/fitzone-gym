package com.fitzone.model;

public record Booking(int id, int memberId, int classId, boolean cancelled) {
}
