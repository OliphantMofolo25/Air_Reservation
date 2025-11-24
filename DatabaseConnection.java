package oop_2.maluti_airline;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    // Database configuration
    private static final String URL = "jdbc:postgresql://localhost:5432/maluti_airline";
    private static final String USER = "postgres";
    private static final String PASSWORD = "Mofolo@1125";

    // REMOVED static connection - create new connection each time
    // private static Connection connection;

    private DatabaseConnection() { }

    /**
     * Creates a NEW database connection for each operation
     * This ensures auto-commit is enabled and no transaction conflicts
     */
    public static Connection getConnection() {
        try {
            Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);

            // CRITICAL: Ensure auto-commit is enabled
            connection.setAutoCommit(true);

            System.out.println("Connected to PostgreSQL database successfully!");
            return connection;

        } catch (SQLException e) {
            System.err.println("❌ Error connecting to PostgreSQL database:");
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Closes the database connection properly
     */
    public static void closeConnection(Connection connection) {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("❌ Error closing database connection:");
            e.printStackTrace();
        }
    }

    /**
     * Quick test to verify connection independently.
     */
    public static void main(String[] args) {
        Connection testConnection = DatabaseConnection.getConnection();

        if (testConnection != null) {
            System.out.println("✅ Connection test passed!");
            DatabaseConnection.closeConnection(testConnection);
        } else {
            System.out.println("❌ Connection test failed!");
        }
    }
}