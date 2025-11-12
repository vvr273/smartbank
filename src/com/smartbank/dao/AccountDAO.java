package com.smartbank.dao;

import com.smartbank.models.Account;
import com.smartbank.models.Account.AccountType;
import com.smartbank.util.DBConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

/**
 * AccountDAO class handles database operations for Account objects.
 * Implements CRUD operations for account management.
 */
public class AccountDAO {

    /**
     * Creates a new account in the database.
     * @param account the Account object to create
     * @return the account ID if successful, -1 otherwise
     */
    public static int createAccount(Account account) {
        String query = "INSERT INTO accounts (user_id, account_number, account_type, balance, is_active) " +
                       "VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, account.getUserId());
            stmt.setString(2, account.getAccountNumber());
            stmt.setString(3, account.getAccountType().getDisplayName());
            stmt.setBigDecimal(4, account.getBalance());
            stmt.setBoolean(5, account.isActive());
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error creating account: " + e.getMessage());
        }
        return -1;
    }

    /**
     * Retrieves all accounts for a specific user.
     * @param userId the user ID
     * @return List of Account objects
     */
    public static List<Account> getAccountsByUserId(int userId) {
        String query = "SELECT * FROM accounts WHERE user_id = ? AND is_active = TRUE";
        List<Account> accounts = new ArrayList<>();
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                accounts.add(extractAccountFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving accounts: " + e.getMessage());
        }
        return accounts;
    }

    /**
     * Retrieves a specific account by account ID.
     * @param accountId the account ID
     * @return Account object if found, null otherwise
     */
    public static Account getAccountById(int accountId) {
        String query = "SELECT * FROM accounts WHERE account_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, accountId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return extractAccountFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving account: " + e.getMessage());
        }
        return null;
    }

    /**
     * Updates the balance of an account.
     * @param accountId the account ID
     * @param newBalance the new balance
     * @return true if successful, false otherwise
     */
    public static boolean updateBalance(int accountId, BigDecimal newBalance) {
        String query = "UPDATE accounts SET balance = ? WHERE account_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setBigDecimal(1, newBalance);
            stmt.setInt(2, accountId);
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating account balance: " + e.getMessage());
        }
        return false;
    }

    /**
     * Helper method to extract Account object from ResultSet.
     * @param rs the ResultSet containing account data
     * @return Account object
     * @throws SQLException if column access fails
     */
    private static Account extractAccountFromResultSet(ResultSet rs) throws SQLException {
        int accountId = rs.getInt("account_id");
        int userId = rs.getInt("user_id");
        String accountNumber = rs.getString("account_number");
        AccountType accountType = AccountType.valueOf(rs.getString("account_type").replace(" ", "_").toUpperCase());
        BigDecimal balance = rs.getBigDecimal("balance");
        boolean isActive = rs.getBoolean("is_active");
        Timestamp createdAtTs = rs.getTimestamp("created_at");
        Timestamp updatedAtTs = rs.getTimestamp("updated_at");
        
        LocalDateTime createdAt = createdAtTs != null ? 
            createdAtTs.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime() : null;
        LocalDateTime updatedAt = updatedAtTs != null ? 
            updatedAtTs.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime() : null;
        
        return new Account(accountId, userId, accountNumber, accountType, balance, isActive, createdAt, updatedAt);
    }
}
