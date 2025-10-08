import java.util.Scanner;
import java.util.Stack;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        UserDAO userDAO = new UserDAO();
        TransactionDAO transactionDAO = new TransactionDAO();
        User currentUser = null;
        boolean exit = false;

        System.out.println("========== Welcome to SmartBank ============");

        while (!exit) {
            if (currentUser == null) {
                System.out.println("\n1. Register a new Bank Account");
                System.out.println("2. Login into your Bank Account");
                System.out.println("3. Exit");
                System.out.print("Choose an option: ");
                int opt = sc.nextInt();

                if (opt == 1) {
                    sc.nextLine(); // consume newline
                    System.out.print("Enter your name: ");
                    String name = sc.nextLine();
                    System.out.print("Enter your email: ");
                    String email = sc.nextLine();
                    System.out.print("Set a password: ");
                    String password = sc.nextLine();
                    System.out.print("Re-type your password: ");
                    String retypepassword = sc.nextLine();

                    if (!password.equals(retypepassword)) {
                        System.out.println("Passwords do not match, Please try again.");
                    } else {
                        System.out.print("Enter your birth date (YYYY-MM-DD): ");
                        String birthDate = sc.nextLine();
                        System.out.print("Enter your address: ");
                        String address = sc.nextLine();
                        System.out.print("Enter your phone number: ");
                        String phoneNumber = sc.nextLine();
                        System.out.print("Enter your gender: ");
                        String gender = sc.nextLine();

                        if (userDAO.register(name, email, password, birthDate, address, phoneNumber, gender)) {
                            System.out.println("Registration successful!");
                        } else {
                            System.out.println("Error in registration.");
                        }
                    }
                } else if (opt == 2) {
                    System.out.print("Enter your email: ");
                    String email = sc.next();
                    System.out.print("Enter your password: ");
                    String password = sc.next();
                    currentUser = userDAO.authenticate(email, password);

                    if (currentUser != null) {
                        System.out.println("Login successful!");
                    } else {
                        System.out.println("Invalid credentials.");
                    }
                } else if (opt == 3) {
                    exit = true;
                }
            } else {
                System.out.println("\n====== Welcome, " + currentUser.name + " ======");
                System.out.println("1. Deposit");
                System.out.println("2. Withdraw");
                System.out.println("3. View Account Details");
                System.out.println("4. Transfer Funds");
                System.out.println("5. Update Password");
                System.out.println("6. Request Account Deletion");
                System.out.println("7. View Last 5 Transactions");
                // System.out.println("8. Queue Fund Transfer");
                // System.out.println("9. Process Queued Transfers (Admin)");
                System.out.println("8. Logout");
                System.out.print("Choose an option: ");
                int opt = sc.nextInt();

                if (opt == 1) {
                    System.out.print("Enter amount to deposit: ");
                    double amount = sc.nextDouble();
                    boolean success = userDAO.deposit(currentUser.id, amount);
                    if (success) {
                        currentUser.balance += amount;
                        System.out.println("Deposit successful. New balance: Rs." + currentUser.balance);
                    } else {
                        System.out.println("Deposit failed.");
                    }
                } else if (opt == 2) {
                    System.out.print("Enter the amount to withdraw: ");
                    double amount = sc.nextDouble();
                    if (amount > currentUser.balance) {
                        System.out.println("Insufficient balance.");
                    } else {
                        boolean success = userDAO.withdraw(currentUser.id, amount);
                        if (success) {
                            currentUser.balance -= amount;
                            System.out.println("Withdrawal successful. Remaining balance: Rs." + currentUser.balance);
                        } else {
                            System.out.println("Withdrawal failed.");
                        }
                    }
                } else if (opt == 3) {
                    System.out.println("\nAccount Details:");
                    System.out.println("Name: " + currentUser.name);
                    System.out.println("Email: " + currentUser.email);
                    System.out.println("Birthdate: " + currentUser.birthDate);
                    System.out.println("Address: " + currentUser.address);
                    System.out.println("Phone: " + currentUser.phoneNumber);
                    System.out.println("Gender: " + currentUser.gender);
                    System.out.println("Account Number: " + currentUser.accountNumber);
                    System.out.println("Balance: Rs." + currentUser.balance);
                } else if (opt == 4) {
                    System.out.print("Enter the receiver's account number: ");
                    long receiverAcc = sc.nextLong();
                    System.out.print("Enter amount to transfer: ");
                    double transferAmount = sc.nextDouble();
                    boolean success = userDAO.transferFunds(currentUser.id, receiverAcc, transferAmount);
                    if (success) {
                        currentUser.balance -= transferAmount;
                        System.out.println("Transfer successful.");
                    } else {
                        System.out.println("Transfer failed.");
                    }
                } else if (opt == 5) {
                    sc.nextLine();
                    System.out.print("Enter new password: ");
                    String newPassword = sc.nextLine();
                    boolean success = userDAO.updatePassword(currentUser.id, newPassword);
                    if (success) {
                        System.out.println("Password updated successfully.");
                    } else {
                        System.out.println("Password update failed.");
                    }
                } else if (opt == 6) {
                    sc.nextLine(); // consume leftover newline
                    System.out.print("Enter reason for account deletion: ");
                    String reason = sc.nextLine();
                    // userDAO.requestAccountDeletion(currentUser.id, reason);
                    System.out.println("✅ Your deletion request has been sent to admin.");
                } else if (opt == 7) {
                    Stack<Transaction> recent = transactionDAO.getRecentFiveTransactions(currentUser.id);
                    System.out.println("\nYour 5 Most Recent Transactions:");
                    while (!recent.isEmpty()) {
                        Transaction t = recent.pop();
                        System.out.println(t.getDate() + " | " + t.getType() + " | ₹" + t.getAmount());
                    }
                    // } else if (opt == 8) {
                    //     System.out.print("Enter receiver's account number: ");
                    //     long recvAcc = sc.nextLong();
                    //     System.out.print("Enter amount to transfer: ");
                    //     double amount = sc.nextDouble();
                    //     userDAO.queueTransfer(currentUser.id, recvAcc, amount);
                    //     System.out.println("✅ Transfer queued successfully.");
                    // } else if (opt == 9) {
                    //     userDAO.processQueuedTransfers();
                } else if (opt == 8) {
                    currentUser = null;
                    System.out.println("Logged out successfully.");
                } else {
                    System.out.println("Invalid option.");
                }
            }
        }

        sc.close();
        System.out.println("\nThank you for using SmartBank!");
    }
}
