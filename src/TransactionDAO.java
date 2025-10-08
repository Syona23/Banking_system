import java.sql.*;
import java.util.*;

public class TransactionDAO {
    public void recordTransaction(int userId, String type, double amount) {
        try (Connection conn = DatabaseConn.getConnection()) {
            PreparedStatement ps = conn.prepareStatement("INSERT INTO transactions(user_id, type, amount) VALUES (?, ?, ?)");
            ps.setInt(1, userId);
            ps.setString(2, type);
            ps.setDouble(3, amount);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Transaction> getTransactionHistory(int userId) {
        List<Transaction> list = new ArrayList<>();
        try (Connection conn = DatabaseConn.getConnection()) {
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM transactions WHERE user_id = ? ORDER BY date DESC");
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Transaction(
                        rs.getInt("id"),
                        rs.getInt("user_id"),
                        rs.getString("type"),
                        rs.getDouble("amount"),
                        rs.getTimestamp("date")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Get the 5 transac
    public Stack<Transaction> getRecentFiveTransactions(int userId) {
        Stack<Transaction> recentStack = new Stack<>();
        List<Transaction> allTransactions = getTransactionHistory(userId);

        for (int i = 0; i < Math.min(5, allTransactions.size()); i++) {
            recentStack.push(allTransactions.get(i));  // Push latest into stack
        }

        return recentStack;
    }
}
