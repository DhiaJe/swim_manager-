package com.swimmanager.dao;

import com.swimmanager.model.Competition;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


public class CompetitionDAO {
    private final DatabaseManager dbManager;

    public CompetitionDAO() {
        this.dbManager = DatabaseManager.getInstance();
    }

    public Optional<Competition> findById(int id) {
        String sql = "SELECT * FROM competitions WHERE id = ?";
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                Competition comp = mapResultSetToCompetition(rs);
                loadRegisteredSwimmers(comp);
                return Optional.of(comp);
            }
        } catch (SQLException e) {
            System.err.println("Error finding competition by id: " + e.getMessage());
        }
        return Optional.empty();
    }

    public List<Competition> findAll() {
        List<Competition> competitions = new ArrayList<>();
        String sql = "SELECT * FROM competitions ORDER BY date DESC";
        try (Statement stmt = dbManager.getConnection().createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Competition comp = mapResultSetToCompetition(rs);
                loadRegisteredSwimmers(comp);
                competitions.add(comp);
            }
        } catch (SQLException e) {
            System.err.println("Error finding all competitions: " + e.getMessage());
        }
        return competitions;
    }

    public List<Competition> findUpcoming() {
        List<Competition> competitions = new ArrayList<>();
        String sql = "SELECT * FROM competitions WHERE date >= ? AND status = 'UPCOMING' ORDER BY date ASC";
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, LocalDate.now().toString());
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Competition comp = mapResultSetToCompetition(rs);
                loadRegisteredSwimmers(comp);
                competitions.add(comp);
            }
        } catch (SQLException e) {
            System.err.println("Error finding upcoming competitions: " + e.getMessage());
        }
        return competitions;
    }

    public List<Competition> findByStatus(String status) {
        List<Competition> competitions = new ArrayList<>();
        String sql = "SELECT * FROM competitions WHERE status = ? ORDER BY date DESC";
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, status);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Competition comp = mapResultSetToCompetition(rs);
                loadRegisteredSwimmers(comp);
                competitions.add(comp);
            }
        } catch (SQLException e) {
            System.err.println("Error finding competitions by status: " + e.getMessage());
        }
        return competitions;
    }

    public List<Competition> findBySwimmer(int swimmerId) {
        List<Competition> competitions = new ArrayList<>();
        String sql = """
                SELECT c.* FROM competitions c
                INNER JOIN competition_registrations cr ON c.id = cr.competition_id
                WHERE cr.swimmer_id = ?
                ORDER BY c.date DESC
                """;
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(sql)) {
            pstmt.setInt(1, swimmerId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Competition comp = mapResultSetToCompetition(rs);
                loadRegisteredSwimmers(comp);
                competitions.add(comp);
            }
        } catch (SQLException e) {
            System.err.println("Error finding competitions by swimmer: " + e.getMessage());
        }
        return competitions;
    }

    public int save(Competition competition) {
        String sql = """
                INSERT INTO competitions (name, location, date, registration_deadline,
                    event_types, status, description, max_participants)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(sql,
                Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, competition.getName());
            pstmt.setString(2, competition.getLocation());
            pstmt.setString(3, competition.getDate() != null ? competition.getDate().toString() : null);
            pstmt.setString(4,
                    competition.getRegistrationDeadline() != null ? competition.getRegistrationDeadline().toString()
                            : null);
            pstmt.setString(5, competition.getEventTypes());
            pstmt.setString(6, competition.getStatus());
            pstmt.setString(7, competition.getDescription());
            pstmt.setInt(8, competition.getMaxParticipants());
            pstmt.executeUpdate();

            ResultSet keys = pstmt.getGeneratedKeys();
            if (keys.next()) {
                return keys.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error saving competition: " + e.getMessage());
        }
        return -1;
    }

    public boolean update(Competition competition) {
        String sql = """
                UPDATE competitions SET name = ?, location = ?, date = ?, registration_deadline = ?,
                    event_types = ?, status = ?, description = ?, max_participants = ?
                WHERE id = ?
                """;
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, competition.getName());
            pstmt.setString(2, competition.getLocation());
            pstmt.setString(3, competition.getDate() != null ? competition.getDate().toString() : null);
            pstmt.setString(4,
                    competition.getRegistrationDeadline() != null ? competition.getRegistrationDeadline().toString()
                            : null);
            pstmt.setString(5, competition.getEventTypes());
            pstmt.setString(6, competition.getStatus());
            pstmt.setString(7, competition.getDescription());
            pstmt.setInt(8, competition.getMaxParticipants());
            pstmt.setInt(9, competition.getId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating competition: " + e.getMessage());
        }
        return false;
    }

    public boolean delete(int id) {
        // First delete registrations
        String deleteRegs = "DELETE FROM competition_registrations WHERE competition_id = ?";
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(deleteRegs)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error deleting competition registrations: " + e.getMessage());
        }

        String sql = "DELETE FROM competitions WHERE id = ?";
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting competition: " + e.getMessage());
        }
        return false;
    }

    public boolean registerSwimmer(int competitionId, int swimmerId) {
        String sql = "INSERT IGNORE INTO competition_registrations (competition_id, swimmer_id) VALUES (?, ?)";
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(sql)) {
            pstmt.setInt(1, competitionId);
            pstmt.setInt(2, swimmerId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error registering swimmer: " + e.getMessage());
        }
        return false;
    }

    public boolean unregisterSwimmer(int competitionId, int swimmerId) {
        String sql = "DELETE FROM competition_registrations WHERE competition_id = ? AND swimmer_id = ?";
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(sql)) {
            pstmt.setInt(1, competitionId);
            pstmt.setInt(2, swimmerId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error unregistering swimmer: " + e.getMessage());
        }
        return false;
    }

    public int count() {
        String sql = "SELECT COUNT(*) FROM competitions";
        try (Statement stmt = dbManager.getConnection().createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error counting competitions: " + e.getMessage());
        }
        return 0;
    }

    public int countUpcoming() {
        String sql = "SELECT COUNT(*) FROM competitions WHERE date >= ? AND status = 'UPCOMING'";
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, LocalDate.now().toString());
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error counting upcoming competitions: " + e.getMessage());
        }
        return 0;
    }

    private void loadRegisteredSwimmers(Competition competition) {
        String sql = "SELECT swimmer_id FROM competition_registrations WHERE competition_id = ?";
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(sql)) {
            pstmt.setInt(1, competition.getId());
            ResultSet rs = pstmt.executeQuery();
            List<Integer> swimmerIds = new ArrayList<>();
            while (rs.next()) {
                swimmerIds.add(rs.getInt("swimmer_id"));
            }
            competition.setRegisteredSwimmerIds(swimmerIds);
        } catch (SQLException e) {
            System.err.println("Error loading registered swimmers: " + e.getMessage());
        }
    }

    private Competition mapResultSetToCompetition(ResultSet rs) throws SQLException {
        Competition competition = new Competition();
        competition.setId(rs.getInt("id"));
        competition.setName(rs.getString("name"));
        competition.setLocation(rs.getString("location"));
        Date date = rs.getDate("date");
        if (date != null) {
            competition.setDate(date.toLocalDate());
        }
        Date deadline = rs.getDate("registration_deadline");
        if (deadline != null) {
            competition.setRegistrationDeadline(deadline.toLocalDate());
        }
        competition.setEventTypes(rs.getString("event_types"));
        competition.setStatus(rs.getString("status"));
        competition.setDescription(rs.getString("description"));
        competition.setMaxParticipants(rs.getInt("max_participants"));
        return competition;
    }
}
