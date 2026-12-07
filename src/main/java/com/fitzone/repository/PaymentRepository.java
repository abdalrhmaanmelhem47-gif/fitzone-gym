package com.fitzone.repository;

import com.fitzone.db.Database;
import com.fitzone.model.Payment;

import java.time.LocalDate;
import java.util.List;

public class PaymentRepository extends JdbcRepository {

    private static final RowMapper<Payment> MAPPER = rs -> new Payment(
            rs.getInt("id"), rs.getInt("subscription_id"), rs.getDouble("amount"),
            toDate(rs.getString("payment_date")));

    public PaymentRepository(Database database) {
        super(database);
    }

    public Payment save(int subscriptionId, double amount, LocalDate date) {
        int id = update("INSERT INTO payments(subscription_id, amount, payment_date) VALUES (?,?,?)",
                subscriptionId, amount, date);
        return new Payment(id, subscriptionId, amount, date);
    }

    /** Payments made in the given calendar month (yyyy-MM). */
    public List<Payment> findByMonth(int year, int month) {
        String prefix = String.format("%04d-%02d", year, month);
        return query("SELECT * FROM payments WHERE substr(payment_date, 1, 7) = ?", MAPPER, prefix);
    }
}
