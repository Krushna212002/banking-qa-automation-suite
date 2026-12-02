package com.banking.qa.utils;

import com.banking.qa.db.DatabaseConnectionFactory;
import io.qameta.allure.Attachment;

import java.math.BigDecimal;
import java.sql.*;
import java.util.*;

/**
 * JDBC verification helper for asserting MySQL state after UI operations,
 * including SELECT, INNER JOIN, GROUP BY aggregations, and Allure SQL evidence attachments.
 */
public final class DatabaseHelper {

    private DatabaseHelper() {
    }

    public static BigDecimal getAccountBalance(String accountNumber) {
        String sql = "SELECT balance FROM accounts WHERE account_number = ?";
        try (Connection conn = DatabaseConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal("balance");
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error querying balance for " + accountNumber, e);
        }
        throw new IllegalStateException("Account not found in MySQL: " + accountNumber);
    }

    public static String getAccountStatus(String accountNumber) {
        String sql = "SELECT status FROM accounts WHERE account_number = ?";
        try (Connection conn = DatabaseConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("status");
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error querying status for " + accountNumber, e);
        }
        return null;
    }

    public static Map<String, String> getCustomerAccountByEmail(String email) {
        String sql = """
                SELECT c.customer_code, c.full_name, c.email, c.city,
                       a.account_number, a.account_type, a.balance, a.status
                FROM customers c
                INNER JOIN accounts a ON c.id = a.customer_id
                WHERE LOWER(c.email) = ?
                """;
        try (Connection conn = DatabaseConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Map<String, String> row = new LinkedHashMap<>();
                    row.put("customer_code", rs.getString("customer_code"));
                    row.put("full_name", rs.getString("full_name"));
                    row.put("email", rs.getString("email"));
                    row.put("city", rs.getString("city"));
                    row.put("account_number", rs.getString("account_number"));
                    row.put("account_type", rs.getString("account_type"));
                    row.put("balance", rs.getBigDecimal("balance").toPlainString());
                    row.put("status", rs.getString("status"));
                    attachSqlEvidence("Customer-Account INNER JOIN Verification", sql + "\n-> " + row);
                    return row;
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error joining customer and account for " + email, e);
        }
        return Collections.emptyMap();
    }

    public static Map<String, BigDecimal> getLiquidityByAccountType() {
        String sql = "SELECT account_type, SUM(balance) AS total_balance FROM accounts GROUP BY account_type";
        Map<String, BigDecimal> map = new LinkedHashMap<>();
        try (Connection conn = DatabaseConnectionFactory.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                map.put(rs.getString("account_type"), rs.getBigDecimal("total_balance"));
            }
            attachSqlEvidence("Account Liquidity GROUP BY Evidence", sql + "\n-> " + map);
            return map;
        } catch (SQLException e) {
            throw new IllegalStateException("Error running GROUP BY liquidity check", e);
        }
    }

    public static int countRows(String table) {
        String sql = "SELECT COUNT(*) FROM " + table;
        try (Connection conn = DatabaseConnectionFactory.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Error counting rows in " + table, e);
        }
    }

    public static String getLatestLoanNumberForApplicant(String applicantEmail) {
        String sql = "SELECT loan_number FROM loans WHERE LOWER(applicant_email) = ? ORDER BY id DESC LIMIT 1";
        try (Connection conn = DatabaseConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, applicantEmail.toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("loan_number") : null;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error fetching latest loan for " + applicantEmail, e);
        }
    }

    public static Map<String, String> getLoanDetails(String loanNumber) {
        String sql = "SELECT loan_number, applicant_email, target_account_number, loan_type, principal_amount, monthly_emi, status, reviewed_by FROM loans WHERE loan_number = ?";
        try (Connection conn = DatabaseConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, loanNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Map<String, String> map = new LinkedHashMap<>();
                    map.put("loan_number", rs.getString("loan_number"));
                    map.put("applicant_email", rs.getString("applicant_email"));
                    map.put("target_account_number", rs.getString("target_account_number"));
                    map.put("loan_type", rs.getString("loan_type"));
                    map.put("principal_amount", rs.getBigDecimal("principal_amount").toPlainString());
                    map.put("monthly_emi", rs.getBigDecimal("monthly_emi").toPlainString());
                    map.put("status", rs.getString("status"));
                    map.put("reviewed_by", rs.getString("reviewed_by"));
                    attachSqlEvidence("Loan Record Verification (" + loanNumber + ")", sql + "\n-> " + map);
                    return map;
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error querying loan " + loanNumber, e);
        }
        return Collections.emptyMap();
    }

    public static boolean hasTransaction(String txType, String toAccount, BigDecimal amount) {
        String sql = "SELECT tx_reference, amount, status FROM transactions WHERE tx_type = ? AND to_account_number = ? AND amount = ? ORDER BY id DESC LIMIT 1";
        try (Connection conn = DatabaseConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, txType);
            ps.setString(2, toAccount);
            ps.setBigDecimal(3, amount);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    attachSqlEvidence("Transaction Verification (" + txType + ")",
                            "Matched tx_reference=" + rs.getString("tx_reference") + ", amount=" + rs.getBigDecimal("amount"));
                    return true;
                }
                return false;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error verifying transaction", e);
        }
    }

    public static List<Map<String, String>> getTransactionsForAccountAndType(String accountNumber, String txType) {
        String sql = """
                SELECT tx_reference, tx_type, from_account_number, to_account_number, amount, status
                FROM transactions
                WHERE (from_account_number = ? OR to_account_number = ?)
                  AND (? = 'ALL' OR tx_type = ?)
                ORDER BY id DESC
                """;
        List<Map<String, String>> rows = new ArrayList<>();
        try (Connection conn = DatabaseConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            ps.setString(2, accountNumber);
            ps.setString(3, txType);
            ps.setString(4, txType);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, String> row = new LinkedHashMap<>();
                    row.put("reference", rs.getString("tx_reference"));
                    row.put("type", rs.getString("tx_type"));
                    row.put("from", rs.getString("from_account_number") == null ? "-" : rs.getString("from_account_number"));
                    row.put("to", rs.getString("to_account_number") == null ? "-" : rs.getString("to_account_number"));
                    row.put("amount", rs.getBigDecimal("amount").toPlainString());
                    row.put("status", rs.getString("status"));
                    rows.add(row);
                }
            }
            attachSqlEvidence("Filtered Ledger Rows (" + accountNumber + ")", "Row count: " + rows.size());
            return rows;
        } catch (SQLException e) {
            throw new IllegalStateException("Error fetching filtered transactions", e);
        }
    }

    public static boolean hasAuditLog(String action, String targetEntity) {
        String sql = "SELECT actor_email, action, target_entity, details FROM audit_logs WHERE action = ? AND target_entity = ? ORDER BY id DESC LIMIT 1";
        try (Connection conn = DatabaseConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, action);
            ps.setString(2, targetEntity);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    attachSqlEvidence("Audit Log Verification (" + action + ")",
                            "actor=" + rs.getString("actor_email") + " | details=" + rs.getString("details"));
                    return true;
                }
                return false;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error querying audit_logs", e);
        }
    }

    @Attachment(value = "{title}", type = "text/plain")
    public static String attachSqlEvidence(String title, String content) {
        return content;
    }
}
