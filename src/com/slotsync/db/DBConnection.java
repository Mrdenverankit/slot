package com.slotsync.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Centralized JDBC connection factory.
 * Update URL / USER / PASS to match your local MySQL instance.
 */
public class DBConnection {

    private static final String URL  = "jdbc:mysql://localhost:3306/slotsync_system";
    private static final String USER = "root";
    private static final String PASS = "A@887703an";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("MySQL JDBC Driver not found. Add mysql-connector-j to classpath.", e);
        }
    }

    public static Connection get() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    private DBConnection() {}
}
