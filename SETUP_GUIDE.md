# SmartBankSystem - Complete Setup Guide

This guide provides step-by-step instructions to set up and run the SmartBankSystem project.

## Prerequisites Checklist

- [ ] Java JDK 11 or higher installed
- [ ] MySQL Server installed and running
- [ ] MySQL JDBC Driver (mysql-connector-java-8.0.x.jar) downloaded
- [ ] IDE (IntelliJ IDEA, Eclipse, or NetBeans) installed
- [ ] Git installed (optional, for cloning repository)

## Step-by-Step Setup

### 1. Database Setup

#### Option A: Using MySQL Command Line

\`\`\`bash
# Start MySQL
mysql -u root -p

# Create database and tables
CREATE DATABASE SmartBankSystem;
USE SmartBankSystem;

-- Users Table
CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    full_name VARCHAR(100) NOT NULL,
    phone VARCHAR(15),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Accounts Table
CREATE TABLE accounts (
    account_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    account_number VARCHAR(20) NOT NULL UNIQUE,
    account_type ENUM('Savings', 'Checking', 'Money Market') NOT NULL,
    balance DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CHECK (balance >= 0)
);

-- Transactions Table
CREATE TABLE transactions (
    transaction_id INT AUTO_INCREMENT PRIMARY KEY,
    account_id INT NOT NULL,
    transaction_type ENUM('Deposit', 'Withdrawal', 'Transfer') NOT NULL,
    amount DECIMAL(15, 2) NOT NULL,
    recipient_account_id INT,
    description VARCHAR(255),
    transaction_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (account_id) REFERENCES accounts(account_id) ON DELETE CASCADE,
    FOREIGN KEY (recipient_account_id) REFERENCES accounts(account_id) ON DELETE SET NULL,
    CHECK (amount > 0)
);

-- Indexes
CREATE INDEX idx_user_id ON accounts(user_id);
CREATE INDEX idx_account_user ON accounts(user_id, account_id);
CREATE INDEX idx_transaction_account ON transactions(account_id);
CREATE INDEX idx_transaction_date ON transactions(transaction_date);
\`\`\`

#### Option B: Using MySQL Workbench

1. Open MySQL Workbench
2. Create new connection to localhost
3. Open SQL Editor
4. Copy and paste SQL from `scripts/01_database_setup.sql`
5. Execute the script

### 2. Project Configuration

#### In IntelliJ IDEA

1. **Open Project**
   - File → Open → Select SmartBankSystem folder
   - Set up JDK (File → Project Structure → SDKs)

2. **Add JDBC Driver**
   - File → Project Structure → Libraries
   - Click + → Java → Select mysql-connector-java JAR
   - Apply changes

3. **Update Database Credentials**
   - Open `src/com/smartbank/util/DBConnection.java`
   - Modify credentials to match your MySQL setup:
   \`\`\`java
   private static final String DB_URL = "jdbc:mysql://localhost:3306/SmartBankSystem";
   private static final String DB_USER = "root";
   private static final String DB_PASSWORD = "your_password"; // Update this
   \`\`\`

4. **Build Project**
   - Build → Build Project
   - Ensure no compilation errors

### 3. Running the Application

#### From IDE

**IntelliJ IDEA:**
1. Right-click on `SmartBankSystem.java` (main method)
2. Select "Run SmartBankSystem.main()"
3. Application launches in Run console

**Eclipse:**
1. Right-click on `SmartBankSystem.java`
2. Select "Run As" → "Java Application"
3. Application launches

#### From Command Line

\`\`\`bash
# Navigate to project root
cd SmartBankSystem

# Compile (if not using IDE)
javac -d bin src/com/smartbank/*/*.java

# Run with JDBC driver in classpath
java -cp bin:lib/mysql-connector-java-8.0.33.jar com.smartbank.main.SmartBankSystem
\`\`\`

### 4. First Run Test

After starting the application, test the following:

1. **Test Registration**
   \`\`\`
   Username: testuser1
   Password: password123
   Email: test@example.com
   Full Name: Test User
   Phone: 5551234567
   \`\`\`

2. **Test Login**
   - Use credentials from registration

3. **Test Account Creation**
   - Create a Savings account
   - Create a Checking account

4. **Test Transactions**
   - Deposit $100 into Savings
   - Withdraw $50 from Savings
   - Transfer $25 from Savings to Checking

5. **Verify Data**
   \`\`\`sql
   -- Check in MySQL
   USE SmartBankSystem;
   SELECT * FROM users;
   SELECT * FROM accounts;
   SELECT * FROM transactions;
   \`\`\`

## Troubleshooting

### Database Connection Issues

**Problem**: "Connection refused"
\`\`\`
Solution:
1. Verify MySQL is running
   - Windows: Services → MySQL80 (or version number)
   - Mac: System Preferences → MySQL
   - Linux: sudo service mysql status

2. Check credentials in DBConnection.java
3. Test MySQL connection:
   mysql -u root -p -h localhost
\`\`\`

**Problem**: "Access denied for user 'root'@'localhost'"
\`\`\`
Solution:
1. Verify password in DBConnection.java matches your MySQL password
2. Reset MySQL root password if forgotten:
   - Windows: net stop MySQL80 && mysqld --skip-grant-tables
   - Then use: UPDATE mysql.user SET password='' WHERE user='root';
\`\`\`

### Compilation Issues

**Problem**: "ClassNotFoundException: com.mysql.cj.jdbc.Driver"
\`\`\`
Solution:
1. Ensure mysql-connector-java JAR is in classpath
2. Add to IDE: Project Structure → Libraries
3. Command line: Add to -cp flag
\`\`\`

**Problem**: "Cannot find symbol" errors
\`\`\`
Solution:
1. Ensure all files are in correct package structure
2. Rebuild project: Build → Rebuild Project
3. Check file paths match package declarations
\`\`\`

### Runtime Issues

**Problem**: Application runs but crashes after login
\`\`\`
Solution:
1. Check database tables are created
   SHOW TABLES; -- in MySQL
2. Verify all indices and constraints exist
3. Check database user permissions
\`\`\`

**Problem**: Transactions fail without error message
\`\`\`
Solution:
1. Check account balance before withdrawal/transfer
2. Ensure recipient account exists for transfers
3. Check database logs for constraint violations
\`\`\`

## Configuration Options

### Database Parameters

If you need to adjust database settings, edit `DBConnection.java`:

\`\`\`java
// Change database URL
private static final String DB_URL = "jdbc:mysql://127.0.0.1:3306/SmartBankSystem";

// For cloud MySQL (e.g., AWS RDS)
private static final String DB_URL = "jdbc:mysql://your-rds-endpoint:3306/SmartBankSystem";

// Additional connection properties
private static final String DB_URL = "jdbc:mysql://localhost:3306/SmartBankSystem?useSSL=false&serverTimezone=UTC";
\`\`\`

### Input Validation Rules

Modify validation in `InputValidator.java` to adjust requirements:

\`\`\`java
// Username pattern (currently 4-20 alphanumeric)
private static final Pattern USERNAME_PATTERN = 
    Pattern.compile("^[A-Za-z0-9_]{4,20}$");

// Phone pattern (currently 10-15 digits)
private static final Pattern PHONE_PATTERN = 
    Pattern.compile("^\\d{10,15}$");
\`\`\`

## Performance Optimization

### 1. Enable Connection Pooling

Current implementation uses singleton pattern. For production, consider HikariCP:

\`\`\`java
// Add to build: com.zaxxer:HikariCP:5.0.0
HikariConfig config = new HikariConfig();
config.setJdbcUrl(DB_URL);
config.setUsername(DB_USER);
config.setPassword(DB_PASSWORD);
config.setMaximumPoolSize(10);
HikariDataSource ds = new HikariDataSource(config);
\`\`\`

### 2. Add Database Indexes

Already included in setup script for:
- user_id on accounts
- account_id on transactions
- transaction_date for sorting

### 3. Batch Insert Operations

For bulk data loading, use batch mode:

\`\`\`java
stmt.addBatch();
int[] results = stmt.executeBatch();
\`\`\`

## Next Steps

After successful setup:

1. **Explore the Code**: Read class documentation
2. **Extend Features**: Add new account types or transaction types
3. **Integrate Authentication**: Add password hashing (BCrypt)
4. **Create Web Interface**: Build REST API with Spring Boot
5. **Deploy**: Move to production environment

## Support Resources

- [MySQL Documentation](https://dev.mysql.com/doc/)
- [Java JDBC Documentation](https://docs.oracle.com/javase/tutorial/jdbc/)
- [MySQL Connector/J Reference](https://dev.mysql.com/doc/connector-j/8.0/en/)
