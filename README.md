# Banking & Transaction Management System

A console-based Banking & Transaction Management System developed using Core Java, Object-Oriented Programming, JDBC, and MySQL. The application allows customers to manage their bank accounts and perform transactions, while administrators can monitor and manage customer accounts.

## Features

### Customer Module
- Create a new bank account.
- Login using account number and PIN.
- Deposit and withdraw money.
- Transfer funds between accounts.
- Check account balance.
- View complete transaction history.
- Change account PIN.
- View the latest five transactions through Mini Statement.

### Admin Module
- Admin login.
- View banking statistics.
- Display all customer accounts.
- Search accounts using account number.
- Block and unblock customer accounts.

## Technologies Used

- **Language:** Java
- **Concepts:** OOP, Collections, Exception Handling
- **Database:** MySQL
- **Database Connectivity:** JDBC
- **Security:** PIN hashing using PBKDF2WithHmacSHA256
- **IDE:** Visual Studio Code
- **Version Control:** Git and GitHub

## Project Structure

```text
Banking-Transaction-Management-System/
│
├── src/
│   ├── Main.java
│   ├── Account.java
│   ├── Transaction.java
│   ├── BankingService.java
│   └── DBConnection.java
│
├── database/
│   └── SQL schema file
│
├── lib/
│   └── mysql-connector-j.jar
│
├── .gitignore
└── README.md
```

## Database Setup

1. Install MySQL Server and MySQL Workbench.
2. Create a database named `banking_system`.
3. Run the SQL schema provided in the `database/` directory to create the required tables:
   - `accounts`
   - `transactions`
   - `admins`
4. Configure your MySQL credentials using environment variables.

### Configure Environment Variables (Windows PowerShell)

```powershell
$env:DB_USER="root"
$env:DB_PASSWORD="your_mysql_password"
```

Make sure to replace `your_mysql_password` with your actual MySQL password.

## How to Run

### 1. Compile the project

```powershell
javac -cp "lib/*" -d out src/*.java
```

### 2. Run the application

```powershell
java -cp "out;lib/*" Main
```

## Security and Validation

- PINs are stored as salted PBKDF2WithHmacSHA256 hashes instead of plain text.
- PreparedStatement is used for database queries.
- Database transactions use commit and rollback for deposit, withdrawal, and fund transfer operations.
- Customer PIN validation is performed during login and PIN changes.
- Account status is checked before allowing financial transactions.

## Learning Outcomes

- Practical implementation of Object-Oriented Programming.
- Working with JDBC and MySQL.
- Managing database transactions.
- Implementing authentication and PIN hashing.
- Using Java Collections to manage transaction records.
- Building a menu-driven application with separate customer and admin modules.

## Future Enhancements

- Graphical user interface using Java Swing or JavaFX.
- Email and SMS transaction notifications.
- Account statements in PDF format.
- Improved authentication with login attempt limits.
- More comprehensive automated testing.

---

**Note:** This is an educational project and is not intended for real banking transactions or production use.
