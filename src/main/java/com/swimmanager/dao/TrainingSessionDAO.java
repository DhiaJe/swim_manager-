package com.swimmanager.dao;

import com.swimmanager.model.TrainingSession;

import java.sql.*;
import java.time.DayOfWeek;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


public class TrainingSessionDAO {
    private final DatabaseManager dbManager;

    public TrainingSessionDAO() {
        this.dbManager = DatabaseManager.getInstance();
    }

    public Optional<TrainingSession> findById(int id) {
        String sql = "SELECT * FROM training_sessions WHERE id = ?";
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                TrainingSession session = mapResultSetToSession(rs);
                loadEnrolledSwimmers(session);
                return Optional.of(session);
            }
        } catch (SQLException e) {
            System.err.println("Error finding session by id: " + e.getMessage());
        }
        return Optional.empty();
    }

    public List<TrainingSession> findAll() {
        List<TrainingSession> sessions = new ArrayList<>();
        String sql = "SELECT * FROM training_sessions WHERE active = 1 ORDER BY day_of_week, start_time";
        try (Statement stmt = dbManager.getConnection().createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                TrainingSession session = mapResultSetToSession(rs);
                loadEnrolledSwimmers(session);
                sessions.add(session);
            }
        } catch (SQLException e) {
            System.err.println("Error finding all sessions: " + e.getMessage());
        }
        return sessions;
    }

    public List<TrainingSession> findByTrainer(int trainerId) {
        List<TrainingSession> sessions = new ArrayList<>();
        String sql = "SELECT * FROM training_sessions WHERE trainer_id = ? AND active = 1 ORDER BY day_of_week, start_time";
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(sql)) {
            pstmt.setInt(1, trainerId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                TrainingSession session = mapResultSetToSession(rs);
                loadEnrolledSwimmers(session);
                sessions.add(session);
            }
        } catch (SQLException e) {
            System.err.println("Error finding sessions by trainer: " + e.getMessage());
        }
        return sessions;
    }

    public List<TrainingSession> findBySwimmer(int swimmerId) {
        List<TrainingSession> sessions = new ArrayList<>();
        String sql = """
                SELECT ts.* FROM training_sessions ts
                INNER JOIN session_enrollments se ON ts.id = se.session_id
                WHERE se.swimmer_id = ? AND ts.active = 1
                ORDER BY ts.day_of_week, ts.start_time
                """;
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(sql)) {
            pstmt.setInt(1, swimmerId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                TrainingSession session = mapResultSetToSession(rs);
                loadEnrolledSwimmers(session);
                sessions.add(session);
            }
        } catch (SQLException e) {
            System.err.println("Error finding sessions by swimmer: " + e.getMessage());
        }
        return sessions;
    }

    public List<TrainingSession> findByDay(DayOfWeek day) {
        List<TrainingSession> sessions = new ArrayList<>();
        String sql = "SELECT * FROM training_sessions WHERE day_of_week = ? AND active = 1 ORDER BY start_time";
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, day.name());
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                TrainingSession session = mapResultSetToSession(rs);
                loadEnrolledSwimmers(session);
                sessions.add(session);
            }
        } catch (SQLException e) {
            System.err.println("Error finding sessions by day: " + e.getMessage());
        }
        return sessions;
    }

    public int save(TrainingSession session) {
        String sql = """
                INSERT INTO training_sessions (trainer_id, title, description, day_of_week,
                    start_time, end_time, location, session_type, max_capacity, active)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(sql,
                Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, session.getTrainerId());
            pstmt.setString(2, session.getTitle());
            pstmt.setString(3, session.getDescription());
            pstmt.setString(4, session.getDayOfWeek() != null ? session.getDayOfWeek().name() : null);
            pstmt.setString(5, session.getStartTime() != null ? session.getStartTime().toString() : null);
            pstmt.setString(6, session.getEndTime() != null ? session.getEndTime().toString() : null);
            pstmt.setString(7, session.getLocation());
            pstmt.setString(8, session.getSessionType());
            pstmt.setInt(9, session.getMaxCapacity());
            pstmt.setInt(10, session.isActive() ? 1 : 0);
            pstmt.executeUpdate();

            ResultSet keys = pstmt.getGeneratedKeys();
            if (keys.next()) {
                return keys.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error saving session: " + e.getMessage());
        }
        return -1;
    }

    public boolean update(TrainingSession session) {
        String sql = """
                UPDATE training_sessions SET trainer_id = ?, title = ?, description = ?,
                    day_of_week = ?, start_time = ?, end_time = ?, location = ?,
                    session_type = ?, max_capacity = ?, active = ?
                WHERE id = ?
                """;
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(sql)) {
            pstmt.setInt(1, session.getTrainerId());
            pstmt.setString(2, session.getTitle());
            pstmt.setString(3, session.getDescription());
            pstmt.setString(4, session.getDayOfWeek() != null ? session.getDayOfWeek().name() : null);
            pstmt.setString(5, session.getStartTime() != null ? session.getStartTime().toString() : null);
            pstmt.setString(6, session.getEndTime() != null ? session.getEndTime().toString() : null);
            pstmt.setString(7, session.getLocation());
            pstmt.setString(8, session.getSessionType());
            pstmt.setInt(9, session.getMaxCapacity());
            pstmt.setInt(10, session.isActive() ? 1 : 0);
            pstmt.setInt(11, session.getId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating session: " + e.getMessage());
        }
        return false;
    }

    public boolean delete(int id) {
        // First delete enrollments
        String deleteEnrollments = "DELETE FROM session_enrollments WHERE session_id = ?";
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(deleteEnrollments)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error deleting session enrollments: " + e.getMessage());
        }

        String sql = "UPDATE training_sessions SET active = 0 WHERE id = ?";
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting session: " + e.getMessage());
        }
        return false;
    }

    public boolean enrollSwimmer(int sessionId, int swimmerId) {
        String sql = "INSERT IGNORE INTO session_enrollments (session_id, swimmer_id) VALUES (?, ?)";
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(sql)) {
            pstmt.setInt(1, sessionId);
            pstmt.setInt(2, swimmerId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error enrolling swimmer: " + e.getMessage());
        }
        return false;
    }

    public boolean unenrollSwimmer(int sessionId, int swimmerId) {
        String sql = "DELETE FROM session_enrollments WHERE session_id = ? AND swimmer_id = ?";
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(sql)) {
            pstmt.setInt(1, sessionId);
            pstmt.setInt(2, swimmerId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error unenrolling swimmer: " + e.getMessage());
        }
        return false;
    }

    public int count() {
        String sql = "SELECT COUNT(*) FROM training_sessions WHERE active = 1";
        try (Statement stmt = dbManager.getConnection().createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error counting sessions: " + e.getMessage());
        }
        return 0;
    }

    public List<Integer> loadEnrolledSwimmersIds(int sessionId) {
        String sql = "SELECT swimmer_id FROM session_enrollments WHERE session_id = ?";
        List<Integer> swimmerIds = new ArrayList<>();
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(sql)) {
            pstmt.setInt(1, sessionId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                swimmerIds.add(rs.getInt("swimmer_id"));
            }
        } catch (SQLException e) {
            System.err.println("Error loading enrolled swimmers ids: " + e.getMessage());
        }
        return swimmerIds;
    }

    private void loadEnrolledSwimmers(TrainingSession session) {
        String sql = "SELECT swimmer_id FROM session_enrollments WHERE session_id = ?";
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(sql)) {
            pstmt.setInt(1, session.getId());
            ResultSet rs = pstmt.executeQuery();
            List<Integer> swimmerIds = new ArrayList<>();
            while (rs.next()) {
                swimmerIds.add(rs.getInt("swimmer_id"));
            }
            session.setSwimmerIds(swimmerIds);
        } catch (SQLException e) {
            System.err.println("Error loading enrolled swimmers: " + e.getMessage());
        }
    }

    private TrainingSession mapResultSetToSession(ResultSet rs) throws SQLException {
        TrainingSession session = new TrainingSession();
        session.setId(rs.getInt("id"));
        session.setTrainerId(rs.getInt("trainer_id"));
        session.setTitle(rs.getString("title"));
        session.setDescription(rs.getString("description"));
        String dayOfWeek = rs.getString("day_of_week");
        if (dayOfWeek != null && !dayOfWeek.isEmpty()) {
            session.setDayOfWeek(DayOfWeek.valueOf(dayOfWeek));
        }
        Time startTime = rs.getTime("start_time");
        if (startTime != null) {
            session.setStartTime(startTime.toLocalTime());
        }
        Time endTime = rs.getTime("end_time");
        if (endTime != null) {
            session.setEndTime(endTime.toLocalTime());
        }
        session.setLocation(rs.getString("location"));
        session.setSessionType(rs.getString("session_type"));
        session.setMaxCapacity(rs.getInt("max_capacity"));
        session.setActive(rs.getInt("active") == 1);
        return session;
    }
}
