package com.fitzone.repository;

import com.fitzone.db.Database;
import com.fitzone.model.Attendance;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class AttendanceRepository extends JdbcRepository {

    private static final RowMapper<Attendance> MAPPER = rs -> new Attendance(
            rs.getInt("id"), rs.getInt("member_id"), toDateTime(rs.getString("check_in_time")));

    public AttendanceRepository(Database database) {
        super(database);
    }

    public Attendance save(int memberId, LocalDateTime time) {
        int id = update("INSERT INTO attendance(member_id, check_in_time) VALUES (?,?)", memberId, time);
        return new Attendance(id, memberId, time);
    }

    public boolean existsOn(int memberId, LocalDate day) {
        return queryOne("SELECT * FROM attendance WHERE member_id = ? AND substr(check_in_time, 1, 10) = ?",
                MAPPER, memberId, day).isPresent();
    }
}
