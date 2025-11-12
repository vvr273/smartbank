package com.smartbank.main;

import com.smartbank.models.Account;
import com.smartbank.models.Transaction;
import com.smartbank.service.BankingService;
import com.smartbank.util.DBConnection;
import com.smartbank.util.InputValidator;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

/**
 * SmartBankSystem class is the main entry point for the banking application.
 * Provides a console-based menu interface for user interaction.
 */
public class SmartBankSystem {
    private static Scanner scanner;
    private static BankingService bankingService;

    public static void main(String[] args) {
        scanner = new Scanner(System.in);
        bankingService = new BankingService();

        System.out.println("====================================");
        System.out.println("   Welcome to SmartBankSystem");
        System.out.println("====================================");

        showMainMenu();

        scanner.close();
        DBConnection.closeConnection();
    }

    /**
     * Displays the main menu for unauthenticated users.
     */
    private static void showMainMenu() {
        while (true) {
            System.out.println("\n========== MAIN MENU ==========");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            System.out.print("Choose an option (1-3): ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    handleRegistration();
                    break;
                case "2":
                    handleLogin();
                    break;
                case "3":
                    System.out.println("Thank you for using SmartBankSystem. Goodbye!");
                    return;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }

    /**
     * Handles user registration.
     */
    private static void handleRegistration() {
        System.out.println("\n===== REGISTRATION =====");
        
        System.out.print("Enter username (4-20 alphanumeric/underscores): ");
        String username = scanner.nextLine().trim();

        System.out.print("Enter password (at least 6 characters): ");
        String password = scanner.nextLine().trim();

        System.out.print("Enter email: ");
        String email = scanner.nextLine().trim();

        System.out.print("Enter full name: ");
        String fullName = scanner.nextLine().trim();

        System.out.print("Enter phone number (10-15 digits): ");
        String phone = scanner.nextLine().trim();

        if (bankingService.registerUser(username, password, email, fullName, phone)) {
            System.out.println("Registration successful! You can now login.");
        }
    }

    /**
     * Handles user login.
     */
    private static void handleLogin() {
        System.out.println("\n===== LOGIN =====");
        
        System.out.print("Enter username: ");
        String username = scanner.nextLine().trim();

        System.out.print("Enter password: ");
        String password = scanner.nextLine().trim();

        if (bankingService.login(username, password)) {
            showDashboard();
        }
    }

    /**
     * Displays the dashboard for logged-in users.
     */
    private static void showDashboard() {
        while (bankingService.isLoggedIn()) {
            System.out.println("\n========== DASHBOARD ==========");
            System.out.println("Welcome, " + bankingService.getCurrentUser().getFullName());
            System.out.println("1. Create Account");
            System.out.println("2. View My Accounts");
            System.out.println("3. Deposit");
            System.out.println("4. Withdraw");
            System.out.println("5. Transfer");
            System.out.println("6. View Transaction History");
            System.out.println("7. Logout");
            System.out.print("Choose an option (1-7): ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    handleCreateAccount();
                    break;
                case "2":
                    handleViewAccounts();
                    break;
                case "3":
                    handleDeposit();
                    break;
                case "4":
                    handleWithdraw();
                    break;
                case "5":
                    handleTransfer();
                    break;
                case "6":
                    handleViewTransactionHistory();
                    break;
                case "7":
                    bankingService.logout();
                    break;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }

    /**
     * Handles account creation.
     */
    private static void handleCreateAccount() {
        System.out.println("\n===== CREATE ACCOUNT =====");
        System.out.println("Account Types: 1) Savings  2) Checking  3) Money Market");
        System.out.print("Select account type (1-3): ");
        
        String typeChoice = scanner.nextLine().trim();
        String accountType = switch (typeChoice) {
            case "1" -> "Savings";
            case "2" -> "Checking";
            case "3" -> "Money Market";
            default -> null;
        };

        if (accountType == null) {
            System.out.println("Invalid selection.");
            return;
        }

        bankingService.createAccount(accountType);
    }

    /**
     * Handles viewing user accounts.
     */
    private static void handleViewAccounts() {
        System.out.println("\n===== MY ACCOUNTS =====");
        List<Account> accounts = bankingService.getUserAccounts();

        if (accounts.isEmpty()) {
            System.out.println("You have no accounts. Create one from the dashboard.");
            return;
        }

        for (Account account : accounts) {
            System.out.println("\n" + account);
        }
    }

    /**
     * Handles deposit operation.
     */
    private static void handleDeposit() {
        System.out.println("\n===== DEPOSIT =====");
        
        List<Account> accounts = bankingService.getUserAccounts();
        if (accounts.isEmpty()) {
            System.out.println("You have no accounts.");
            return;
        }

        System.out.println("Select account:");
        for (int i = 0; i < accounts.size(); i++) {
            System.out.println((i + 1) + ". " + accounts.get(i).getAccountNumber() + 
                             " (" + accounts.get(i).getAccountType().getDisplayName() + ")");
        }

        System.out.print("Enter choice (1-" + accounts.size() + "): ");
        try {
            int choice = Integer.parseInt(scanner.nextLine().trim()) - 1;
            if (choice < 0 || choice >= accounts.size()) {
                System.out.println("Invalid selection.");
                return;
            }

            System.out.print("Enter deposit amount: ");
            BigDecimal amount = InputValidator.parseAmount(scanner.nextLine().trim());
            
            if (amount == null) {
                System.out.println("Invalid amount.");
                return;
            }

            bankingService.deposit(accounts.get(choice).getAccountId(), amount);
        } catch (NumberFormatException e) {
            System.out.println("Invalid input.");
        }
    }

    /**
     * Handles withdrawal operation.
     */
    private static void handleWithdraw() {
        System.out.println("\n===== WITHDRAW =====");
        
        List<Account> accounts = bankingService.getUserAccounts();
        if (accounts.isEmpty()) {
            System.out.println("You have no accounts.");
            return;
        }

        System.out.println("Select account:");
        for (int i = 0; i < accounts.size(); i++) {
            System.out.println((i + 1) + ". " + accounts.get(i).getAccountNumber() + 
                             " (" + accounts.get(i).getAccountType().getDisplayName() + 
                             ") - Balance: " + accounts.get(i).getBalance());
        }

        System.out.print("Enter choice (1-" + accounts.size() + "): ");
        try {
            int choice = Integer.parseInt(scanner.nextLine().trim()) - 1;
            if (choice < 0 || choice >= accounts.size()) {
                System.out.println("Invalid selection.");
                return;
            }

            System.out.print("Enter withdrawal amount: ");
            BigDecimal amount = InputValidator.parseAmount(scanner.nextLine().trim());
            
            if (amount == null) {
                System.out.println("Invalid amount.");
                return;
            }

            bankingService.withdraw(accounts.get(choice).getAccountId(), amount);
        } catch (NumberFormatException e) {
            System.out.println("Invalid input.");
        }
    }

    /**
     * Handles transfer operation.
     */
    private static void handleTransfer() {
        System.out.println("\n===== TRANSFER =====");
        
        List<Account> accounts = bankingService.getUserAccounts();
        if (accounts.size() < 2) {
            System.out.println("You need at least 2 accounts to transfer.");
            return;
        }

        System.out.println("Select source account:");
        for (int i = 0; i < accounts.size(); i++) {
            System.out.println((i + 1) + ". " + accounts.get(i).getAccountNumber() + 
                             " - Balance: " + accounts.get(i).getBalance());
        }

        System.out.print("Enter source account (1-" + accounts.size() + "): ");
        try {
            int fromChoice = Integer.parseInt(scanner.nextLine().trim()) - 1;
            if (fromChoice < 0 || fromChoice >= accounts.size()) {
                System.out.println("Invalid selection.");
                return;
            }

            System.out.println("\nSelect recipient account:");
            for (int i = 0; i < accounts.size(); i++) {
                if (i != fromChoice) {
                    System.out.println((i + 1) + ". " + accounts.get(i).getAccountNumber());
                }
            }

            System.out.print("Enter recipient account number: ");
            String recipientAccountNumber = scanner.nextLine().trim();

            int toAccountId = -1;
            for (Account account : accounts) {
                if (account.getAccountNumber().equals(recipientAccountNumber)) {
                    toAccountId = account.getAccountId();
                    break;
                }
            }

            if (toAccountId == -1) {
                System.out.println("Recipient account not found.");
                return;
            }

            System.out.print("Enter transfer amount: ");
            BigDecimal amount = InputValidator.parseAmount(scanner.nextLine().trim());
            
            if (amount == null) {
                System.out.println("Invalid amount.");
                return;
            }

            bankingService.transfer(accounts.get(fromChoice).getAccountId(), toAccountId, amount);
        } catch (NumberFormatException e) {
            System.out.println("Invalid input.");
        }
    }

    /**
     * Handles viewing transaction history.
     */
    private static void handleViewTransactionHistory() {
        System.out.println("\n===== TRANSACTION HISTORY =====");
        
        List<Account> accounts = bankingService.getUserAccounts();
        if (accounts.isEmpty()) {
            System.out.println("You have no accounts.");
            return;
        }

        System.out.println("Select account:");
        for (int i = 0; i < accounts.size(); i++) {
            System.out.println((i + 1) + ". " + accounts.get(i).getAccountNumber());
        }

        System.out.print("Enter choice (1-" + accounts.size() + "): ");
        try {
            int choice = Integer.parseInt(scanner.nextLine().trim()) - 1;
            if (choice < 0 || choice >= accounts.size()) {
                System.out.println("Invalid selection.");
                return;
            }

            List<Transaction> transactions = bankingService.getTransactionHistory(accounts.get(choice).getAccountId());
            
            if (transactions.isEmpty()) {
                System.out.println("No transactions found.");
                return;
            }

            System.out.println("\nTransactions:");
            for (Transaction transaction : transactions) {
                System.out.println(transaction);
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid input.");
        }
    }
}
