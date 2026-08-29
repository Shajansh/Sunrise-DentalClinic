package com.sunrisedental.pattern;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * SINGLETON DESIGN PATTERN
 *
 * A single DatabaseConnection manager is used by the application.
 * Each call to getConnection() returns a fresh JDBC Connection.
 *
 * This is important because DAO methods use try-with-resources and close
 * their Connection after each operation. Sharing one physical Connection
 * across nested DAO calls would close an outer ResultSet unexpectedly.
 */
public final class DatabaseConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/sunrise_dental_clinic"
            + "?useSSL=false"
            + "&allowPublicKeyRetrieval=true"
            + "&serverTimezone=Asia/Colombo";

    private static final String USER = "root";
    private static final String PASSWORD =
        System.getenv("SUNRISE_DB_PASSWORD");

    // One singleton manager instance.
    private static final DatabaseConnection INSTANCE =
            new DatabaseConnection();


    private DatabaseConnection() {

        try {

            Class.forName(
                    "com.mysql.cj.jdbc.Driver"
            );

        } catch (ClassNotFoundException e) {

            throw new ExceptionInInitializerError(
                    "MySQL JDBC Driver not found. Check mysql-connector-j JAR."
            );
        }
    }


    public static DatabaseConnection getInstance() {
        return INSTANCE;
    }


    /**
     * Compatibility method used by the existing DAO classes.
     * Returns a NEW physical JDBC connection for each DAO operation.
     */
    public static Connection getConnection()
            throws SQLException {

        return INSTANCE.openConnection();
    }


    private Connection openConnection()
            throws SQLException {

        return DriverManager.getConnection(
                URL,
                USER,
                PASSWORD
        );
    }
}