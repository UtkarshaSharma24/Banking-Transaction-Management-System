
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.security.SecureRandom;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.util.HexFormat;

public class BankingService {

    private static final int ITERATIONS = 120000;
    private static final int KEY_LENGTH = 256;

    // ================= PIN SECURITY =================

    private String hashPin(String pin) {

        try {
            byte[] salt = new byte[16];
            new SecureRandom().nextBytes(salt);

            PBEKeySpec spec = new PBEKeySpec(
                    pin.toCharArray(), salt, ITERATIONS, KEY_LENGTH
            );

            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

            byte[] hash = factory.generateSecret(spec).getEncoded();
            spec.clearPassword();

            return ITERATIONS + ":" +
                    HexFormat.of().formatHex(salt) + ":" +
                    HexFormat.of().formatHex(hash);

        } catch (Exception e) {
            throw new RuntimeException("PIN hashing failed", e);
        }
    }

    private boolean verifyPin(String pin, String storedHash) {

        if (pin == null || storedHash == null) {
            return false;
        }

        try {
            String[] parts = storedHash.split(":");

            if (parts.length != 3) {
                return false;
            }

            int iterations = Integer.parseInt(parts[0]);
            byte[] salt = HexFormat.of().parseHex(parts[1]);
            byte[] originalHash = HexFormat.of().parseHex(parts[2]);

            PBEKeySpec spec = new PBEKeySpec(
                    pin.toCharArray(), salt, iterations, KEY_LENGTH
            );

            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

            byte[] enteredHash = factory.generateSecret(spec).getEncoded();
            spec.clearPassword();

            return java.security.MessageDigest.isEqual(
                    originalHash, enteredHash
            );

        } catch (Exception e) {
            return false;
        }
    }

    // ================= VALIDATION HELPERS =================

    private boolean validAccountNumber(String accountNumber) {
        return accountNumber != null &&
                !accountNumber.trim().isEmpty();
    }

    private boolean validAmount(BigDecimal amount) {
        return amount != null &&
                amount.compareTo(BigDecimal.ZERO) > 0;
    }

    private void rollback(Connection con) {
        try {
            if (con != null) {
                con.rollback();
            }
        } catch (SQLException e) {
            System.out.println("Rollback error: " + e.getMessage());
        }
    }

    // ================= CREATE ACCOUNT =================

    public void createAccount(
            String name, String accountNumber, String pin) {

        if (name == null || name.trim().isEmpty()
                || !validAccountNumber(accountNumber)
                || pin == null || !pin.matches("\\d{4}")) {

            System.out.println("Invalid account details.");
            return;
        }

        String sql = "INSERT INTO accounts " +
                "(account_holder, account_number, balance, pin_hash) " +
                "VALUES (?, ?, 0.00, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name.trim());
            ps.setString(2, accountNumber.trim());
            ps.setString(3, hashPin(pin));

            ps.executeUpdate();

            System.out.println("Account created successfully!");

        } catch (SQLException e) {
            System.out.println("Account creation failed: " + e.getMessage());
        }
    }

    // ================= CUSTOMER LOGIN =================

    public boolean login(String accountNumber, String pin) {

        if (!validAccountNumber(accountNumber) || pin == null) {
            System.out.println("Invalid account number or PIN.");
            return false;
        }

        String sql = "SELECT pin_hash FROM accounts " +
                "WHERE account_number = ? AND account_status = 'ACTIVE'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, accountNumber.trim());

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    String storedHash = rs.getString("pin_hash");

                    if (verifyPin(pin, storedHash)) {
                        System.out.println("Login successful!");
                        return true;
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Login error: " + e.getMessage());
        }

        System.out.println("Invalid account number or PIN.");
        return false;
    }

    // ================= DEPOSIT =================

    public void deposit(String accountNumber, BigDecimal amount) {

        if (!validAccountNumber(accountNumber) || !validAmount(amount)) {
            System.out.println("Invalid account number or amount.");
            return;
        }

        String sql = "UPDATE accounts SET balance = balance + ? " +
                "WHERE account_number = ? AND account_status = 'ACTIVE'";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setBigDecimal(1, amount);
                ps.setString(2, accountNumber.trim());

                if (ps.executeUpdate() == 0) {
                    rollback(con);
                    System.out.println("Active account not found.");
                    return;
                }

                saveTransaction(con, accountNumber.trim(),
                        "DEPOSIT", amount, "Money deposited");

                con.commit();
                System.out.println("Deposit successful!");

            } catch (SQLException e) {
                rollback(con);
                System.out.println("Deposit failed: " + e.getMessage());
            }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    // ================= WITHDRAW =================

    public void withdraw(String accountNumber, BigDecimal amount) {

        if (!validAccountNumber(accountNumber) || !validAmount(amount)) {
            System.out.println("Invalid account number or amount.");
            return;
        }

        String sql = "UPDATE accounts SET balance = balance - ? " +
                "WHERE account_number = ? " +
                "AND balance >= ? AND account_status = 'ACTIVE'";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setBigDecimal(1, amount);
                ps.setString(2, accountNumber.trim());
                ps.setBigDecimal(3, amount);

                if (ps.executeUpdate() == 0) {
                    rollback(con);
                    System.out.println(
                            "Insufficient balance or account is inactive."
                    );
                    return;
                }

                saveTransaction(con, accountNumber.trim(),
                        "WITHDRAW", amount, "Money withdrawn");

                con.commit();
                System.out.println("Withdrawal successful!");

            } catch (SQLException e) {
                rollback(con);
                System.out.println("Withdrawal failed: " + e.getMessage());
            }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    // ================= FUND TRANSFER =================

    public void transfer(
            String sender, String receiver, BigDecimal amount) {

        if (!validAccountNumber(sender)
                || !validAccountNumber(receiver)
                || !validAmount(amount)) {

            System.out.println("Invalid transfer details.");
            return;
        }

        sender = sender.trim();
        receiver = receiver.trim();

        if (sender.equals(receiver)) {
            System.out.println("Cannot transfer to the same account.");
            return;
        }

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                String withdrawSql =
                        "UPDATE accounts SET balance = balance - ? " +
                        "WHERE account_number = ? " +
                        "AND balance >= ? AND account_status = 'ACTIVE'";

                try (PreparedStatement ps =
                             con.prepareStatement(withdrawSql)) {

                    ps.setBigDecimal(1, amount);
                    ps.setString(2, sender);
                    ps.setBigDecimal(3, amount);

                    if (ps.executeUpdate() == 0) {
                        rollback(con);
                        System.out.println(
                                "Sender account inactive or insufficient balance."
                        );
                        return;
                    }
                }

                String depositSql =
                        "UPDATE accounts SET balance = balance + ? " +
                        "WHERE account_number = ? " +
                        "AND account_status = 'ACTIVE'";

                try (PreparedStatement ps =
                             con.prepareStatement(depositSql)) {

                    ps.setBigDecimal(1, amount);
                    ps.setString(2, receiver);

                    if (ps.executeUpdate() == 0) {
                        rollback(con);
                        System.out.println(
                                "Receiver account not found or inactive."
                        );
                        return;
                    }
                }

                saveTransaction(con, sender,
                        "TRANSFER_OUT", amount,
                        "Transferred to " + receiver);

                saveTransaction(con, receiver,
                        "TRANSFER_IN", amount,
                        "Received from " + sender);

                con.commit();
                System.out.println("Transfer successful!");

            } catch (SQLException e) {
                rollback(con);
                System.out.println("Transfer failed: " + e.getMessage());
            }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    // ================= SAVE TRANSACTION =================

    private void saveTransaction(
            Connection con,
            String accountNumber,
            String type,
            BigDecimal amount,
            String description) throws SQLException {

        String sql =
                "INSERT INTO transactions " +
                "(account_id, transaction_type, amount, description) " +
                "SELECT account_id, ?, ?, ? FROM accounts " +
                "WHERE account_number = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, type);
            ps.setBigDecimal(2, amount);
            ps.setString(3, description);
            ps.setString(4, accountNumber);

            if (ps.executeUpdate() != 1) {
                throw new SQLException(
                        "Transaction record could not be saved."
                );
            }
        }
    }

    // ================= CHECK BALANCE =================

    public void checkBalance(String accountNumber) {

        if (!validAccountNumber(accountNumber)) {
            System.out.println("Invalid account number.");
            return;
        }

        String sql =
                "SELECT account_holder, balance FROM accounts " +
                "WHERE account_number = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, accountNumber.trim());

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    System.out.println("Account Holder: " +
                            rs.getString("account_holder"));

                    System.out.println("Current Balance: Rs. " +
                            rs.getBigDecimal("balance"));
                } else {
                    System.out.println("Account not found.");
                }
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // ================= TRANSACTION HISTORY =================

    public void transactionHistory(String accountNumber) {

        if (!validAccountNumber(accountNumber)) {
            System.out.println("Invalid account number.");
            return;
        }

        ArrayList<Transaction> history = new ArrayList<>();

        String sql =
                "SELECT t.transaction_id, t.transaction_type, " +
                "t.amount, t.description, t.transaction_date " +
                "FROM transactions t JOIN accounts a " +
                "ON t.account_id = a.account_id " +
                "WHERE a.account_number = ? " +
                "ORDER BY t.transaction_date DESC, t.transaction_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, accountNumber.trim());

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    history.add(new Transaction(
                            rs.getInt("transaction_id"),
                            rs.getString("transaction_type"),
                            rs.getBigDecimal("amount"),
                            rs.getString("description"),
                            rs.getTimestamp("transaction_date")
                    ));
                }
            }

            if (history.isEmpty()) {
                System.out.println("No transactions found.");
                return;
            }

            System.out.println(
                    "ID | TYPE | AMOUNT | DESCRIPTION | DATE"
            );

            for (Transaction transaction : history) {
                transaction.display();
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // ================= CHANGE PIN =================

    public void changePin(
            String accountNumber, String currentPin, String newPin) {

        if (!validAccountNumber(accountNumber)
                || currentPin == null
                || newPin == null
                || !newPin.matches("\\d{4}")) {

            System.out.println("Invalid account number or PIN.");
            return;
        }

        if (currentPin.equals(newPin)) {
            System.out.println(
                    "New PIN must be different from current PIN."
            );
            return;
        }

        String sql = "SELECT pin_hash FROM accounts " +
                "WHERE account_number = ? AND account_status = 'ACTIVE'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, accountNumber.trim());

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    System.out.println("Active account not found.");
                    return;
                }

                String storedHash = rs.getString("pin_hash");

                if (!verifyPin(currentPin, storedHash)) {
                    System.out.println("Current PIN is incorrect.");
                    return;
                }

                String updateSql =
                        "UPDATE accounts SET pin_hash = ? " +
                        "WHERE account_number = ? " +
                        "AND account_status = 'ACTIVE'";

                try (PreparedStatement update =
                             con.prepareStatement(updateSql)) {

                    update.setString(1, hashPin(newPin));
                    update.setString(2, accountNumber.trim());

                    if (update.executeUpdate() > 0) {
                        System.out.println("PIN changed successfully!");
                    } else {
                        System.out.println("PIN change failed.");
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Change PIN error: " + e.getMessage());
        }
    }

    // ================= MINI STATEMENT =================

    public void miniStatement(String accountNumber) {

        if (!validAccountNumber(accountNumber)) {
            System.out.println("Invalid account number.");
            return;
        }

        String sql =
                "SELECT t.transaction_id, t.transaction_type, " +
                "t.amount, t.description, t.transaction_date " +
                "FROM transactions t " +
                "JOIN accounts a ON t.account_id = a.account_id " +
                "WHERE a.account_number = ? " +
                "ORDER BY t.transaction_date DESC, t.transaction_id DESC " +
                "LIMIT 5";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, accountNumber.trim());

            try (ResultSet rs = ps.executeQuery()) {

                System.out.println("\n===== MINI STATEMENT =====");

                boolean found = false;

                while (rs.next()) {

                    found = true;

                    System.out.println("------------------------------");
                    System.out.println("Transaction ID: " +
                            rs.getInt("transaction_id"));

                    System.out.println("Type: " +
                            rs.getString("transaction_type"));

                    System.out.println("Amount: Rs. " +
                            rs.getBigDecimal("amount"));

                    System.out.println("Description: " +
                            rs.getString("description"));

                    System.out.println("Date: " +
                            rs.getTimestamp("transaction_date"));
                }

                if (!found) {
                    System.out.println("No transactions found.");
                }
            }

        } catch (SQLException e) {
            System.out.println("Mini Statement Error: " + e.getMessage());
        }
    }

    // ================= ADMIN DASHBOARD =================

    public void adminDashboard() {

        String sql = "SELECT " +
                "(SELECT COUNT(*) FROM accounts) AS total_accounts, " +
                "(SELECT COALESCE(SUM(balance), 0) FROM accounts) AS total_balance, " +
                "(SELECT COUNT(*) FROM transactions) AS total_transactions";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                System.out.println("\n===== ADMIN DASHBOARD =====");

                System.out.println("Total Accounts: " +
                        rs.getInt("total_accounts"));

                System.out.println("Total Bank Balance: Rs. " +
                        rs.getBigDecimal("total_balance"));

                System.out.println("Total Transactions: " +
                        rs.getInt("total_transactions"));
            }

        } catch (SQLException e) {
            System.out.println("Admin error: " + e.getMessage());
        }
    }

    // ================= DISPLAY ALL ACCOUNTS =================

    public void displayAllAccounts() {

        String sql = "SELECT account_id, account_holder, " +
                "account_number, balance, account_status FROM accounts";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n===== ALL CUSTOMER ACCOUNTS =====");

            while (rs.next()) {
                System.out.println(
                        "ID: " + rs.getInt("account_id") +
                        " | Name: " + rs.getString("account_holder") +
                        " | Account: " + rs.getString("account_number") +
                        " | Balance: Rs. " + rs.getBigDecimal("balance") +
                        " | Status: " + rs.getString("account_status")
                );
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // ================= ADMIN SETUP =================

    public void setupAdmin(String username, String password) {

        if (username == null || username.trim().isEmpty()
                || password == null || password.trim().isEmpty()) {

            System.out.println("Invalid admin details.");
            return;
        }

        String checkSql =
                "SELECT admin_id FROM admins WHERE username = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement check = con.prepareStatement(checkSql)) {

            check.setString(1, username.trim());

            try (ResultSet rs = check.executeQuery()) {
                if (rs.next()) {
                    System.out.println("Admin already exists.");
                    return;
                }
            }

            String sql =
                    "INSERT INTO admins (username, password_hash) " +
                    "VALUES (?, ?)";

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, username.trim());
                ps.setString(2, hashPin(password));

                ps.executeUpdate();

                System.out.println("Admin account created successfully!");
            }

        } catch (SQLException e) {
            System.out.println("Admin setup failed: " + e.getMessage());
        }
    }

    // ================= ADMIN LOGIN =================

    public boolean adminLogin(String username, String password) {

        if (username == null || username.trim().isEmpty()
                || password == null) {

            System.out.println("Invalid admin username or password.");
            return false;
        }

        String sql =
                "SELECT password_hash FROM admins WHERE username = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username.trim());

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next() &&
                        verifyPin(password, rs.getString("password_hash"))) {

                    System.out.println("Admin login successful!");
                    return true;
                }
            }

        } catch (SQLException e) {
            System.out.println("Admin login error: " + e.getMessage());
        }

        System.out.println("Invalid admin username or password.");
        return false;
    }

    // ================= SEARCH ACCOUNT =================

    public void searchAccount(String accountNumber) {

        if (!validAccountNumber(accountNumber)) {
            System.out.println("Invalid account number.");
            return;
        }

        String sql = "SELECT account_id, account_holder, account_number, " +
                "balance, account_status, created_at " +
                "FROM accounts WHERE account_number = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, accountNumber.trim());

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    System.out.println("\n===== CUSTOMER DETAILS =====");

                    System.out.println("Account ID: " +
                            rs.getInt("account_id"));

                    System.out.println("Holder Name: " +
                            rs.getString("account_holder"));

                    System.out.println("Account Number: " +
                            rs.getString("account_number"));

                    System.out.println("Balance: Rs. " +
                            rs.getBigDecimal("balance"));

                    System.out.println("Status: " +
                            rs.getString("account_status"));

                    System.out.println("Created At: " +
                            rs.getTimestamp("created_at"));

                } else {
                    System.out.println("Account not found.");
                }
            }

        } catch (SQLException e) {
            System.out.println("Search error: " + e.getMessage());
        }
    }

    // ================= BLOCK ACCOUNT =================

    public void blockAccount(String accountNumber) {
        updateAccountStatus(accountNumber, "BLOCKED");
    }

    // ================= UNBLOCK ACCOUNT =================

    public void unblockAccount(String accountNumber) {
        updateAccountStatus(accountNumber, "ACTIVE");
    }

    // ================= UPDATE ACCOUNT STATUS =================

    private void updateAccountStatus(
            String accountNumber, String status) {

        if (!validAccountNumber(accountNumber)) {
            System.out.println("Invalid account number.");
            return;
        }

        String sql = "UPDATE accounts SET account_status = ? " +
                "WHERE account_number = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setString(2, accountNumber.trim());

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println(
                        "Account status updated to " + status + " successfully."
                );
            } else {
                System.out.println("Account not found.");
            }

        } catch (SQLException e) {
            System.out.println("Status update error: " + e.getMessage());
        }
    }
}
