package com.moviebooking.config;

import org.apache.commons.dbcp2.BasicDataSource;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Database Configuration and Connection Pool Manager
 * Implements JDBC Template pattern for database operations
 */
public class DatabaseConfig {
    private static DatabaseConfig instance;
    private BasicDataSource dataSource;

    // Database Configuration
    private static final String DB_URL = "jdbc:mysql://localhost:3306/movie_booking_db?useSSL=false&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = ""; // No password set for local MySQL
    private static final String DB_DRIVER = "com.mysql.cj.jdbc.Driver";

    // Connection Pool Configuration
    private static final int INITIAL_SIZE = 5;
    private static final int MAX_TOTAL = 20;
    private static final int MAX_IDLE = 10;
    private static final int MIN_IDLE = 5;

    private DatabaseConfig() {
        initializeDataSource();
    }

    /**
     * Singleton pattern to get DatabaseConfig instance
     */
    public static synchronized DatabaseConfig getInstance() {
        if (instance == null) {
            instance = new DatabaseConfig();
        }
        return instance;
    }

    /**
     * Initialize Apache DBCP2 DataSource with connection pooling
     */
    private void initializeDataSource() {
        dataSource = new BasicDataSource();
        dataSource.setDriverClassName(DB_DRIVER);
        dataSource.setUrl(DB_URL);
        dataSource.setUsername(DB_USER);
        dataSource.setPassword(DB_PASSWORD);

        // Connection Pool Settings
        dataSource.setInitialSize(INITIAL_SIZE);
        dataSource.setMaxTotal(MAX_TOTAL);
        dataSource.setMaxIdle(MAX_IDLE);
        dataSource.setMinIdle(MIN_IDLE);

        // Connection validation
        dataSource.setValidationQuery("SELECT 1");
        dataSource.setTestOnBorrow(true);
        dataSource.setTestWhileIdle(true);

        // Connection timeout
        dataSource.setMaxWaitMillis(10000);
    }

    /**
     * Get DataSource for connection pooling
     */
    public DataSource getDataSource() {
        return dataSource;
    }

    /**
     * Get a connection from the pool
     */
    public Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    /**
     * Close the connection pool
     */
    public void closeDataSource() {
        try {
            if (dataSource != null) {
                dataSource.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
