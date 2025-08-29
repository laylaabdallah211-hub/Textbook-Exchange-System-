package model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/textbook_exchange?"
        + "useSSL=false&"
        + "allowPublicKeyRetrieval=true&"
        + "serverTimezone=UTC";
    private static final String USER = "textbook_user"; // Use the dedicated user
    private static final String PASSWORD = "user_password"; // Match your created password

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("Connecting with credentials: " + USER + "/" + PASSWORD);
            Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("Connection successful!");
            return conn;
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL Driver not found");
        }
    }
}