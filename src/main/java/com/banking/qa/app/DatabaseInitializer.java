package com.banking.qa.app;

import com.banking.qa.utils.ConfigReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HexFormat;

/**
 * Initializes the MySQL 8 `banking_qa` schema and seeds deterministic test data on suite startup.
 */
public final class DatabaseInitializer {

    private static final Logger LOG = LogManager.getLogger(DatabaseInitializer.class);

    private DatabaseInitializer() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                ConfigReader.getDbUrl(),
                ConfigReader.getDbUser(),
                ConfigReader.getDbPassword()
        );
    }

    /**
     * Creates all normalized banking tables if they do not already exist.
     */
    public static void initializeSchema() {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS users (
                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                        email VARCHAR(120) NOT NULL UNIQUE,
                        password_hash VARCHAR(64) NOT NULL,
                        full_name VARCHAR(120) NOT NULL,
                        role VARCHAR(30) NOT NULL DEFAULT 'ADMIN',
                        created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
                    ) ENGINE=InnoDB
                    """);

            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS customers (
                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                        full_name VARCHAR(120) NOT NULL,
                        email VARCHAR(120) NOT NULL UNIQUE,
                        phone VARCHAR(30) NOT NULL,
                        created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
                    ) ENGINE=InnoDB
                    """);

            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS accounts (
                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                        account_number VARCHAR(20) NOT NULL UNIQUE,
                        customer_id BIGINT NOT NULL,
                        account_type VARCHAR(20) NOT NULL,
                        balance DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
                        daily_limit DECIMAL(15, 2) NOT NULL DEFAULT 25000.00,
                        status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
                        created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        CONSTRAINT fk_accounts_customer FOREIGN KEY (customer_id)
                            REFERENCES customers(id) ON DELETE CASCADE
                    ) ENGINE=InnoDB
                    """);

            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS transactions (
                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                        reference_id VARCHAR(40) NOT NULL UNIQUE,
                        from_account VARCHAR(20) NULL,
                        to_account VARCHAR(20) NOT NULL,
                        amount DECIMAL(15, 2) NOT NULL,
                        status VARCHAR(20) NOT NULL,
                        failure_reason VARCHAR(255) NULL,
                        created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
                    ) ENGINE=InnoDB
                    """);

            LOG.info("Verified MySQL schema 'banking_qa' tables successfully.");
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to initialize MySQL schema: " + e.getMessage(), e);
        }
    }

    /**
     * Truncates all tables and seeds deterministic baseline data for repeatable execution.
     */
    public static synchronized void resetAndSeedData() {
        initializeSchema();
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("SET FOREIGN_KEY_CHECKS = 0");
                stmt.execute("TRUNCATE TABLE transactions");
                stmt.execute("TRUNCATE TABLE accounts");
                stmt.execute("TRUNCATE TABLE customers");
                stmt.execute("TRUNCATE TABLE users");
                stmt.execute("SET FOREIGN_KEY_CHECKS = 1");

                insertUser(conn, "admin@neobank.test", sha256("Bank@123"), "NeoBank QA Admin", "ADMIN");

                long c1 = insertCustomer(conn, "Aarav Sharma", "aarav.sharma@neobank.test", "+91-9810011001");
                long c2 = insertCustomer(conn, "Priya Nair", "priya.nair@neobank.test", "+91-9810011002");
                long c3 = insertCustomer(conn, "Vikram Mehta", "vikram.mehta@neobank.test", "+91-9810011003");
                long c4 = insertCustomer(conn, "Rohan Verma", "rohan.verma@neobank.test", "+91-9810022001");
                long c5 = insertCustomer(conn, "Ananya Iyer", "ananya.iyer@neobank.test", "+91-9810022002");

                insertAccount(conn, "ACC1001", c1, "SAVINGS", "50000.00", "25000.00", "ACTIVE");
                insertAccount(conn, "ACC1002", c2, "CURRENT", "15000.00", "25000.00", "ACTIVE");
                insertAccount(conn, "ACC1003", c3, "SAVINGS", "25000.00", "10000.00", "FROZEN");

                // Dedicated isolated pair for parallel FundTransferE2ETest execution
                insertAccount(conn, "ACC2001", c4, "SAVINGS", "50000.00", "25000.00", "ACTIVE");
                insertAccount(conn, "ACC2002", c5, "CURRENT", "15000.00", "25000.00", "ACTIVE");

                insertSeedTransaction(conn, "TXN-SEED-1001", "OPENING", "ACC1001", "50000.00");
                insertSeedTransaction(conn, "TXN-SEED-1002", "OPENING", "ACC1002", "15000.00");
                insertSeedTransaction(conn, "TXN-SEED-1003", "OPENING", "ACC1003", "25000.00");
                insertSeedTransaction(conn, "TXN-SEED-2001", "OPENING", "ACC2001", "50000.00");
                insertSeedTransaction(conn, "TXN-SEED-2002", "OPENING", "ACC2002", "15000.00");

                conn.commit();
                LOG.info("Database reset and deterministic seed data applied successfully.");
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to reset and seed MySQL database: " + e.getMessage(), e);
        }
    }

    public static String sha256(String raw) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(raw.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm unavailable", e);
        }
    }

    private static void insertUser(Connection conn, String email, String hash, String name, String role)
            throws SQLException {
        String sql = "INSERT INTO users (email, password_hash, full_name, role) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, hash);
            ps.setString(3, name);
            ps.setString(4, role);
            ps.executeUpdate();
        }
    }

    private static long insertCustomer(Connection conn, String fullName, String email, String phone)
            throws SQLException {
        String sql = "INSERT INTO customers (full_name, email, phone) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, fullName);
            ps.setString(2, email);
            ps.setString(3, phone);
            ps.executeUpdate();
            try (var keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
                throw new SQLException("Failed to obtain generated customer ID.");
            }
        }
    }

    private static void insertAccount(Connection conn, String accountNumber, long customerId,
                                      String accountType, String balance, String dailyLimit, String status)
            throws SQLException {
        String sql = """
                INSERT INTO accounts (account_number, customer_id, account_type, balance, daily_limit, status)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            ps.setLong(2, customerId);
            ps.setString(3, accountType);
            ps.setBigDecimal(4, new java.math.BigDecimal(balance));
            ps.setBigDecimal(5, new java.math.BigDecimal(dailyLimit));
            ps.setString(6, status);
            ps.executeUpdate();
        }
    }

    private static void insertSeedTransaction(Connection conn, String refId, String fromAccount,
                                              String toAccount, String amount) throws SQLException {
        String sql = """
                INSERT INTO transactions (reference_id, from_account, to_account, amount, status, failure_reason)
                VALUES (?, ?, ?, ?, 'SUCCESS', NULL)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, refId);
            ps.setString(2, fromAccount);
            ps.setString(3, toAccount);
            ps.setBigDecimal(4, new java.math.BigDecimal(amount));
            ps.executeUpdate();
        }
    }
}
