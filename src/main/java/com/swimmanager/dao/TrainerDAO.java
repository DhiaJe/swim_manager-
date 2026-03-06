package com.swimmanager.dao;

import com.swimmanager.model.Trainer;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


public class TrainerDAO {
    private final DatabaseManager dbManager;

    public TrainerDAO() {
        this.dbManager = DatabaseManager.getInstance();
    }

    public Optional<Trainer> findById(int id) {
        String sql = "SELECT * FROM trainers WHERE id = ?";
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return Optional.of(mapResultSetToTrainer(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding trainer by id: " + e.getMessage());
        }
        return Optional.empty();
    }

    public Optional<Trainer> findByUserId(int userId) {
        String sql = "SELECT * FROM trainers WHERE user_id = ?";
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return Optional.of(mapResultSetToTrainer(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding trainer by user id: " + e.getMessage());
        }
        return Optional.empty();
    }

    public List<Trainer> findAll() {
        List<Trainer> trainers = new ArrayList<>();
        String sql = "SELECT * FROM trainers WHERE active = 1 ORDER BY last_name, first_name";
        try (Statement stmt = dbManager.getConnection().createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                trainers.add(mapResultSetToTrainer(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding all trainers: " + e.getMessage());
        }
        return trainers;
    }

    public List<Trainer> findBySpecialization(String specialization) {
        List<Trainer> trainers = new ArrayList<>();
        String sql = "SELECT * FROM trainers WHERE specialization = ? AND active = 1 ORDER BY last_name, first_name";
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, specialization);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                trainers.add(mapResultSetToTrainer(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding trainers by specialization: " + e.getMessage());
        }
        return trainers;
    }

    public int save(Trainer trainer) {
        String sql = """
                INSERT INTO trainers (user_id, first_name, last_name, specialization,
                    phone_number, email, hire_date, certification, active)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(sql,
                Statement.RETURN_GENERATED_KEYS)) {
            if (trainer.getUserId() > 0) {
                pstmt.setInt(1, trainer.getUserId());
            } else {
                pstmt.setNull(1, Types.INTEGER);
            }
            pstmt.setString(2, trainer.getFirstName());
            pstmt.setString(3, trainer.getLastName());
            pstmt.setString(4, trainer.getSpecialization());
            pstmt.setString(5, trainer.getPhoneNumber());
            pstmt.setString(6, trainer.getEmail());
            pstmt.setString(7,
                    trainer.getHireDate() != null ? trainer.getHireDate().toString() : LocalDate.now().toString());
            pstmt.setString(8, trainer.getCertification());
            pstmt.setInt(9, trainer.isActive() ? 1 : 0);
            pstmt.executeUpdate();

            ResultSet keys = pstmt.getGeneratedKeys();
            if (keys.next()) {
                return keys.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error saving trainer: " + e.getMessage());
        }
        return -1;
    }

    public boolean update(Trainer trainer) {
        String sql = """
                UPDATE trainers SET user_id = ?, first_name = ?, last_name = ?, specialization = ?,
                    phone_number = ?, email = ?, certification = ?, active = ?
                WHERE id = ?
                """;
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(sql)) {
            if (trainer.getUserId() > 0) {
                pstmt.setInt(1, trainer.getUserId());
            } else {
                pstmt.setNull(1, Types.INTEGER);
            }
            pstmt.setString(2, trainer.getFirstName());
            pstmt.setString(3, trainer.getLastName());
            pstmt.setString(4, trainer.getSpecialization());
            pstmt.setString(5, trainer.getPhoneNumber());
            pstmt.setString(6, trainer.getEmail());
            pstmt.setString(7, trainer.getCertification());
            pstmt.setInt(8, trainer.isActive() ? 1 : 0);
            pstmt.setInt(9, trainer.getId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating trainer: " + e.getMessage());
        }
        return false;
    }

    public boolean delete(int id) {
        String sql = "UPDATE trainers SET active = 0 WHERE id = ?";
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting trainer: " + e.getMessage());
        }
        return false;
    }

    public int count() {
        String sql = "SELECT COUNT(*) FROM trainers WHERE active = 1";
        try (Statement stmt = dbManager.getConnection().createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error counting trainers: " + e.getMessage());
        }
        return 0;
    }

    public int countSwimmers(int trainerId) {
        String sql = "SELECT COUNT(*) FROM swimmers WHERE assigned_trainer_id = ? AND active = 1";
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(sql)) {
            pstmt.setInt(1, trainerId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error counting trainer's swimmers: " + e.getMessage());
        }
        return 0;
    }

    private Trainer mapResultSetToTrainer(ResultSet rs) throws SQLException {
        Trainer trainer = new Trainer();
        trainer.setId(rs.getInt("id"));
        trainer.setUserId(rs.getInt("user_id"));
        trainer.setFirstName(rs.getString("first_name"));
        trainer.setLastName(rs.getString("last_name"));
        trainer.setSpecialization(rs.getString("specialization"));
        trainer.setPhoneNumber(rs.getString("phone_number"));
        trainer.setEmail(rs.getString("email"));
        Date hireDate = rs.getDate("hire_date");
        if (hireDate != null) {
            trainer.setHireDate(hireDate.toLocalDate());
        }
        trainer.setCertification(rs.getString("certification"));
        trainer.setActive(rs.getInt("active") == 1);
        return trainer;
    }
}
