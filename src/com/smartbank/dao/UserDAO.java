package com.smartbank.dao;

import com.smartbank.models.User;
import com.smartbank.util.DBConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * UserDAO class handles database operations for User objects.
 * Implements CRUD operations for user management.
 */
public class UserDAO {
    
    /**
     * Creates a new user in the database.
     * @param user the User object to create
     * @return the user ID if successful, -1 otherwise
     */
    public static int createUser(User user) {
        String query = "INSERT INTO users (username, password, email, full_name, phone) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPassword());
            stmt.setString(3, user.getEmail());
            stmt.setString(4, user.getFullName());
            stmt.setString(5, user.getPhone());
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error creating user: " + e.getMessage());
        }
        return -1;
    }

    /**
     * Retrieves a user by username and password (for login).
     * @param username the username to search for
     * @param password the password to verify
     * @return User object if found and password matches, null otherwise
     */
    public static User getUserByUsernameAndPassword(String username, String password) {
        String query = "SELECT * FROM users WHERE username = ? AND password = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setString(1, username);
            stmt.setString(2, password);
            
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return extractUserFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving user: " + e.getMessage());
        }
        return null;
    }

    /**
     * Retrieves a user by user ID.
     * @param userId the user ID
     * @return User object if found, null otherwise
     */
    public static User getUserById(int userId) {
        String query = "SELECT * FROM users WHERE user_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return extractUserFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving user: " + e.getMessage());
        }
        return null;
    }

    /**
     * Checks if a username already exists in the database.
     * @param username the username to check
     * @return true if exists, false otherwise
     */
    public static boolean usernameExists(String username) {
        String query = "SELECT COUNT(*) FROM users WHERE username = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error checking username: " + e.getMessage());
        }
        return false;
    }

    /**
     * Checks if an email already exists in the database.
     * @param email the email to check
     * @return true if exists, false otherwise
     */
    public static boolean emailExists(String email) {
        String query = "SELECT COUNT(*) FROM users WHERE email = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error checking email: " + e.getMessage());
        }
        return false;
    }

    /**
     * Helper method to extract User object from ResultSet.
     * @param rs the ResultSet containing user data
     * @return User object
     * @throws SQLException if column access fails
     */
    private static User extractUserFromResultSet(ResultSet rs) throws SQLException {
        int userId = rs.getInt("user_id");
        String username = rs.getString("username");
        String password = rs.getString("password");
        String email = rs.getString("email");
        String fullName = rs.getString("full_name");
        String phone = rs.getString("phone");
        Timestamp createdAtTs = rs.getTimestamp("created_at");
        Timestamp updatedAtTs = rs.getTimestamp("updated_at");
        
        LocalDateTime createdAt = createdAtTs != null ? 
            createdAtTs.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime() : null;
        LocalDateTime updatedAt = updatedAtTs != null ? 
            updatedAtTs.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime() : null;
        
        return new User(userId, username, password, email, fullName, phone, createdAt, updatedAt);
    }
}
