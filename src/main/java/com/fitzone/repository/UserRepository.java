package com.fitzone.repository;

import com.fitzone.db.Database;
import com.fitzone.model.Role;
import com.fitzone.model.User;

import java.util.Optional;

public class UserRepository extends JdbcRepository {

    private static final RowMapper<User> MAPPER = rs -> new User(
            rs.getInt("id"), rs.getString("username"), rs.getString("password_hash"),
            Role.valueOf(rs.getString("role")), rs.getInt("failed_attempts"), rs.getInt("locked") == 1);

    public UserRepository(Database database) {
        super(database);
    }

    public User save(String username, String passwordHash, Role role) {
        int id = update("INSERT INTO users(username, password_hash, role) VALUES (?,?,?)",
                username, passwordHash, role);
        return new User(id, username, passwordHash, role, 0, false);
    }

    public Optional<User> findByUsername(String username) {
        return queryOne("SELECT * FROM users WHERE username = ?", MAPPER, username);
    }

    public void updateLoginState(int id, int failedAttempts, boolean locked) {
        update("UPDATE users SET failed_attempts = ?, locked = ? WHERE id = ?", failedAttempts, locked, id);
    }

    public void updatePassword(int id, String passwordHash) {
        update("UPDATE users SET password_hash = ? WHERE id = ?", passwordHash, id);
    }
}
