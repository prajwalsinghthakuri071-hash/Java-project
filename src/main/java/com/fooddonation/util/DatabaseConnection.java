package com.fooddonation.util;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Singleton Database Connection Manager.
 */
public class DatabaseConnection {

    // Volatile for double-checked locking
    private static volatile DatabaseConnection instance;

    private String dbUrl;
    private String dbUser;
    private String dbPassword;

    /**
     * Private constructor - Singleton pattern.
     */
    private DatabaseConnection() {
        // H2 in-memory embedded database: zero-configuration, zero file lock issues
        this.dbUrl = "jdbc:h2:mem:fooddonation;DB_CLOSE_DELAY=-1";
        this.dbUser = "sa";
        this.dbPassword = "";
    }

    /**
     * Thread-safe Singleton instance retrieval using double-checked locking.
     */
    public static DatabaseConnection getInstance() {
        if (instance == null) {
            synchronized (DatabaseConnection.class) {
                if (instance == null) {
                    instance = new DatabaseConnection();
                }
            }
        }
        return instance;
    }

    /**
     * Configure database connection parameters.
     */
    public void configure(String url, String user, String password) {
        this.dbUrl = url;
        this.dbUser = user;
        this.dbPassword = password;
    }

    /**
     * Get a JDBC connection.
     */
    public Connection getConnection() throws SQLException {
        try {
            // Load JDBC Driver (Type 4 - Thin Driver)
            Class.forName("org.h2.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("H2 JDBC Driver not found", e);
        }
        return DriverManager.getConnection(dbUrl, dbUser, dbPassword);
    }

    /**
     * Initialize the database schema by running the SQL script.
     */
    public void initializeDatabase() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             InputStream is = getClass().getClassLoader().getResourceAsStream("db/schema.sql")) {

            if (is != null) {
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
                    StringBuilder sql = new StringBuilder();
                    String line;

                    while ((line = reader.readLine()) != null) {
                        String trimmed = line.trim();
                        if (trimmed.startsWith("--") || trimmed.isEmpty()) {
                            continue;
                        }
                        sql.append(line).append("\n");

                        if (trimmed.endsWith(";")) {
                            String query = sql.toString().trim();
                            if (!query.isEmpty()) {
                                stmt.execute(query);
                            }
                            sql.setLength(0); // Clear StringBuilder
                        }
                    }
                }
                System.out.println("[DB] Database initialized successfully.");
            } else {
                System.err.println("[DB] schema.sql not found on classpath!");
            }
        } catch (Exception e) {
            System.err.println("[DB] Error initializing database: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Close a connection safely.
     */
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                System.err.println("[DB] Error closing connection: " + e.getMessage());
            }
        }
    }
}
