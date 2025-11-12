package com.smartbank.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Transaction class represents a banking transaction.
 * Records deposit, withdrawal, and transfer operations.
 */
public class Transaction {
    public enum TransactionType {
        DEPOSIT("Deposit"),
        WITHDRAWAL("Withdrawal"),
        TRANSFER("Transfer");

        private final String displayName;

        TransactionType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    private int transactionId;
    private int accountId;
    private TransactionType transactionType;
    private BigDecimal amount;
    private Integer recipientAccountId; // Nullable for non-transfer transactions
    private String description;
    private LocalDateTime transactionDate;

    // Constructor for new transactions (without transactionId)
    public Transaction(int accountId, TransactionType transactionType, BigDecimal amount, 
                       Integer recipientAccountId, String description) {
        this.accountId = accountId;
        this.transactionType = transactionType;
        this.amount = amount;
        this.recipientAccountId = recipientAccountId;
        this.description = description;
    }

    // Constructor for retrieving existing transactions from database
    public Transaction(int transactionId, int accountId, TransactionType transactionType, 
                       BigDecimal amount, Integer recipientAccountId, String description, 
                       LocalDateTime transactionDate) {
        this.transactionId = transactionId;
        this.accountId = accountId;
        this.transactionType = transactionType;
        this.amount = amount;
        this.recipientAccountId = recipientAccountId;
        this.description = description;
        this.transactionDate = transactionDate;
    }

    // Getters and Setters
    public int getTransactionId() { return transactionId; }
    public void setTransactionId(int transactionId) { this.transactionId = transactionId; }

    public int getAccountId() { return accountId; }
    public void setAccountId(int accountId) { this.accountId = accountId; }

    public TransactionType getTransactionType() { return transactionType; }
    public void setTransactionType(TransactionType transactionType) { this.transactionType = transactionType; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public Integer getRecipientAccountId() { return recipientAccountId; }
    public void setRecipientAccountId(Integer recipientAccountId) { this.recipientAccountId = recipientAccountId; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDateTime getTransactionDate() { return transactionDate; }
    public void setTransactionDate(LocalDateTime transactionDate) { this.transactionDate = transactionDate; }

    @Override
    public String toString() {
        return "Transaction{" +
                "transactionId=" + transactionId +
                ", transactionType=" + transactionType.getDisplayName() +
                ", amount=" + amount +
                ", transactionDate=" + transactionDate +
                ", description='" + description + '\'' +
                '}';
    }
}
