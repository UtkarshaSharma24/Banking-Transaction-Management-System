
import java.util.Scanner;
import java.math.BigDecimal;

public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        BankingService bank = new BankingService();

        bank.setupAdmin("admin", "Admin@123");

        while (true) {

            System.out.println("\n===== BANKING MANAGEMENT SYSTEM =====");
            System.out.println("1. Create New Account");
            System.out.println("2. Customer Login");
            System.out.println("3. Admin Login");
            System.out.println("4. Exit");
            System.out.print("Enter your choice: ");

            int choice;

            try {
                choice = Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Enter a valid choice.");
                continue;
            }

            switch (choice) {

                case 1:
                    System.out.print("Enter Account Holder Name: ");
                    String name = sc.nextLine();

                    System.out.print("Enter Account Number: ");
                    String accountNumber = sc.nextLine();

                    System.out.print("Create 4-digit PIN: ");
                    String pin = sc.nextLine();

                    bank.createAccount(name, accountNumber, pin);
                    break;

                case 2:
                    System.out.print("Enter Account Number: ");
                    String loginAccount = sc.nextLine();

                    System.out.print("Enter PIN: ");
                    String loginPin = sc.nextLine();

                    if (bank.login(loginAccount, loginPin)) {

                        boolean loggedIn = true;

                        while (loggedIn) {

                            System.out.println("\n===== CUSTOMER DASHBOARD =====");
                            System.out.println("1. Deposit Money");
                            System.out.println("2. Withdraw Money");
                            System.out.println("3. Transfer Money");
                            System.out.println("4. Check Balance");
                            System.out.println("5. Transaction History");
                            System.out.println("6. Change PIN");
                            System.out.println("7. Mini Statement");
                            System.out.println("8. Logout");

                            System.out.print("Enter your choice: ");

                            int option;

                            try {
                                option = Integer.parseInt(sc.nextLine());
                            } catch (NumberFormatException e) {
                                System.out.println("Invalid choice.");
                                continue;
                            }

                            try {

                                switch (option) {

                                    case 1:
                                        System.out.print("Enter Amount: ");
                                        BigDecimal depositAmount =
                                            new BigDecimal(sc.nextLine());

                                        bank.deposit(loginAccount, depositAmount);
                                        break;

                                    case 2:
                                        System.out.print("Enter Amount: ");
                                        BigDecimal withdrawAmount =
                                            new BigDecimal(sc.nextLine());

                                        bank.withdraw(loginAccount, withdrawAmount);
                                        break;

                                    case 3:
                                        System.out.print("Enter Receiver Account Number: ");
                                        String receiver = sc.nextLine();

                                        System.out.print("Enter Amount: ");
                                        BigDecimal transferAmount =
                                            new BigDecimal(sc.nextLine());

                                        bank.transfer(
                                            loginAccount,
                                            receiver,
                                            transferAmount
                                        );
                                        break;

                                    case 4:
                                        bank.checkBalance(loginAccount);
                                        break;

                                    case 5:
                                        bank.transactionHistory(loginAccount);
                                        break;

                                    case 6:
                                        System.out.print("Enter Current PIN: ");
                                        String currentPin = sc.nextLine();

                                        System.out.print("Enter New 4-digit PIN: ");
                                        String newPin = sc.nextLine();

                                        System.out.print("Confirm New PIN: ");
                                        String confirmPin = sc.nextLine();

                                        if (newPin.equals(confirmPin)) {
                                            bank.changePin(
                                                loginAccount,
                                                currentPin,
                                                newPin
                                            );
                                        } else {
                                            System.out.println(
                                                "PIN confirmation does not match."
                                            );
                                        }
                                        break;

                                    case 7:
                                        bank.miniStatement(loginAccount);
                                        break;

                                    case 8:
                                        loggedIn = false;
                                        System.out.println("Customer logged out successfully.");
                                        break;

                                    default:
                                        System.out.println("Invalid choice.");
                                }

                            } catch (NumberFormatException e) {
                                System.out.println("Please enter a valid amount.");
                            }
                        }
                    }
                    break;

                case 3:
                    System.out.println("\n===== ADMIN LOGIN =====");

                    System.out.print("Enter Admin Username: ");
                    String adminUsername = sc.nextLine();

                    System.out.print("Enter Admin Password: ");
                    String adminPassword = sc.nextLine();

                    if (bank.adminLogin(adminUsername, adminPassword)) {

                        boolean adminLoggedIn = true;

                        while (adminLoggedIn) {

                            System.out.println("\n===== ADMIN DASHBOARD =====");
                            System.out.println("1. Banking Statistics");
                            System.out.println("2. View All Accounts");
                            System.out.println("3. Search Customer Account");
                            System.out.println("4. Block Account");
                            System.out.println("5. Unblock Account");
                            System.out.println("6. Logout");

                            System.out.print("Enter your choice: ");

                            int adminChoice;

                            try {
                                adminChoice = Integer.parseInt(sc.nextLine());
                            } catch (NumberFormatException e) {
                                System.out.println("Invalid choice.");
                                continue;
                            }

                            switch (adminChoice) {

                                case 1:
                                    bank.adminDashboard();
                                    break;

                                case 2:
                                    bank.displayAllAccounts();
                                    break;

                                case 3:
                                    System.out.print("Enter Account Number: ");
                                    bank.searchAccount(sc.nextLine());
                                    break;

                                case 4:
                                    System.out.print("Enter Account Number to Block: ");
                                    bank.blockAccount(sc.nextLine());
                                    break;

                                case 5:
                                    System.out.print("Enter Account Number to Unblock: ");
                                    bank.unblockAccount(sc.nextLine());
                                    break;

                                case 6:
                                    adminLoggedIn = false;
                                    System.out.println("Admin logged out successfully.");
                                    break;

                                default:
                                    System.out.println("Invalid choice.");
                            }
                        }
                    }
                    break;

                case 4:
                    System.out.println("Thank you for using our Banking System!");
                    sc.close();
                    return;

                default:
                    System.out.println("Invalid choice.");
            }
        }
    }
}
