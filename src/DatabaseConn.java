import java.sql.*;

public class DatabaseConn {
    private static final String URL = "jdbc:mysql://localhost:3306/smartbank";
    private static final String USER = "root";
    private static final String PASSWORD = "2310991062";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
