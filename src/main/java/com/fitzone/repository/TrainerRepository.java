package com.fitzone.repository;

import com.fitzone.db.Database;
import com.fitzone.model.PersonalSession;
import com.fitzone.model.Trainer;

import java.util.List;
import java.util.Optional;

public class TrainerRepository extends JdbcRepository {

    private static final RowMapper<Trainer> MAPPER = rs -> new Trainer(
            rs.getInt("id"), rs.getString("name"), rs.getInt("experience_years"),
            rs.getDouble("hourly_rate"), rs.getString("specialty"));

    public TrainerRepository(Database database) {
        super(database);
    }

    public Trainer save(String name, int experienceYears, double hourlyRate, String specialty) {
        int id = update("INSERT INTO trainers(name, experience_years, hourly_rate, specialty) VALUES (?,?,?,?)",
                name, experienceYears, hourlyRate, specialty);
        return new Trainer(id, name, experienceYears, hourlyRate, specialty);
    }

    public Optional<Trainer> findById(int id) {
        return queryOne("SELECT * FROM trainers WHERE id = ?", MAPPER, id);
    }

    public List<Trainer> findAll() {
        return query("SELECT * FROM trainers ORDER BY id", MAPPER);
    }

    public PersonalSession savePersonalSession(int memberId, int trainerId, int hours, double cost) {
        int id = update("INSERT INTO personal_sessions(member_id, trainer_id, hours, cost) VALUES (?,?,?,?)",
                memberId, trainerId, hours, cost);
        return new PersonalSession(id, memberId, trainerId, hours, cost);
    }
}
