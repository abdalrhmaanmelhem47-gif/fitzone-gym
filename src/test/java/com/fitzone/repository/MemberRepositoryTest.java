package com.fitzone.repository;

import com.fitzone.db.Database;
import com.fitzone.exception.DataAccessException;
import com.fitzone.model.Member;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * CRUD tests that must run in order on ONE shared database:
 * {@code @TestInstance(PER_CLASS)} + {@code @TestMethodOrder} + {@code @Order}.
 */
@Tag("database")
@DisplayName("MemberRepository - ordered CRUD on a shared database")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class MemberRepositoryTest {

    private Database database;
    private MemberRepository repository;

    @BeforeAll
    void openDatabase() {
        database = Database.inMemory();
        repository = new MemberRepository(database);
    }

    @AfterAll
    void closeDatabase() {
        database.close();
    }

    @Test
    @Order(1)
    @DisplayName("1. Create")
    void create() {
        Member saved = repository.save("Ahmad Saleh", 22, "0791234567", "ahmad@mail.com");
        assertEquals(1, saved.id());
    }

    @Test
    @Order(2)
    @DisplayName("2. Read")
    void read() {
        Member found = repository.findById(1).orElseThrow();
        assertEquals("Ahmad Saleh", found.name());
        assertTrue(repository.existsByEmail("AHMAD@mail.com"), "email lookup ignores case");
    }

    @Test
    @Order(3)
    @DisplayName("3. Update")
    void update() {
        repository.updatePhone(1, "0781111111");
        assertEquals("0781111111", repository.findById(1).orElseThrow().phone());
    }

    @Test
    @Order(4)
    @DisplayName("4. Unique email is enforced by the database")
    void uniqueEmail() {
        assertThrows(DataAccessException.class,
                () -> repository.save("Copy", 30, "0791234567", "ahmad@mail.com"));
    }

    @Test
    @Order(5)
    @DisplayName("5. Data is persisted to a real file (@TempDir)")
    void fileDatabase(@TempDir Path tempDir) {
        Path file = tempDir.resolve("fitzone-test.db");
        try (Database fileDb = Database.file(file.toString())) {
            new MemberRepository(fileDb).save("File User", 40, "0771234567", "file@mail.com");
        }
        assertTrue(Files.exists(file));
        try (Database reopened = Database.file(file.toString())) {
            assertEquals(1, new MemberRepository(reopened).findAll().size());
        }
    }
}
