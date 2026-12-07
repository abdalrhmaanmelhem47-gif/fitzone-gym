package com.fitzone.repository;

import com.fitzone.db.Database;
import com.fitzone.model.Booking;
import com.fitzone.model.ClassSession;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class ClassRepository extends JdbcRepository {

    private static final RowMapper<ClassSession> CLASS_MAPPER = rs -> new ClassSession(
            rs.getInt("id"), rs.getString("name"), rs.getInt("trainer_id"), rs.getInt("capacity"),
            rs.getInt("duration_minutes"), toDateTime(rs.getString("start_time")));

    private static final RowMapper<Booking> BOOKING_MAPPER = rs -> new Booking(
            rs.getInt("id"), rs.getInt("member_id"), rs.getInt("class_id"), rs.getInt("cancelled") == 1);

    public ClassRepository(Database database) {
        super(database);
    }

    public ClassSession saveClass(String name, int trainerId, int capacity, int duration,
                                  java.time.LocalDateTime startTime) {
        int id = update("INSERT INTO class_sessions(name, trainer_id, capacity, duration_minutes, start_time) "
                + "VALUES (?,?,?,?,?)", name, trainerId, capacity, duration, startTime);
        return new ClassSession(id, name, trainerId, capacity, duration, startTime);
    }

    public Optional<ClassSession> findClassById(int id) {
        return queryOne("SELECT * FROM class_sessions WHERE id = ?", CLASS_MAPPER, id);
    }

    public List<ClassSession> findAllClasses() {
        return query("SELECT * FROM class_sessions ORDER BY start_time", CLASS_MAPPER);
    }

    public Booking saveBooking(int memberId, int classId) {
        int id = update("INSERT INTO bookings(member_id, class_id) VALUES (?,?)", memberId, classId);
        return new Booking(id, memberId, classId, false);
    }

    public Optional<Booking> findBookingById(int id) {
        return queryOne("SELECT * FROM bookings WHERE id = ?", BOOKING_MAPPER, id);
    }

    public int countActiveBookings(int classId) {
        return query("SELECT * FROM bookings WHERE class_id = ? AND cancelled = 0", BOOKING_MAPPER, classId).size();
    }

    public boolean hasActiveBooking(int memberId, int classId) {
        return queryOne("SELECT * FROM bookings WHERE member_id = ? AND class_id = ? AND cancelled = 0",
                BOOKING_MAPPER, memberId, classId).isPresent();
    }

    /** Number of non-cancelled bookings the member holds for classes on the given day. */
    public int countMemberBookingsOn(int memberId, LocalDate day) {
        return query("SELECT b.* FROM bookings b JOIN class_sessions c ON c.id = b.class_id "
                        + "WHERE b.member_id = ? AND b.cancelled = 0 AND substr(c.start_time, 1, 10) = ?",
                BOOKING_MAPPER, memberId, day).size();
    }

    public void cancelBooking(int id) {
        update("UPDATE bookings SET cancelled = 1 WHERE id = ?", id);
    }
}
