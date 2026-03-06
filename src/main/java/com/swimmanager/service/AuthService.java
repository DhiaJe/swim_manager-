package com.swimmanager.service;

import com.swimmanager.dao.UserDAO;
import com.swimmanager.model.Role;
import com.swimmanager.model.User;
import at.favre.lib.crypto.bcrypt.BCrypt;

import java.util.Optional;


public class AuthService {
    private final UserDAO userDAO;

    public AuthService() {
        this.userDAO = new UserDAO();
    }

    /**
     * Authenticate a user with username and password.
     * 
     * @param username the username
     * @param password the plain text password
     * @return Optional containing the authenticated user, or empty if
     *         authentication fails
     */
    public Optional<User> authenticate(String email, String password) {
        Optional<User> userOpt = userDAO.findByEmail(email);

        if (userOpt.isPresent()) {
            User user = userOpt.get();

            // Check if user is active
            if (!user.isActive()) {
                System.out.println("User account is deactivated: " + email);
                return Optional.empty();
            }

            // Verify password
            BCrypt.Result result = BCrypt.verifyer().verify(password.toCharArray(), user.getPasswordHash());

            if (result.verified) {
                System.out.println("User authenticated successfully: " + email);
                return Optional.of(user);
            } else {
                System.out.println("Invalid password for user: " + email);
            }
        } else {
            System.out.println("User not found: " + email);
        }

        return Optional.empty();
    }

    /**
     * Register a new user.
     * 
     * @param username the username
     * @param password the plain text password
     * @param email    the email address
     * @param role     the user role
     * @return the created user ID, or -1 if registration fails
     */
    public int register(String username, String password, String email, Role role) {
        // Check if email already exists
        if (userDAO.findByEmail(email).isPresent()) {
            System.out.println("Email already exists: " + email);
            return -1;
        }

        // Hash password
        String passwordHash = BCrypt.withDefaults().hashToString(12, password.toCharArray());

        // Create user
        User user = new User(username, passwordHash, email, role);
        int userId = userDAO.save(user);

        if (userId > 0) {
            System.out.println("User registered successfully: " + username);
        }

        return userId;
    }

    /**
     * Change a user's password.
     * 
     * @param userId      the user ID
     * @param oldPassword the current password
     * @param newPassword the new password
     * @return true if password was changed successfully
     */
    public boolean changePassword(int userId, String oldPassword, String newPassword) {
        Optional<User> userOpt = userDAO.findById(userId);

        if (userOpt.isPresent()) {
            User user = userOpt.get();

            // Verify old password
            BCrypt.Result result = BCrypt.verifyer().verify(oldPassword.toCharArray(), user.getPasswordHash());

            if (result.verified) {
                // Hash new password
                String newPasswordHash = BCrypt.withDefaults().hashToString(12, newPassword.toCharArray());
                return userDAO.updatePassword(userId, newPasswordHash);
            }
        }

        return false;
    }

    /**
     * Reset a user's password (admin function).
     * 
     * @param userId      the user ID
     * @param newPassword the new password
     * @return true if password was reset successfully
     */
    public boolean resetPassword(int userId, String newPassword) {
        String newPasswordHash = BCrypt.withDefaults().hashToString(12, newPassword.toCharArray());
        return userDAO.updatePassword(userId, newPasswordHash);
    }

    /**
     * Hash a password using BCrypt.
     * 
     * @param password the plain text password
     * @return the hashed password
     */
    public String hashPassword(String password) {
        return BCrypt.withDefaults().hashToString(12, password.toCharArray());
    }
}
