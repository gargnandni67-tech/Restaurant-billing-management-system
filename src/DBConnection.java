import java.sql.*;

public class DBConnection {

    public static Connection getConnection()
            throws SQLException {

        return DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/restaurant_db",
                "root",
                System.getenv("RESTAURANT_DB_PASSWORD")
        );
    }

    public static void main(String[] args) {

        try (Connection con = getConnection()) {

            System.out.println("Database connected successfully!");

        } catch (SQLException e) {

            System.out.println("Connection failed!");
            System.out.println(e.getMessage());
        }
    }
}