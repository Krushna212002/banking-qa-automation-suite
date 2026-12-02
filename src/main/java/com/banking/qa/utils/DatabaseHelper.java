package com.banking.qa.utils;

import com.banking.qa.app.DatabaseInitializer;
import io.qameta.allure.Allure;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import java.util.Set;

/**
 * Thread-safe JDBC verification helper using PreparedStatements and attaching SQL audit summaries to Allure.
 */
public final class DatabaseHelper {

    private static final Logger LOG = LogManager.getLogger(DatabaseHelper.class);
    private static final Set<String> ALLOWED_TABLES = Set.of("users", "customers", "accounts", "transactions");

    public record JoinedAccountRecord(String accountNumber, String customerName, String email,
                                      String accountType, BigDecimal balance, String status,
                                      String latestReferenceId, BigDecimal latestTxAmount) {
    }

    public record AccountLedgerAggregation(String accountNumber, BigDecimal totalAmount, int transactionCount) {
    }

    private DatabaseHelper() {
    }

    /**
     * SELECT ... WHERE query returning current account balance.
     */
    public static BigDecimal getAccountBalance(String accountNumber) {
        String sql = "SELECT balance FROM accounts WHERE account_number = ?";
        try (Connection conn = DatabaseInitializer.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    BigDecimal balance = rs.getBigDecimal("balance");
                    attachSqlEvidence("SQL Balance Check: " + accountNumber,
                            sql + " [" + accountNumber + "] => balance=" + balance);
                    return balance;
                }
                throw new IllegalStateException("Account not found in DB: " + accountNumber);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("DB error querying balance for " + accountNumber, e);
        }
    }

    /**
     * SELECT ... WHERE query returning account status (ACTIVE/FROZEN).
     */
    public static String getAccountStatus(String accountNumber) {
        String sql = "SELECT status FROM accounts WHERE account_number = ?";
        try (Connection conn = DatabaseInitializer.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("status");
                }
                throw new IllegalStateException("Account not found in DB: " + accountNumber);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("DB error querying status for " + accountNumber, e);
        }
    }

    /**
     * INNER JOIN query spanning customers, accounts, and transactions by customer email.
     */
    public static Optional<JoinedAccountRecord> getJoinedCustomerAccountByEmail(String email) {
        String sql = """
                SELECT a.account_number, c.full_name, c.email, a.account_type, a.balance, a.status,
                       t.reference_id, t.amount
                FROM customers c
                INNER JOIN accounts a ON a.customer_id = c.id
                INNER JOIN transactions t ON t.to_account = a.account_number
                WHERE c.email = ?
                ORDER BY t.id DESC
                LIMIT 1
                """;
        try (Connection conn = DatabaseInitializer.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim().toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    JoinedAccountRecord rec = new JoinedAccountRecord(
                            rs.getString("account_number"),
                            rs.getString("full_name"),
                            rs.getString("email"),
                            rs.getString("account_type"),
                            rs.getBigDecimal("balance"),
                            rs.getString("status"),
                            rs.getString("reference_id"),
                            rs.getBigDecimal("amount")
                    );
                    attachSqlEvidence("SQL INNER JOIN Verification: " + email,
                            "Email=" + email + ", Account=" + rec.accountNumber()
                                    + ", Type=" + rec.accountType() + ", Balance=" + rec.balance()
                                    + ", Ref=" + rec.latestReferenceId());
                    return Optional.of(rec);
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("DB error executing INNER JOIN for " + email, e);
        }
    }

    /**
     * GROUP BY query returning total successful debits and transaction count for a source account.
     */
    public static AccountLedgerAggregation getTotalDebitsByAccount(String accountNumber) {
        String sql = """
                SELECT from_account, COALESCE(SUM(amount), 0.00) AS total_amount, COUNT(*) AS tx_count
                FROM transactions
                WHERE from_account = ? AND status = 'SUCCESS'
                GROUP BY from_account
                """;
        try (Connection conn = DatabaseInitializer.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    AccountLedgerAggregation agg = new AccountLedgerAggregation(
                            rs.getString("from_account"),
                            rs.getBigDecimal("total_amount"),
                            rs.getInt("tx_count")
                    );
                    attachSqlEvidence("SQL GROUP BY Debits: " + accountNumber,
                            "Account=" + accountNumber + ", TotalDebits=" + agg.totalAmount()
                                    + ", SuccessfulDebitCount=" + agg.transactionCount());
                    return agg;
                }
                return new AccountLedgerAggregation(accountNumber, BigDecimal.ZERO.setScale(2), 0);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("DB error executing GROUP BY debits for " + accountNumber, e);
        }
    }

    /**
     * GROUP BY query returning total successful credits and transaction count for a destination account.
     */
    public static AccountLedgerAggregation getTotalCreditsByAccount(String accountNumber) {
        String sql = """
                SELECT to_account, COALESCE(SUM(amount), 0.00) AS total_amount, COUNT(*) AS tx_count
                FROM transactions
                WHERE to_account = ? AND status = 'SUCCESS'
                GROUP BY to_account
                """;
        try (Connection conn = DatabaseInitializer.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    AccountLedgerAggregation agg = new AccountLedgerAggregation(
                            rs.getString("to_account"),
                            rs.getBigDecimal("total_amount"),
                            rs.getInt("tx_count")
                    );
                    attachSqlEvidence("SQL GROUP BY Credits: " + accountNumber,
                            "Account=" + accountNumber + ", TotalCredits=" + agg.totalAmount()
                                    + ", SuccessfulCreditCount=" + agg.transactionCount());
                    return agg;
                }
                return new AccountLedgerAggregation(accountNumber, BigDecimal.ZERO.setScale(2), 0);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("DB error executing GROUP BY credits for " + accountNumber, e);
        }
    }

    /**
     * Row count check for whitelisted tables.
     */
    public static int getRowCount(String tableName) {
        if (!ALLOWED_TABLES.contains(tableName)) {
            throw new IllegalArgumentException("Disallowed table name: " + tableName);
        }
        String sql = "SELECT COUNT(*) FROM " + tableName;
        try (Connection conn = DatabaseInitializer.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            int count = rs.getInt(1);
            attachSqlEvidence("SQL Row Count: " + tableName, tableName + " row_count=" + count);
            return count;
        } catch (SQLException e) {
            throw new IllegalStateException("DB error counting rows in " + tableName, e);
        }
    }

    public static int countCustomersByEmail(String email) {
        String sql = "SELECT COUNT(*) FROM customers WHERE email = ?";
        try (Connection conn = DatabaseInitializer.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim().toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("DB error counting customer email " + email, e);
        }
    }

    private static void attachSqlEvidence(String name, String content) {
        LOG.info("[JDBC] {} -> {}", name, content);
        try {
            Allure.addAttachment(name, "text/plain", content);
        } catch (Exception ignored) {
            // Safe when invoked outside active Allure test lifecycle
        }
    }
}
