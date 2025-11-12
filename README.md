# SmartBankSystem - Java Banking Application

A comprehensive console-based banking system built with Java and MySQL that provides user authentication, account management, and transaction processing capabilities.

## Table of Contents

- [Features](#features)
- [Project Structure](#project-structure)
- [Prerequisites](#prerequisites)
- [Installation & Setup](#installation--setup)
- [Usage](#usage)
- [Architecture](#architecture)
- [JDBC Best Practices](#jdbc-best-practices)
- [Error Handling](#error-handling)

## Features

### Core Functionality

✓ **User Management**
- User registration with validation
- Secure login authentication
- User profile management

✓ **Account Management**
- Create multiple account types (Savings, Checking, Money Market)
- View account details and balance
- Account number generation

✓ **Transaction Operations**
- Deposit funds to accounts
- Withdraw funds with balance validation
- Transfer between accounts with safety checks
- Complete transaction history tracking

✓ **Security & Validation**
- Input validation for all user entries
- Negative balance prevention
- User permission verification
- Database constraints and checks

## Project Structure

\`\`\`
SmartBankSystem/
├── src/
│   └── com/smartbank/
│       ├── main/
│       │   └── SmartBankSystem.java          # Main entry point & console UI
│       ├── models/
│       │   ├── User.java                     # User entity model
│       │   ├── Account.java                  # Account entity model
│       │   └── Transaction.java              # Transaction entity model
│       ├── dao/
│       │   ├── UserDAO.java                  # User data access operations
│       │   ├── AccountDAO.java               # Account data access operations
│       │   └── TransactionDAO.java           # Transaction data access operations
│       ├── service/
│       │   └── BankingService.java           # Business logic layer
│       └── util/
│           ├── DBConnection.java             # Database connection utility
│           └── InputValidator.java           # Input validation utilities
└── scripts/
    └── 01_database_setup.sql                 # Database schema creation
\`\`\`

## Prerequisites

### Required Software

- **Java Development Kit (JDK)**: Version 11 or higher
- **MySQL Server**: Version 5.7 or higher
- **MySQL JDBC Driver**: mysql-connector-java (8.0.x or higher)

### Installation Steps

1. **Install JDK 11+**
   - Download from: https://www.oracle.com/java/technologies/downloads/
   - Set JAVA_HOME environment variable

2. **Install MySQL Server**
   - Download from: https://dev.mysql.com/downloads/mysql/
   - Create a root user with password or use default

3. **Download MySQL JDBC Driver**
   - Download from: https://dev.mysql.com/downloads/connector/j/
   - Add the JAR file to your project classpath

## Installation & Setup

### Step 1: Clone/Download Project

\`\`\`bash
git clone <repository-url>
cd SmartBankSystem
\`\`\`

### Step 2: Configure Database Connection

Edit `src/com/smartbank/util/DBConnection.java` and update:

\`\`\`java
private static final String DB_URL = "jdbc:mysql://localhost:3306/SmartBankSystem";
private static final String DB_USER = "root";
private static final String DB_PASSWORD = ""; // Your MySQL password
\`\`\`

### Step 3: Create Database

Open MySQL Command Line and run:

\`\`\`sql
-- Copy the contents of scripts/01_database_setup.sql
-- This will create the database and all necessary tables
\`\`\`

Or use MySQL GUI tool to execute the SQL script.

### Step 4: Compile Project

\`\`\`bash
# Navigate to project directory
javac -d bin src/com/smartbank/*/*.java

# Or use your IDE's build feature
\`\`\`

### Step 5: Add JDBC Driver to Classpath

- Copy `mysql-connector-java-8.x.x.jar` to a `lib/` folder in your project
- Include it in your IDE's classpath or use during compilation

## Usage

### Running the Application

\`\`\`bash
java -cp bin:lib/mysql-connector-java-8.x.x.jar com.smartbank.main.SmartBankSystem
\`\`\`

Or run directly from your IDE.

### User Workflow

#### 1. Registration
\`\`\`
- Enter username (4-20 characters, alphanumeric + underscore)
- Enter password (minimum 6 characters)
- Provide email address
- Enter full name
- Provide phone number (10-15 digits)
\`\`\`

#### 2. Login
\`\`\`
- Enter registered username
- Enter password
- Access dashboard if credentials are valid
\`\`\`

#### 3. Create Account
\`\`\`
- Select account type: Savings, Checking, or Money Market
- System generates unique account number
- Account created with zero balance
\`\`\`

#### 4. Deposit Funds
\`\`\`
- Select source account
- Enter deposit amount
- Transaction recorded with timestamp
- Balance updated immediately
\`\`\`

#### 5. Withdraw Funds
\`\`\`
- Select account to withdraw from
- Enter withdrawal amount
- System validates sufficient balance
- Transaction recorded, balance updated
\`\`\`

#### 6. Transfer Between Accounts
\`\`\`
- Select source account (must belong to logged-in user)
- Specify recipient account number
- Enter transfer amount
- System validates both accounts and balance
- Both account balances updated, transaction recorded
\`\`\`

#### 7. View Transaction History
\`\`\`
- Select account
- View all transactions (deposits, withdrawals, transfers)
- Transactions displayed in reverse chronological order
\`\`\`

#### 8. Logout
\`\`\`
- Session ends
- Return to main menu
\`\`\`

## Architecture

### Model-View-Controller (MVC) Pattern

The application follows a layered architecture:

\`\`\`
Presentation Layer (SmartBankSystem.java)
        ↓
Service Layer (BankingService.java)
        ↓
Data Access Layer (UserDAO, AccountDAO, TransactionDAO)
        ↓
Database Layer (MySQL)
\`\`\`

### Class Responsibilities

**Models (Entity Classes)**
- `User`: Represents banking customer
- `Account`: Represents bank account
- `Transaction`: Represents transaction record

**DAOs (Data Access Objects)**
- Handle all database CRUD operations
- Execute prepared statements for security
- Extract data from ResultSets into model objects

**Service Layer**
- Implements business logic
- Validates user actions
- Coordinates between DAOs
- Handles permission checks

**Main Application**
- Console interface
- User input handling
- Menu navigation

## JDBC Best Practices

The project implements the following JDBC best practices:

### 1. Prepared Statements
\`\`\`java
// Safe from SQL injection
PreparedStatement stmt = conn.prepareStatement(query);
stmt.setString(1, username);
stmt.executeQuery();
\`\`\`

### 2. Resource Management
\`\`\`java
// Try-with-resources for automatic closure
try (Connection conn = DBConnection.getConnection();
     PreparedStatement stmt = conn.prepareStatement(query)) {
    // Use resources
}
// Resources automatically closed
\`\`\`

### 3. Connection Pooling (Singleton Pattern)
\`\`\`java
// Single connection instance managed centrally
public static Connection getConnection() throws SQLException {
    if (connection == null || connection.isClosed()) {
        connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }
    return connection;
}
\`\`\`

### 4. Batch Processing
- Transaction operations are atomic (all-or-nothing)
- Database constraints prevent invalid states

### 5. Error Handling
\`\`\`java
try {
    // Database operation
} catch (SQLException e) {
    System.err.println("Error: " + e.getMessage());
    // Graceful error handling
}
\`\`\`

## Error Handling

The application implements comprehensive error handling:

### Input Validation
- **Username**: 4-20 characters, alphanumeric + underscore
- **Password**: Minimum 6 characters
- **Email**: Valid email format validation
- **Phone**: 10-15 digit validation
- **Amount**: Positive number validation

### Business Logic Validation
- Duplicate username/email prevention
- Insufficient balance checks
- Account ownership verification
- Negative balance prevention (database constraint)

### Database Error Handling
- Connection failures caught and reported
- SQL exceptions logged with context
- User-friendly error messages

### Common Errors & Solutions

| Error | Cause | Solution |
|-------|-------|----------|
| `No database found` | Database not created | Run SQL script to create database |
| `Access denied for user` | Wrong MySQL credentials | Update credentials in DBConnection.java |
| `ClassNotFoundException` | JDBC driver missing | Add mysql-connector-java JAR to classpath |
| `Insufficient balance` | Withdrawal/transfer exceeds balance | Check balance before transaction |
| `Account not found` | Invalid account ID | Select valid account from list |

## Development Notes

### Future Enhancements

1. **Web Interface**: Convert to Spring Boot REST API with Angular/React frontend
2. **Advanced Security**: Password hashing, encryption, OAuth2
3. **Reporting**: Monthly statements, tax reports
4. **Multi-branch**: Support for multiple bank branches
5. **API Integration**: Connect to external banking systems
6. **Admin Dashboard**: Staff access for account management
7. **Audit Logging**: Comprehensive transaction audit trail

### Code Conventions

- Java naming conventions (camelCase for variables/methods, PascalCase for classes)
- Comprehensive JavaDoc comments for all methods
- Package-by-feature organization
- Single Responsibility Principle for each class
- Try-with-resources for database operations

## Support & Troubleshooting

### Common Issues

**Issue**: Application crashes on startup
- **Check**: MySQL server is running
- **Check**: Database credentials are correct
- **Check**: JDBC driver is in classpath

**Issue**: Cannot create accounts
- **Check**: User is logged in
- **Check**: Account number generation logic
- **Check**: Database disk space

**Issue**: Transactions fail silently
- **Check**: Account balance is sufficient
- **Check**: Account IDs are valid
- **Check**: Database permissions are correct

## License

This project is provided as-is for educational purposes.

## Author

SmartBankSystem Development Team

## Version

1.0.0 - Initial Release
