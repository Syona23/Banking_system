import java.sql.*;
import java.util.*;

public class UserDAO {
    private TransactionDAO transactionDAO = new TransactionDAO();

//    // DSA Implementations
    private Map<String, User> userCache = new HashMap<>(); // HashMap for user login cache
    private Queue<String> deletionQueue = new LinkedList<>(); // Queue for deletion requests

    private PriorityQueue<TransferRequest> transferQueue = new PriorityQueue<>(
            (a, b) -> Double.compare(b.amount, a.amount)); // PriorityQueue for large amount transfers

    // Internal Transfer Request class for PriorityQueue
    class TransferRequest {
        int senderId;
        long receiverAccount;
        double amount;

        TransferRequest(int senderId, long receiverAccount, double amount) {
            this.senderId = senderId;
            this.receiverAccount = receiverAccount;
            this.amount = amount;
        }
    }

    // Register a new user
    public boolean register(String name, String email, String password, String birthDate,
                            String address, String phoneNumber, String gender) {
        try (Connection conn = DatabaseConn.getConnection()) {
            String query = "INSERT INTO users (name, email, password, birth_date, address, phone_number, gender, account_number, balance) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, password);
            ps.setString(4, birthDate);
            ps.setString(5, address);
            ps.setString(6, phoneNumber);
            ps.setString(7, gender);
            ps.setLong(8, generateAccountNumber());
            ps.setDouble(9, 0.0);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Authenticate user login
    public User authenticate(String email, String password) {
        // Check cache first
        if (userCache.containsKey(email)) {
            User cachedUser = userCache.get(email);
            if (cachedUser.getPassword().equals(password)) {
                return cachedUser;
            }
        }

        // If not in cache, query DB
        try (Connection conn = DatabaseConn.getConnection()) {
            String query = "SELECT * FROM users WHERE email = ? AND password = ?";
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, email);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                User user = new User(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("password"),
                        rs.getString("birth_date"),
                        rs.getString("address"),
                        rs.getString("phone_number"),
                        rs.getString("gender"),
                        rs.getLong("account_number"),
                        rs.getDouble("balance")
                );
                userCache.put(email, user); // Cache it
                return user;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Generate random account number
    private long generateAccountNumber() {
        return (long) (Math.random() * 1000000000L);
    }

    // Deposit money
    public boolean deposit(int userId, double amount) {
        try (Connection conn = DatabaseConn.getConnection()) {
            String query = "UPDATE users SET balance = balance + ? WHERE id = ?";
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setDouble(1, amount);
            ps.setInt(2, userId);
            ps.executeUpdate();
            transactionDAO.recordTransaction(userId, "Deposit", amount);
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Withdraw money
    public boolean withdraw(int userId, double amount) {
        try (Connection conn = DatabaseConn.getConnection()) {
            String query = "UPDATE users SET balance = balance - ? WHERE id = ?";
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setDouble(1, amount);
            ps.setInt(2, userId);
            ps.executeUpdate();
            transactionDAO.recordTransaction(userId, "Withdrawal", amount);
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Transfer funds directly
    public boolean transferFunds(int senderId, long receiverAccount, double amount) {
        try (Connection conn = DatabaseConn.getConnection()) {
            // Deduct from sender if sufficient balance
            String query = "UPDATE users SET balance = balance - ? WHERE id = ? AND balance >= ?";
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setDouble(1, amount);
            ps.setInt(2, senderId);
            ps.setDouble(3, amount);
            int rowsAffected = ps.executeUpdate();
            if (rowsAffected > 0) {
                // Add to receiver
                query = "UPDATE users SET balance = balance + ? WHERE account_number = ?";
                ps = conn.prepareStatement(query);
                ps.setDouble(1, amount);
                ps.setLong(2, receiverAccount);
                ps.executeUpdate();
                transactionDAO.recordTransaction(senderId, "Transfer", amount);
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }



    // Update password
    public boolean updatePassword(int userId, String newPassword) {
        try (Connection conn = DatabaseConn.getConnection()) {
            String query = "UPDATE users SET password = ? WHERE id = ?";
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, newPassword);
            ps.setInt(2, userId);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Request account deletion (added to queue)
    public void requestAccountDeletion(int userId, String reason) {
        deletionQueue.add("UserID: " + userId + ", Reason: " + reason);
//        saveDeletionRequests(); // save immediately for now
    }
//
}
