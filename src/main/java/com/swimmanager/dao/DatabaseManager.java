package com.swimmanager.dao;

import com.swimmanager.model.Role;
import at.favre.lib.crypto.bcrypt.BCrypt;

import java.sql.*;

public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:swim_management.db";
    private static final String DB_USER = ""; // Not used for SQLite
    private static final String DB_PASS = ""; // Not used for SQLite
    private static DatabaseManager instance;
    private Connection connection;

    private DatabaseManager() {
        connect();
        initializeSchema();
        seedDefaultData();
    }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    private void connect() {
        try {
            Class.forName("org.sqlite.JDBC");
            connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
            System.out.println("Database connected successfully.");
        } catch (ClassNotFoundException e) {
            System.err.println("SQLite JDBC driver not found: " + e.getMessage());
            throw new RuntimeException("SQLite JDBC driver missing", e);
        } catch (SQLException e) {
            System.err.println("Failed to connect to database: " + e.getMessage());
            throw new RuntimeException("Database connection failed", e);
        }
    }

    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connect();
            }
        } catch (SQLException e) {
            connect();
        }
        return connection;
    }

    private void initializeSchema() {
        String[] createTableStatements = {
                // Users table
                """
                        CREATE TABLE IF NOT EXISTS users (
                            id INTEGER PRIMARY KEY AUTOINCREMENT,
                            username VARCHAR(255) UNIQUE NOT NULL,
                            password_hash VARCHAR(255) NOT NULL,
                            email VARCHAR(255),
                            role VARCHAR(50) NOT NULL,
                            active INTEGER DEFAULT 1,
                            created_at DATETIME DEFAULT CURRENT_TIMESTAMP
                        )
                        """,

                // Trainers table
                """
                        CREATE TABLE IF NOT EXISTS trainers (
                            id INTEGER PRIMARY KEY AUTOINCREMENT,
                            user_id INTEGER,
                            first_name VARCHAR(255) NOT NULL,
                            last_name VARCHAR(255) NOT NULL,
                            specialization VARCHAR(255),
                            phone_number VARCHAR(50),
                            email VARCHAR(255),
                            hire_date DATE,
                            certification VARCHAR(255),
                            active INTEGER DEFAULT 1,
                            FOREIGN KEY (user_id) REFERENCES users(id)
                        )
                        """,

                // Swimmers table
                """
                        CREATE TABLE IF NOT EXISTS swimmers (
                            id INTEGER PRIMARY KEY AUTOINCREMENT,
                            user_id INTEGER,
                            first_name VARCHAR(255) NOT NULL,
                            last_name VARCHAR(255) NOT NULL,
                            date_of_birth DATE,
                            gender VARCHAR(50),
                            category VARCHAR(50),
                            specialization VARCHAR(255),
                            assigned_trainer_id INTEGER,
                            registration_date DATE,
                            phone_number VARCHAR(50),
                            emergency_contact VARCHAR(255),
                            active INTEGER DEFAULT 1,
                            FOREIGN KEY (user_id) REFERENCES users(id),
                            FOREIGN KEY (assigned_trainer_id) REFERENCES trainers(id)
                        )
                        """,

                // Competitions table
                """
                        CREATE TABLE IF NOT EXISTS competitions (
                            id INTEGER PRIMARY KEY AUTOINCREMENT,
                            name VARCHAR(255) NOT NULL,
                            location VARCHAR(255),
                            date DATE,
                            registration_deadline DATE,
                            event_types TEXT,
                            status VARCHAR(50) DEFAULT 'UPCOMING',
                            description TEXT,
                            max_participants INTEGER
                        )
                        """,

                // Competition registrations (many-to-many)
                """
                        CREATE TABLE IF NOT EXISTS competition_registrations (
                            competition_id INTEGER,
                            swimmer_id INTEGER,
                            registration_date DATETIME DEFAULT CURRENT_TIMESTAMP,
                            PRIMARY KEY (competition_id, swimmer_id),
                            FOREIGN KEY (competition_id) REFERENCES competitions(id),
                            FOREIGN KEY (swimmer_id) REFERENCES swimmers(id)
                        )
                        """,

                // Training sessions table
                """
                        CREATE TABLE IF NOT EXISTS training_sessions (
                            id INTEGER PRIMARY KEY AUTOINCREMENT,
                            trainer_id INTEGER,
                            title VARCHAR(255) NOT NULL,
                            description TEXT,
                            day_of_week VARCHAR(20),
                            start_time TIME,
                            end_time TIME,
                            location VARCHAR(255),
                            session_type VARCHAR(50),
                            max_capacity INTEGER,
                            active INTEGER DEFAULT 1,
                            FOREIGN KEY (trainer_id) REFERENCES trainers(id)
                        )
                        """,

                // Session enrollments (many-to-many)
                """
                        CREATE TABLE IF NOT EXISTS session_enrollments (
                            session_id INTEGER,
                            swimmer_id INTEGER,
                            enrolled_date DATETIME DEFAULT CURRENT_TIMESTAMP,
                            PRIMARY KEY (session_id, swimmer_id),
                            FOREIGN KEY (session_id) REFERENCES training_sessions(id),
                            FOREIGN KEY (swimmer_id) REFERENCES swimmers(id)
                        )
                        """
        };

        try (Statement stmt = connection.createStatement()) {
            for (String sql : createTableStatements) {
                stmt.execute(sql);
            }
            System.out.println("Database schema initialized.");
        } catch (SQLException e) {
            System.err.println("Failed to initialize schema: " + e.getMessage());
            throw new RuntimeException("Schema initialization failed", e);
        }
    }

    private void seedDefaultData() {
        try {
            // Hash passwords
            String adminHash = BCrypt.withDefaults().hashToString(12, "admin123".toCharArray());
            String trainerHash = BCrypt.withDefaults().hashToString(12, "trainer123".toCharArray());
            String swimmerHash = BCrypt.withDefaults().hashToString(12, "swimmer123".toCharArray());

            // 1. Ensure Admin exists
            if (!userExists("admin")) {
                String insertAdmin = "INSERT INTO users (username, password_hash, email, role) VALUES (?, ?, ?, ?)";
                try (PreparedStatement pstmt = connection.prepareStatement(insertAdmin)) {
                    pstmt.setString(1, "admin");
                    pstmt.setString(2, adminHash);
                    pstmt.setString(3, "admin@swimclub.com");
                    pstmt.setString(4, Role.ADMIN.name());
                    pstmt.executeUpdate();
                }
            }

            // 2. Ensure Sample Trainer exists
            if (!userExists("coach_john")) {
                String insertTrainerUser = "INSERT INTO users (username, password_hash, email, role) VALUES (?, ?, ?, ?)";
                try (PreparedStatement pstmt = connection.prepareStatement(insertTrainerUser,
                        Statement.RETURN_GENERATED_KEYS)) {
                    pstmt.setString(1, "coach_john");
                    pstmt.setString(2, trainerHash);
                    pstmt.setString(3, "john@swimclub.com");
                    pstmt.setString(4, Role.TRAINER.name());
                    pstmt.executeUpdate();

                    ResultSet keys = pstmt.getGeneratedKeys();
                    if (keys.next()) {
                        int userId = keys.getInt(1);
                        String insertTrainer = "INSERT INTO trainers (user_id, first_name, last_name, specialization, phone_number, email) VALUES (?, ?, ?, ?, ?, ?)";
                        try (PreparedStatement ts = connection.prepareStatement(insertTrainer)) {
                            ts.setInt(1, userId);
                            ts.setString(2, "John");
                            ts.setString(3, "Smith");
                            ts.setString(4, "Freestyle");
                            ts.setString(5, "+1234567890");
                            ts.setString(6, "john@swimclub.com");
                            ts.executeUpdate();
                        }
                    }
                }
            }

            // 3. Ensure Sample Swimmer exists
            if (!userExists("swimmer_mike")) {
                String insertSwimmerUser = "INSERT INTO users (username, password_hash, email, role) VALUES (?, ?, ?, ?)";
                try (PreparedStatement pstmt = connection.prepareStatement(insertSwimmerUser,
                        Statement.RETURN_GENERATED_KEYS)) {
                    pstmt.setString(1, "swimmer_mike");
                    pstmt.setString(2, swimmerHash);
                    pstmt.setString(3, "mike@example.com");
                    pstmt.setString(4, Role.SWIMMER.name());
                    pstmt.executeUpdate();

                    ResultSet keys = pstmt.getGeneratedKeys();
                    if (keys.next()) {
                        int userId = keys.getInt(1);
                        // Find a trainer to assign to (optional but good for demo)
                        int trainerId = 0;
                        try (Statement st = connection.createStatement();
                                ResultSet trs = st.executeQuery("SELECT id FROM trainers LIMIT 1")) {
                            if (trs.next())
                                trainerId = trs.getInt(1);
                        }

                        String insertSwimmer = "INSERT INTO swimmers (user_id, first_name, last_name, date_of_birth, gender, category, specialization, assigned_trainer_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
                        try (PreparedStatement ss = connection.prepareStatement(insertSwimmer)) {
                            ss.setInt(1, userId);
                            ss.setString(2, "Mike");
                            ss.setString(3, "Johnson");
                            ss.setString(4, "2005-06-15");
                            ss.setString(5, "Male");
                            ss.setString(6, "Junior");
                            ss.setString(7, "Freestyle");
                            if (trainerId > 0)
                                ss.setInt(8, trainerId);
                            else
                                ss.setNull(8, Types.INTEGER);
                            ss.executeUpdate();
                        }
                    }
                }
            }

            System.out.println("Default data seeding check complete.");
        } catch (SQLException e) {
            System.err.println("Failed to seed data: " + e.getMessage());
        }
    }

    private boolean userExists(String username) {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.err.println("Failed to close connection: " + e.getMessage());
        }
    }
}
