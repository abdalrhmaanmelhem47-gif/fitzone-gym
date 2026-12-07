package com.fitzone.repository;

import com.fitzone.db.Database;
import com.fitzone.model.Member;

import java.util.List;
import java.util.Optional;

public class MemberRepository extends JdbcRepository {

    private static final RowMapper<Member> MAPPER = rs -> new Member(
            rs.getInt("id"), rs.getString("name"), rs.getInt("age"),
            rs.getString("phone"), rs.getString("email"));

    public MemberRepository(Database database) {
        super(database);
    }

    public Member save(String name, int age, String phone, String email) {
        int id = update("INSERT INTO members(name, age, phone, email) VALUES (?,?,?,?)",
                name, age, phone, email);
        return new Member(id, name, age, phone, email);
    }

    public Optional<Member> findById(int id) {
        return queryOne("SELECT * FROM members WHERE id = ?", MAPPER, id);
    }

    public boolean existsByEmail(String email) {
        return queryOne("SELECT * FROM members WHERE lower(email) = lower(?)", MAPPER, email).isPresent();
    }

    public void updatePhone(int id, String phone) {
        update("UPDATE members SET phone = ? WHERE id = ?", phone, id);
    }

    public List<Member> searchByNameOrEmail(String keyword) {
        String pattern = "%" + keyword.toLowerCase() + "%";
        return query("SELECT * FROM members WHERE lower(name) LIKE ? OR lower(email) LIKE ? ORDER BY name",
                MAPPER, pattern, pattern);
    }

    public List<Member> findAll() {
        return query("SELECT * FROM members ORDER BY id", MAPPER);
    }
}
