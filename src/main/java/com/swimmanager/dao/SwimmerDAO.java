package com.swimmanager.dao;

import com.swimmanager.model.Swimmer;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SwimmerDAO {
    private final DatabaseManager dbManager;

    public SwimmerDAO() {
        this.dbManager = DatabaseManager.getInstance();
    }

    public Optional<Swimmer> findById(int id) {
        String sql = "SELECT * FROM swimmers WHERE id = ?";
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return Optional.of(mapResultSetToSwimmer(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding swimmer by id: " + e.getMessage());
        }
        return Optional.empty();
    }

    public Optional<Swimmer> findByUserId(int userId) {
        String sql = "SELECT * FROM swimmers WHERE user_id = ?";
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return Optional.of(mapResultSetToSwimmer(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding swimmer by user id: " + e.getMessage());
        }
        return Optional.empty();
    }

    public List<Swimmer> findAll() {
        return findAll(false);
    }

    public List<Swimmer> findAll(boolean includeInactive) {
        List<Swimmer> swimmers = new ArrayList<>();
        String sql = "SELECT * FROM swimmers";
        if (!includeInactive) {
            sql += " WHERE active = 1";
        }
        sql += " ORDER BY last_name, first_name";
        try (Statement stmt = dbManager.getConnection().createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                swimmers.add(mapResultSetToSwimmer(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding all swimmers: " + e.getMessage());
        }
        return swimmers;
    }

    public List<Swimmer> findByTrainer(int trainerId) {
        List<Swimmer> swimmers = new ArrayList<>();
        String sql = "SELECT * FROM swimmers WHERE assigned_trainer_id = ? AND active = 1 ORDER BY last_name, first_name";
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(sql)) {
            pstmt.setInt(1, trainerId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                swimmers.add(mapResultSetToSwimmer(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding swimmers by trainer: " + e.getMessage());
        }
        return swimmers;
    }

    public List<Swimmer> findByCategory(String category) {
        List<Swimmer> swimmers = new ArrayList<>();
        String sql = "SELECT * FROM swimmers WHERE category = ? AND active = 1 ORDER BY last_name, first_name";
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, category);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                swimmers.add(mapResultSetToSwimmer(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding swimmers by category: " + e.getMessage());
        }
        return swimmers;
    }

    public int save(Swimmer swimmer) {
        String sql = """
                INSERT INTO swimmers (user_id, first_name, last_name, date_of_birth, gender,
                    category, specialization, assigned_trainer_id, registration_date, phone_number,
                    emergency_contact, active)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(sql,
                Statement.RETURN_GENERATED_KEYS)) {
            if (swimmer.getUserId() > 0) {
                pstmt.setInt(1, swimmer.getUserId());
            } else {
                pstmt.setNull(1, Types.INTEGER);
            }
            pstmt.setString(2, swimmer.getFirstName());
            pstmt.setString(3, swimmer.getLastName());
            pstmt.setString(4, swimmer.getDateOfBirth() != null ? swimmer.getDateOfBirth().toString() : null);
            pstmt.setString(5, swimmer.getGender());
            pstmt.setString(6, swimmer.getCategory());
            pstmt.setString(7, swimmer.getSpecialization());
            if (swimmer.getAssignedTrainerId() > 0) {
                pstmt.setInt(8, swimmer.getAssignedTrainerId());
            } else {
                pstmt.setNull(8, Types.INTEGER);
            }
            pstmt.setString(9, swimmer.getRegistrationDate() != null ? swimmer.getRegistrationDate().toString()
                    : LocalDate.now().toString());
            pstmt.setString(10, swimmer.getPhoneNumber());
            pstmt.setString(11, swimmer.getEmergencyContact());
            pstmt.setInt(12, swimmer.isActive() ? 1 : 0);
            pstmt.executeUpdate();

            ResultSet keys = pstmt.getGeneratedKeys();
            if (keys.next()) {
                return keys.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error saving swimmer: " + e.getMessage());
        }
        return -1;
    }

    public boolean update(Swimmer swimmer) {
        String sql = """
                UPDATE swimmers SET user_id = ?, first_name = ?, last_name = ?, date_of_birth = ?, gender = ?,
                    category = ?, specialization = ?, assigned_trainer_id = ?, phone_number = ?,
                    emergency_contact = ?, active = ?
                WHERE id = ?
                """;
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(sql)) {
            if (swimmer.getUserId() > 0) {
                pstmt.setInt(1, swimmer.getUserId());
            } else {
                pstmt.setNull(1, Types.INTEGER);
            }
            pstmt.setString(2, swimmer.getFirstName());
            pstmt.setString(3, swimmer.getLastName());
            pstmt.setString(4, swimmer.getDateOfBirth() != null ? swimmer.getDateOfBirth().toString() : null);
            pstmt.setString(5, swimmer.getGender());
            pstmt.setString(6, swimmer.getCategory());
            pstmt.setString(7, swimmer.getSpecialization());
            if (swimmer.getAssignedTrainerId() > 0) {
                pstmt.setInt(8, swimmer.getAssignedTrainerId());
            } else {
                pstmt.setNull(8, Types.INTEGER);
            }
            pstmt.setString(9, swimmer.getPhoneNumber());
            pstmt.setString(10, swimmer.getEmergencyContact());
            pstmt.setInt(11, swimmer.isActive() ? 1 : 0);
            pstmt.setInt(12, swimmer.getId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating swimmer: " + e.getMessage());
        }
        return false;
    }

    public boolean delete(int id) {
        String sql = "UPDATE swimmers SET active = 0 WHERE id = ?";
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting swimmer: " + e.getMessage());
        }
        return false;
    }

    public int count() {
        return count(false);
    }

    public int count(boolean includeInactive) {
        String sql = "SELECT COUNT(*) FROM swimmers";
        if (!includeInactive) {
            sql += " WHERE active = 1";
        }
        try (Statement stmt = dbManager.getConnection().createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error counting swimmers: " + e.getMessage());
        }
        return 0;
    }

    private Swimmer mapResultSetToSwimmer(ResultSet rs) throws SQLException {
        Swimmer swimmer = new Swimmer();
        swimmer.setId(rs.getInt("id"));
        swimmer.setUserId(rs.getInt("user_id"));
        swimmer.setFirstName(rs.getString("first_name"));
        swimmer.setLastName(rs.getString("last_name"));
        Date dob = rs.getDate("date_of_birth");
        if (dob != null) {
            swimmer.setDateOfBirth(dob.toLocalDate());
        }
        swimmer.setGender(rs.getString("gender"));
        swimmer.setCategory(rs.getString("category"));
        swimmer.setSpecialization(rs.getString("specialization"));
        swimmer.setAssignedTrainerId(rs.getInt("assigned_trainer_id"));
        Date regDate = rs.getDate("registration_date");
        if (regDate != null) {
            swimmer.setRegistrationDate(regDate.toLocalDate());
        }
        swimmer.setPhoneNumber(rs.getString("phone_number"));
        swimmer.setEmergencyContact(rs.getString("emergency_contact"));
        swimmer.setActive(rs.getInt("active") == 1);
        return swimmer;
    }
}
