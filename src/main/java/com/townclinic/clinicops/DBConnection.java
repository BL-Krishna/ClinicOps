package com.townclinic.clinicops;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Singleton JDBC connection manager for ClinicOps.
 * Provides a single shared Connection to the clinicops_db MySQL database.
 */
public class DBConnection {

    private static final Logger logger = LogManager.getLogger(DBConnection.class);

    private static final String DB_URL  = "jdbc:mysql://localhost:3306/clinicops_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String DB_USER = "clinicops_user";
    private static final String DB_PASS = "clinicops_pass";

    private static DBConnection instance;
    private Connection connection;

    /**
     * Private constructor — opens the JDBC connection.
     */
    private DBConnection() {
        try {
            this.connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
            logger.info("Database connection established successfully.");
        } catch (SQLException e) {
            logger.error("Failed to connect to database: " + e.getMessage());
            throw new RuntimeException("Could not connect to MySQL database. Ensure MySQL is running and schema.sql has been executed.", e);
        }
    }

    /**
     * Returns the singleton DBConnection instance.
     * Thread-safe via synchronized.
     *
     * @return DBConnection instance.
     */
    public static synchronized DBConnection getInstance() {
        if (instance == null || isConnectionClosed()) {
            instance = new DBConnection();
        }
        return instance;
    }

    /**
     * Returns the underlying JDBC Connection.
     *
     * @return active java.sql.Connection
     */
    public Connection getConnection() {
        return connection;
    }

    /**
     * Checks if the current connection is closed or null.
     */
    private static boolean isConnectionClosed() {
        try {
            return instance == null || instance.connection == null || instance.connection.isClosed();
        } catch (SQLException e) {
            return true;
        }
    }

    /**
     * Closes the JDBC connection gracefully.
     */
    public static void close() {
        if (instance != null && !isConnectionClosed()) {
            try {
                instance.connection.close();
                logger.info("Database connection closed.");
            } catch (SQLException e) {
                logger.error("Error closing database connection: " + e.getMessage());
            }
        }
    }
}
