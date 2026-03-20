package application;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseHandler {
    
    private static final String URL = "jdbc:mysql://127.0.0.1:3306/food_system?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "root";
    
    
    private static final String PASS = "admin123"; 

    public static Connection getConnection() throws SQLException {
        try {
           
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASS);
        } catch (ClassNotFoundException e) {
            throw new SQLException("JDBC Driver not found! Check your Build Path.", e);
        }
    }

   
    public static void main(String[] args) {
        try (Connection conn = getConnection()) {
            if (conn != null) {
                System.out.println("✅ CONNECTION SUCCESSFUL!");
                System.out.println("The 'food_system' database is now ready for Hamro Cafe.");
            }
        } catch (SQLException e) {
            System.err.println("❌ STILL FAILED: " + e.getMessage());
        }
    }
}