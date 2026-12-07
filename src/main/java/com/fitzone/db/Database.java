package com.fitzone.db;

import com.fitzone.exception.DataAccessException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Owns the single SQLite connection used by the application and creates the schema.
 * Use {@link #file(String)} for the real application and {@link #inMemory()} for tests.
 */
public final class Database implements AutoCloseable {

    private static final String[] SCHEMA = {
        """
        CREATE TABLE IF NOT EXISTS users (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            username TEXT NOT NULL UNIQUE,
            password_hash TEXT NOT NULL,
            role TEXT NOT NULL,
            failed_attempts INTEGER NOT NULL DEFAULT 0,
            locked INTEGER NOT NULL DEFAULT 0)
        """,
        """
        CREATE TABLE IF NOT EXISTS members (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            name TEXT NOT NULL,
            age INTEGER NOT NULL,
            phone TEXT NOT NULL,
            email TEXT NOT NULL UNIQUE)
        """,
        """
        CREATE TABLE IF NOT EXISTS subscriptions (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            member_id INTEGER NOT NULL REFERENCES members(id),
            start_date TEXT NOT NULL,
            end_date TEXT NOT NULL,
            fee REAL NOT NULL,
            amount_paid REAL NOT NULL DEFAULT 0,
            status TEXT NOT NULL,
            freeze_start TEXT,
            freeze_end TEXT)
        """,
        """
        CREATE TABLE IF NOT EXISTS trainers (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            name TEXT NOT NULL,
            experience_years INTEGER NOT NULL,
            hourly_rate REAL NOT NULL,
            specialty TEXT NOT NULL)
        """,
        """
        CREATE TABLE IF NOT EXISTS class_sessions (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            name TEXT NOT NULL,
            trainer_id INTEGER NOT NULL REFERENCES trainers(id),
            capacity INTEGER NOT NULL,
            duration_minutes INTEGER NOT NULL,
            start_time TEXT NOT NULL)
        """,
        """
        CREATE TABLE IF NOT EXISTS bookings (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            member_id INTEGER NOT NULL REFERENCES members(id),
            class_id INTEGER NOT NULL REFERENCES class_sessions(id),
            cancelled INTEGER NOT NULL DEFAULT 0)
        """,
        """
        CREATE TABLE IF NOT EXISTS personal_sessions (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            member_id INTEGER NOT NULL REFERENCES members(id),
            trainer_id INTEGER NOT NULL REFERENCES trainers(id),
            hours INTEGER NOT NULL,
            cost REAL NOT NULL)
        """,
        """
        CREATE TABLE IF NOT EXISTS attendance (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            member_id INTEGER NOT NULL REFERENCES members(id),
            check_in_time TEXT NOT NULL)
        """,
        """
        CREATE TABLE IF NOT EXISTS payments (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            subscription_id INTEGER NOT NULL REFERENCES subscriptions(id),
            amount REAL NOT NULL,
            payment_date TEXT NOT NULL)
        """,
        """
        CREATE TABLE IF NOT EXISTS promo_codes (
            code TEXT PRIMARY KEY,
            discount_percent INTEGER NOT NULL,
            min_amount REAL NOT NULL,
            expiry_date TEXT NOT NULL)
        """
    };

    private final Connection connection;

    private Database(String url) {
        try {
            this.connection = DriverManager.getConnection(url);
            createSchema();
        } catch (SQLException e) {
            throw new DataAccessException("Cannot open database " + url, e);
        }
    }

    public static Database file(String path) {
        return new Database("jdbc:sqlite:" + path);
    }

    public static Database inMemory() {
        return new Database("jdbc:sqlite::memory:");
    }

    public Connection connection() {
        return connection;
    }

    private void createSchema() throws SQLException {
        try (Statement st = connection.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
            for (String ddl : SCHEMA) {
                st.execute(ddl);
            }
        }
    }

    @Override
    public void close() {
        try {
            connection.close();
        } catch (SQLException e) {
            throw new DataAccessException("Cannot close database", e);
        }
    }
}
