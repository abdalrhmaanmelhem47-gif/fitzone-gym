package com.fitzone.model;

import java.time.LocalDate;

public record Payment(int id, int subscriptionId, double amount, LocalDate paymentDate) {
}
