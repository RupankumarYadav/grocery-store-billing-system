package com.grocery.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Creates the JDBC connection to the MySQL database.
 * Uses the Singleton idea so that only one connection is shared.
 */
public final class DBConnection {
    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String URL    = "jdbc:mysql://localhost:3306/grocery_db";
    private static final String USER   = "root";
    private static final String PASS   = "your_password";

    private static Connection connection;

    private DBConnection() { }          // no objects of this class

    public static synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                Class.forName(DRIVER);                       // Step 1: load driver
            } catch (ClassNotFoundException e) {
                throw new SQLException("MySQL JDBC Driver not found", e);
            }
            connection = DriverManager.getConnection(URL, USER, PASS); // Step 2
        }
        return connection;
    }
}
