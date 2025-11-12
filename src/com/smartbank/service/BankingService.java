package com.smartbank.service;

import com.smartbank.dao.AccountDAO;
import com.smartbank.dao.TransactionDAO;
import com.smartbank.dao.UserDAO;
import com.smartbank.models.Account;
import com.smartbank.models.Account.AccountType;
import com.smartbank.models.Transaction;
import com.smartbank.models.Transaction.TransactionType;
import com.smartbank.models.User;
import com.smartbank.util.InputValidator;

import java.math.BigDecimal;
import java.util.List;
import java.util.Random;

/**
 * BankingService class provides business logic for banking operations.
 * Handles user registration, account management, and transaction processing.
 */
public class BankingService {
    private User currentUser;

    public BankingService() {
        this.currentUser = null;
    }

    /**
     * Registers a new user with validation.
     * @return true if registration successful, false otherwise
     */
    public boolean registerUser(String username, String password, String email, String fullName, String phone) {
        // Validate all inputs
        if (!InputValidator.isValidUsername(username)) {
            System.out.println("Invalid username format. Use 4-20 alphanumeric characters and underscores.");
            return false;
        }
        if (!InputValidator.isNotEmpty(password) || password.length() < 6) {
            System.out.println("Password must be at least 6 characters long.");
            return false;
        }
        if (!InputValidator.isValidEmail(email)) {
            System.out.println("Invalid email format.");
            return false;
        }
        if (!InputValidator.isNotEmpty(fullName)) {
            System.out.println("Full name cannot be empty.");
            return false;
        }
        if (!InputValidator.isValidPhone(phone)) {
            System.out.println("Invalid phone format. Use 10-15 digits.");
            return false;
        }

        // Check if username or email already exists
        if (UserDAO.usernameExists(username)) {
            System.out.println("Username already exists. Please choose another.");
            return false;
        }
        if (UserDAO.emailExists(email)) {
            System.out.println("Email already registered. Please use another.");
            return false;
        }

        // Create user
        User newUser = new User(username, password, email, fullName, phone);
        int userId = UserDAO.createUser(newUser);

        if (userId > 0) {
            System.out.println("Registration successful! Your user ID: " + userId);
            return true;
        } else {
            System.out.println("Registration failed. Please try again.");
            return false;
        }
    }

    /**
     * Authenticates a user with username and password.
     * @return true if login successful, false otherwise
     */
    public boolean login(String username, String password) {
        if (!InputValidator.isNotEmpty(username) || !InputValidator.isNotEmpty(password)) {
            System.out.println("Username and password cannot be empty.");
            return false;
        }

        User user = UserDAO.getUserByUsernameAndPassword(username, password);

        if (user != null) {
            this.currentUser = user;
            System.out.println("Login successful! Welcome, " + user.getFullName() + "!");
            return true;
        } else {
            System.out.println("Invalid username or password.");
            return false;
        }
    }

    /**
     * Logs out the current user.
     */
    public void logout() {
        if (currentUser != null) {
            System.out.println("You have been logged out. Goodbye!");
            this.currentUser = null;
        }
    }

    /**
     * Checks if a user is currently logged in.
     * @return true if logged in, false otherwise
     */
    public boolean isLoggedIn() {
        return currentUser != null;
    }

    /**
     * Gets the currently logged-in user.
     * @return User object or null if not logged in
     */
    public User getCurrentUser() {
        return currentUser;
    }

    /**
     * Creates a new account for the current user.
     */
    public boolean createAccount(String accountType) {
        if (!isLoggedIn()) {
            System.out.println("Please login first.");
            return false;
        }

        AccountType type;
        try {
            type = AccountType.valueOf(accountType.toUpperCase().replace(" ", "_"));
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid account type. Choose: Savings, Checking, Money Market");
            return false;
        }

        String accountNumber = generateAccountNumber();
        Account newAccount = new Account(currentUser.getUserId(), accountNumber, type, BigDecimal.ZERO);
        int accountId = AccountDAO.createAccount(newAccount);

        if (accountId > 0) {
            System.out.println("Account created successfully!");
            System.out.println("Account Number: " + accountNumber);
            System.out.println("Account Type: " + type.getDisplayName());
            return true;
        } else {
            System.out.println("Failed to create account. Please try again.");
            return false;
        }
    }

    /**
     * Retrieves all accounts for the current user.
     * @return List of Account objects
     */
    public List<Account> getUserAccounts() {
        if (!isLoggedIn()) {
            System.out.println("Please login first.");
            return List.of();
        }
        return AccountDAO.getAccountsByUserId(currentUser.getUserId());
    }

    /**
     * Performs a deposit operation.
     */
    public boolean deposit(int accountId, BigDecimal amount) {
        if (!isLoggedIn()) {
            System.out.println("Please login first.");
            return false;
        }

        if (!InputValidator.isValidAmount(amount)) {
            System.out.println("Invalid amount. Enter a positive number.");
            return false;
        }

        Account account = AccountDAO.getAccountById(accountId);
        if (account == null || account.getUserId() != currentUser.getUserId()) {
            System.out.println("Account not found or you don't have permission.");
            return false;
        }

        BigDecimal newBalance = account.getBalance().add(amount);
        if (AccountDAO.updateBalance(accountId, newBalance)) {
            Transaction transaction = new Transaction(accountId, TransactionType.DEPOSIT, amount, null, 
                                                      "Deposit of " + amount);
            if (TransactionDAO.createTransaction(transaction)) {
                System.out.println("Deposit successful!");
                System.out.println("Amount: " + amount);
                System.out.println("New Balance: " + newBalance);
                return true;
            }
        }
        System.out.println("Deposit failed. Please try again.");
        return false;
    }

    /**
     * Performs a withdrawal operation.
     */
    public boolean withdraw(int accountId, BigDecimal amount) {
        if (!isLoggedIn()) {
            System.out.println("Please login first.");
            return false;
        }

        if (!InputValidator.isValidAmount(amount)) {
            System.out.println("Invalid amount. Enter a positive number.");
            return false;
        }

        Account account = AccountDAO.getAccountById(accountId);
        if (account == null || account.getUserId() != currentUser.getUserId()) {
            System.out.println("Account not found or you don't have permission.");
            return false;
        }

        // Check for sufficient balance
        if (account.getBalance().compareTo(amount) < 0) {
            System.out.println("Insufficient balance. Current balance: " + account.getBalance());
            return false;
        }

        BigDecimal newBalance = account.getBalance().subtract(amount);
        if (AccountDAO.updateBalance(accountId, newBalance)) {
            Transaction transaction = new Transaction(accountId, TransactionType.WITHDRAWAL, amount, null, 
                                                      "Withdrawal of " + amount);
            if (TransactionDAO.createTransaction(transaction)) {
                System.out.println("Withdrawal successful!");
                System.out.println("Amount: " + amount);
                System.out.println("New Balance: " + newBalance);
                return true;
            }
        }
        System.out.println("Withdrawal failed. Please try again.");
        return false;
    }

    /**
     * Performs a transfer between two accounts.
     */
    public boolean transfer(int fromAccountId, int toAccountId, BigDecimal amount) {
        if (!isLoggedIn()) {
            System.out.println("Please login first.");
            return false;
        }

        if (!InputValidator.isValidAmount(amount)) {
            System.out.println("Invalid amount. Enter a positive number.");
            return false;
        }

        Account fromAccount = AccountDAO.getAccountById(fromAccountId);
        if (fromAccount == null || fromAccount.getUserId() != currentUser.getUserId()) {
            System.out.println("Source account not found or you don't have permission.");
            return false;
        }

        Account toAccount = AccountDAO.getAccountById(toAccountId);
        if (toAccount == null) {
            System.out.println("Recipient account not found.");
            return false;
        }

        // Check for sufficient balance
        if (fromAccount.getBalance().compareTo(amount) < 0) {
            System.out.println("Insufficient balance. Current balance: " + fromAccount.getBalance());
            return false;
        }

        // Process transfer
        BigDecimal fromNewBalance = fromAccount.getBalance().subtract(amount);
        BigDecimal toNewBalance = toAccount.getBalance().add(amount);

        if (AccountDAO.updateBalance(fromAccountId, fromNewBalance) && 
            AccountDAO.updateBalance(toAccountId, toNewBalance)) {
            
            Transaction transaction = new Transaction(fromAccountId, TransactionType.TRANSFER, amount, 
                                                      toAccountId, "Transfer to Account " + toAccount.getAccountNumber());
            if (TransactionDAO.createTransaction(transaction)) {
                System.out.println("Transfer successful!");
                System.out.println("Amount: " + amount);
                System.out.println("From Account: " + fromAccount.getAccountNumber() + " | New Balance: " + fromNewBalance);
                System.out.println("To Account: " + toAccount.getAccountNumber() + " | New Balance: " + toNewBalance);
                return true;
            }
        }
        System.out.println("Transfer failed. Please try again.");
        return false;
    }

    /**
     * Retrieves transaction history for an account.
     */
    public List<Transaction> getTransactionHistory(int accountId) {
        if (!isLoggedIn()) {
            System.out.println("Please login first.");
            return List.of();
        }

        Account account = AccountDAO.getAccountById(accountId);
        if (account == null || account.getUserId() != currentUser.getUserId()) {
            System.out.println("Account not found or you don't have permission.");
            return List.of();
        }

        return TransactionDAO.getTransactionsByAccountId(accountId);
    }

    /**
     * Gets the balance of an account.
     */
    public BigDecimal getAccountBalance(int accountId) {
        if (!isLoggedIn()) {
            System.out.println("Please login first.");
            return null;
        }

        Account account = AccountDAO.getAccountById(accountId);
        if (account == null || account.getUserId() != currentUser.getUserId()) {
            System.out.println("Account not found or you don't have permission.");
            return null;
        }

        return account.getBalance();
    }

    /**
     * Generates a random account number.
     * @return account number string
     */
    private String generateAccountNumber() {
        Random random = new Random();
        return "ACC" + (100000000 + random.nextInt(900000000));
    }
}
