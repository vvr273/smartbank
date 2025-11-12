package com.smartbank.dao;

import com.smartbank.models.Transaction;
import com.smartbank.models.Transaction.TransactionType;
import com.smartbank.util.DBConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

/**
 * TransactionDAO class handles database operations for Transaction objects.
 * Implements CRUD operations for transaction management and history retrieval.
 */
public class TransactionDAO {

    /**
     * Creates a new transaction record in the database.
     * @param transaction the Transaction object to create
     * @return true if successful, false otherwise
     */
    public static boolean createTransaction(Transaction transaction) {
        String query = "INSERT INTO transactions (account_id, transaction_type, amount, recipient_account_id, description) " +
                       "VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, transaction.getAccountId());
            stmt.setString(2, transaction.getTransactionType().getDisplayName());
            stmt.setBigDecimal(3, transaction.getAmount());
            
            if (transaction.getRecipientAccountId() != null) {
                stmt.setInt(4, transaction.getRecipientAccountId());
            } else {
                stmt.setNull(4, Types.INTEGER);
            }
            
            stmt.setString(5, transaction.getDescription());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error creating transaction: " + e.getMessage());
        }
        return false;
    }

    /**
     * Retrieves all transactions for a specific account.
     * @param accountId the account ID
     * @return List of Transaction objects
     */
    public static List<Transaction> getTransactionsByAccountId(int accountId) {
        String query = "SELECT * FROM transactions WHERE account_id = ? ORDER BY transaction_date DESC";
        List<Transaction> transactions = new ArrayList<>();
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, accountId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                transactions.add(extractTransactionFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving transactions: " + e.getMessage());
        }
        return transactions;
    }

    /**
     * Retrieves a specific transaction by transaction ID.
     * @param transactionId the transaction ID
     * @return Transaction object if found, null otherwise
     */
    public static Transaction getTransactionById(int transactionId) {
        String query = "SELECT * FROM transactions WHERE transaction_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, transactionId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return extractTransactionFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving transaction: " + e.getMessage());
        }
        return null;
    }

    /**
     * Helper method to extract Transaction object from ResultSet.
     * @param rs the ResultSet containing transaction data
     * @return Transaction object
     * @throws SQLException if column access fails
     */
    private static Transaction extractTransactionFromResultSet(ResultSet rs) throws SQLException {
        int transactionId = rs.getInt("transaction_id");
        int accountId = rs.getInt("account_id");
        TransactionType transactionType = TransactionType.valueOf(rs.getString("transaction_type").toUpperCase());
        BigDecimal amount = rs.getBigDecimal("amount");
        Integer recipientAccountId = rs.getObject("recipient_account_id", Integer.class);
        String description = rs.getString("description");
        Timestamp transactionDateTs = rs.getTimestamp("transaction_date");
        
        LocalDateTime transactionDate = transactionDateTs != null ? 
            transactionDateTs.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime() : null;
        
        return new Transaction(transactionId, accountId, transactionType, amount, 
                               recipientAccountId, description, transactionDate);
    }
}
