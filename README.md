# Banking & Transaction Management System

A console-based Banking Management System developed using Core Java, Object-Oriented Programming, JDBC, and MySQL. The application allows customers to manage their bank accounts and perform transactions securely, while administrators can monitor and manage customer accounts.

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
├── lib/
│   └── mysql-connector-j.jar
│
├── out/
│
└── README.md
```

## Database Setup

1. Install MySQL Server and MySQL Workbench.
2. Create a database named `banking_system`.
3. Create the required tables: `accounts`, `transactions`, and `admins`.
4. Configure your MySQL username and password in `DBConnection.java`.
5. Run the SQL schema provided in the project.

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

- PINs are stored as salted PBKDF2 hashes instead of plain text.
- PreparedStatement is used for database queries.
- Database transactions use commit and rollback for transaction operations.
- Customer PIN validation is performed during login and PIN changes.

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