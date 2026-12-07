package com.fitzone.repository;

import com.fitzone.db.Database;
import com.fitzone.model.Subscription;
import com.fitzone.model.SubscriptionStatus;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class SubscriptionRepository extends JdbcRepository {

    private static final RowMapper<Subscription> MAPPER = rs -> new Subscription(
            rs.getInt("id"), rs.getInt("member_id"),
            toDate(rs.getString("start_date")), toDate(rs.getString("end_date")),
            rs.getDouble("fee"), rs.getDouble("amount_paid"),
            SubscriptionStatus.valueOf(rs.getString("status")),
            toDate(rs.getString("freeze_start")), toDate(rs.getString("freeze_end")));

    public SubscriptionRepository(Database database) {
        super(database);
    }

    public Subscription save(int memberId, LocalDate start, LocalDate end, double fee) {
        int id = update("INSERT INTO subscriptions(member_id, start_date, end_date, fee, status) VALUES (?,?,?,?,?)",
                memberId, start, end, fee, SubscriptionStatus.ACTIVE);
        return new Subscription(id, memberId, start, end, fee, 0, SubscriptionStatus.ACTIVE, null, null);
    }

    public Optional<Subscription> findById(int id) {
        return queryOne("SELECT * FROM subscriptions WHERE id = ?", MAPPER, id);
    }

    public List<Subscription> findByMember(int memberId) {
        return query("SELECT * FROM subscriptions WHERE member_id = ? ORDER BY end_date DESC", MAPPER, memberId);
    }

    /** Returns the subscription of the member that covers the given day, if any. */
    public Optional<Subscription> findActiveOn(int memberId, LocalDate day) {
        return findByMember(memberId).stream().filter(s -> s.isActiveOn(day)).findFirst();
    }

    public void updateEndDate(int id, LocalDate endDate, double fee) {
        update("UPDATE subscriptions SET end_date = ?, fee = ? WHERE id = ?", endDate, fee, id);
    }

    public void updateFreeze(int id, LocalDate freezeStart, LocalDate freezeEnd, LocalDate newEndDate) {
        update("UPDATE subscriptions SET freeze_start = ?, freeze_end = ?, end_date = ? WHERE id = ?",
                freezeStart, freezeEnd, newEndDate, id);
    }

    public void updateStatus(int id, SubscriptionStatus status) {
        update("UPDATE subscriptions SET status = ? WHERE id = ?", status, id);
    }

    public void updateAmountPaid(int id, double amountPaid) {
        update("UPDATE subscriptions SET amount_paid = ? WHERE id = ?", amountPaid, id);
    }

    public List<Subscription> findAll() {
        return query("SELECT * FROM subscriptions ORDER BY id", MAPPER);
    }
}
