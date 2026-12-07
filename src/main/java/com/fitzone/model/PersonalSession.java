package com.fitzone.model;

public record PersonalSession(int id, int memberId, int trainerId, int hours, double cost) {
}
