package com.banking.qa.app;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Core banking business service backed by MySQL JDBC atomic transactions.
 */
public class BankingService {

    private static final Logger LOG = LogManager.getLogger(BankingService.class);
    private static final BigDecimal DEFAULT_DAILY_LIMIT = new BigDecimal("25000.00");
    private static final AtomicInteger ACCOUNT_SEQUENCE = new AtomicInteger(3001);

    public record UserSession(long userId, String email, String fullName, String role) {
    }

    public record AccountView(String accountNumber, String customerName, String email,
                              String accountType, BigDecimal balance, BigDecimal dailyLimit, String status) {
    }

    public record TransactionView(String referenceId, String fromAccount, String toAccount,
                                  BigDecimal amount, String status, String failureReason, String createdAt) {
    }

    public record DashboardSummary(int totalAccounts, int activeAccounts, int frozenAccounts,
                                   BigDecimal totalLiquidity, List<AccountView> accounts) {
    }

    public record OperationResult(boolean success, String message, String referenceId) {
    }

    public Optional<UserSession> authenticate(String email, String password) {
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            return Optional.empty();
        }
        String sql = "SELECT id, email, full_name, role, password_hash FROM users WHERE email = ?";
        try (Connection conn = DatabaseInitializer.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim().toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String expectedHash = rs.getString("password_hash");
                    String actualHash = DatabaseInitializer.sha256(password);
                    if (expectedHash.equalsIgnoreCase(actualHash)) {
                        return Optional.of(new UserSession(
                                rs.getLong("id"),
                                rs.getString("email"),
                                rs.getString("full_name"),
                                rs.getString("role")
                        ));
                    }
                }
            }
        } catch (SQLException e) {
            LOG.error("Authentication query failed: {}", e.getMessage(), e);
        }
        return Optional.empty();
    }

    public DashboardSummary getDashboardSummary() {
        List<AccountView> accounts = getAllAccounts();
        int active = 0;
        int frozen = 0;
        BigDecimal total = BigDecimal.ZERO;
        for (AccountView acc : accounts) {
            if ("ACTIVE".equalsIgnoreCase(acc.status())) {
                active++;
            } else if ("FROZEN".equalsIgnoreCase(acc.status())) {
                frozen++;
            }
            total = total.add(acc.balance());
        }
        return new DashboardSummary(accounts.size(), active, frozen, total, accounts);
    }

    public List<AccountView> getAllAccounts() {
        String sql = """
                SELECT a.account_number, c.full_name, c.email, a.account_type, a.balance, a.daily_limit, a.status
                FROM accounts a
                INNER JOIN customers c ON a.customer_id = c.id
                ORDER BY a.id ASC
                """;
        List<AccountView> list = new ArrayList<>();
        try (Connection conn = DatabaseInitializer.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new AccountView(
                        rs.getString("account_number"),
                        rs.getString("full_name"),
                        rs.getString("email"),
                        rs.getString("account_type"),
                        rs.getBigDecimal("balance"),
                        rs.getBigDecimal("daily_limit"),
                        rs.getString("status")
                ));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to load accounts: " + e.getMessage(), e);
        }
        return list;
    }

    public OperationResult createAccount(String fullName, String email, String phone,
                                         String accountType, String initialDepositRaw) {
        if (isBlank(fullName) || isBlank(email) || isBlank(phone) || isBlank(accountType)) {
            return new OperationResult(false, "All customer and account fields are required.", null);
        }
        String normalizedEmail = email.trim().toLowerCase();
        if (!normalizedEmail.contains("@") || !normalizedEmail.contains(".")) {
            return new OperationResult(false, "Please enter a valid customer email address.", null);
        }
        String normalizedType = accountType.trim().toUpperCase();
        if (!"SAVINGS".equals(normalizedType) && !"CURRENT".equals(normalizedType)) {
            return new OperationResult(false, "Account type must be SAVINGS or CURRENT.", null);
        }

        BigDecimal initialDeposit;
        try {
            initialDeposit = new BigDecimal(initialDepositRaw == null ? "0" : initialDepositRaw.trim());
        } catch (NumberFormatException e) {
            return new OperationResult(false, "Initial deposit must be a valid numeric amount.", null);
        }
        if (initialDeposit.compareTo(BigDecimal.ZERO) < 0) {
            return new OperationResult(false, "Initial deposit cannot be negative.", null);
        }
        if (initialDeposit.scale() > 2) {
            return new OperationResult(false, "Initial deposit cannot have more than 2 decimal places.", null);
        }

        try (Connection conn = DatabaseInitializer.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement checkEmail = conn.prepareStatement(
                        "SELECT id FROM customers WHERE email = ?")) {
                    checkEmail.setString(1, normalizedEmail);
                    try (ResultSet rs = checkEmail.executeQuery()) {
                        if (rs.next()) {
                            conn.rollback();
                            return new OperationResult(false,
                                    "Customer email already exists: " + normalizedEmail, null);
                        }
                    }
                }

                long customerId;
                try (PreparedStatement insertCustomer = conn.prepareStatement(
                        "INSERT INTO customers (full_name, email, phone) VALUES (?, ?, ?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    insertCustomer.setString(1, fullName.trim());
                    insertCustomer.setString(2, normalizedEmail);
                    insertCustomer.setString(3, phone.trim());
                    insertCustomer.executeUpdate();
                    try (ResultSet keys = insertCustomer.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Unable to obtain generated customer ID.");
                        }
                        customerId = keys.getLong(1);
                    }
                }

                String accountNumber = generateNextAccountNumber(conn);
                try (PreparedStatement insertAccount = conn.prepareStatement("""
                        INSERT INTO accounts (account_number, customer_id, account_type, balance, daily_limit, status)
                        VALUES (?, ?, ?, ?, ?, 'ACTIVE')
                        """)) {
                    insertAccount.setString(1, accountNumber);
                    insertAccount.setLong(2, customerId);
                    insertAccount.setString(3, normalizedType);
                    insertAccount.setBigDecimal(4, initialDeposit);
                    insertAccount.setBigDecimal(5, DEFAULT_DAILY_LIMIT);
                    insertAccount.executeUpdate();
                }

                String refId = "TXN-OPEN-" + accountNumber;
                if (initialDeposit.compareTo(BigDecimal.ZERO) > 0) {
                    recordTransaction(conn, refId, "OPENING", accountNumber, initialDeposit, "SUCCESS", null);
                }

                conn.commit();
                LOG.info("Created account {} for customer {} with initial deposit {}",
                        accountNumber, normalizedEmail, initialDeposit);
                return new OperationResult(true,
                        "Account " + accountNumber + " created successfully for " + fullName.trim() + ".",
                        accountNumber);
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            LOG.error("Account creation failed: {}", e.getMessage(), e);
            return new OperationResult(false, "Database error creating account: " + e.getMessage(), null);
        }
    }

    /**
     * Executes an atomic fund transfer with strict financial validations and row-level locking.
     */
    public OperationResult transferFunds(String fromAccount, String toAccount, String amountRaw) {
        if (isBlank(fromAccount) || isBlank(toAccount)) {
            return new OperationResult(false, "Both source and destination accounts are required.", null);
        }
        String src = fromAccount.trim().toUpperCase();
        String dst = toAccount.trim().toUpperCase();

        BigDecimal parsedAmount = parsePositiveAmountOrNull(amountRaw);
        if (src.equals(dst)) {
            String msg = "Same-account transfer is not permitted.";
            recordFailedTransferSafely(src, dst, parsedAmount != null ? parsedAmount : BigDecimal.ZERO, msg);
            return new OperationResult(false, msg, null);
        }

        if (isBlank(amountRaw)) {
            String msg = "Invalid amount: transfer amount is required and must be numeric.";
            recordFailedTransferSafely(src, dst, BigDecimal.ZERO, msg);
            return new OperationResult(false, msg, null);
        }

        BigDecimal amount;
        try {
            amount = new BigDecimal(amountRaw.trim());
        } catch (NumberFormatException e) {
            String msg = "Invalid amount: must be a numeric value.";
            recordFailedTransferSafely(src, dst, BigDecimal.ZERO, msg);
            return new OperationResult(false, msg, null);
        }

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            String msg = "Invalid amount: transfer amount must be greater than zero.";
            recordFailedTransferSafely(src, dst, BigDecimal.ZERO, msg);
            return new OperationResult(false, msg, null);
        }

        if (amount.scale() > 2) {
            String msg = "Invalid amount: maximum of 2 decimal places allowed.";
            recordFailedTransferSafely(src, dst, BigDecimal.ZERO, msg);
            return new OperationResult(false, msg, null);
        }

        try (Connection conn = DatabaseInitializer.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // Lock both accounts in deterministic lexicographical order to prevent deadlocks
                String[] sorted = new String[]{src, dst};
                Arrays.sort(sorted);

                AccountSnapshot first = lockAccount(conn, sorted[0]);
                AccountSnapshot second = lockAccount(conn, sorted[1]);

                AccountSnapshot fromSnap = src.equals(sorted[0]) ? first : second;
                AccountSnapshot toSnap = dst.equals(sorted[0]) ? first : second;

                if (fromSnap == null || toSnap == null) {
                    conn.rollback();
                    String msg = "Transfer failed: source or destination account does not exist.";
                    recordFailedTransferSafely(src, dst, amount, msg);
                    return new OperationResult(false, msg, null);
                }

                if ("FROZEN".equalsIgnoreCase(fromSnap.status()) || "FROZEN".equalsIgnoreCase(toSnap.status())) {
                    conn.rollback();
                    String msg = "Transfer rejected: account is FROZEN.";
                    recordFailedTransferSafely(src, dst, amount, msg);
                    return new OperationResult(false, msg, null);
                }

                BigDecimal todayDebits = getTodaySuccessfulDebits(conn, src);
                if (todayDebits.add(amount).compareTo(fromSnap.dailyLimit()) > 0) {
                    conn.rollback();
                    String msg = String.format("Transfer rejected: exceeds daily transfer limit of %.2f.",
                            fromSnap.dailyLimit());
                    recordFailedTransferSafely(src, dst, amount, msg);
                    return new OperationResult(false, msg, null);
                }

                if (fromSnap.balance().compareTo(amount) < 0) {
                    conn.rollback();
                    String msg = String.format("Transfer rejected: insufficient balance (available %.2f).",
                            fromSnap.balance());
                    recordFailedTransferSafely(src, dst, amount, msg);
                    return new OperationResult(false, msg, null);
                }

                try (PreparedStatement debit = conn.prepareStatement(
                        "UPDATE accounts SET balance = balance - ? WHERE account_number = ?");
                     PreparedStatement credit = conn.prepareStatement(
                             "UPDATE accounts SET balance = balance + ? WHERE account_number = ?")) {
                    debit.setBigDecimal(1, amount);
                    debit.setString(2, src);
                    debit.executeUpdate();

                    credit.setBigDecimal(1, amount);
                    credit.setString(2, dst);
                    credit.executeUpdate();
                }

                String refId = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
                recordTransaction(conn, refId, src, dst, amount, "SUCCESS", null);

                conn.commit();
                LOG.info("Transfer {} succeeded: {} -> {} amount {}", refId, src, dst, amount);
                return new OperationResult(true,
                        String.format("Transfer successful! Reference %s: %.2f transferred from %s to %s.",
                                refId, amount, src, dst),
                        refId);
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            LOG.error("Atomic transfer failed with SQL error: {}", e.getMessage(), e);
            return new OperationResult(false, "Transfer failed due to database error: " + e.getMessage(), null);
        }
    }

    public List<TransactionView> getTransactions(String accountFilter, String statusFilter, String searchFilter) {
        StringBuilder sql = new StringBuilder("""
                SELECT reference_id, from_account, to_account, amount, status,
                       COALESCE(failure_reason, '') AS failure_reason,
                       DATE_FORMAT(created_at, '%Y-%m-%d %H:%i:%s') AS created_at
                FROM transactions
                WHERE 1=1
                """);
        List<String> params = new ArrayList<>();
        if (!isBlank(accountFilter)) {
            sql.append(" AND (from_account = ? OR to_account = ?)");
            String acc = accountFilter.trim().toUpperCase();
            params.add(acc);
            params.add(acc);
        }
        if (!isBlank(statusFilter) && !"ALL".equalsIgnoreCase(statusFilter.trim())) {
            sql.append(" AND status = ?");
            params.add(statusFilter.trim().toUpperCase());
        }
        if (!isBlank(searchFilter)) {
            sql.append(" AND (reference_id LIKE ? OR from_account LIKE ? OR to_account LIKE ? OR failure_reason LIKE ?)");
            String like = "%" + searchFilter.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }
        sql.append(" ORDER BY id DESC");

        List<TransactionView> results = new ArrayList<>();
        try (Connection conn = DatabaseInitializer.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setString(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(new TransactionView(
                            rs.getString("reference_id"),
                            rs.getString("from_account"),
                            rs.getString("to_account"),
                            rs.getBigDecimal("amount"),
                            rs.getString("status"),
                            rs.getString("failure_reason"),
                            rs.getString("created_at")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to fetch transactions: " + e.getMessage(), e);
        }
        return results;
    }

    private record AccountSnapshot(String accountNumber, BigDecimal balance, BigDecimal dailyLimit, String status) {
    }

    private AccountSnapshot lockAccount(Connection conn, String accountNumber) throws SQLException {
        String sql = "SELECT account_number, balance, daily_limit, status FROM accounts WHERE account_number = ? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new AccountSnapshot(
                            rs.getString("account_number"),
                            rs.getBigDecimal("balance"),
                            rs.getBigDecimal("daily_limit"),
                            rs.getString("status")
                    );
                }
                return null;
            }
        }
    }

    private BigDecimal getTodaySuccessfulDebits(Connection conn, String accountNumber) throws SQLException {
        String sql = """
                SELECT COALESCE(SUM(amount), 0.00)
                FROM transactions
                WHERE from_account = ? AND status = 'SUCCESS' AND DATE(created_at) = CURRENT_DATE
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal(1);
                }
                return BigDecimal.ZERO;
            }
        }
    }

    private void recordTransaction(Connection conn, String referenceId, String fromAccount, String toAccount,
                                   BigDecimal amount, String status, String failureReason) throws SQLException {
        String sql = """
                INSERT INTO transactions (reference_id, from_account, to_account, amount, status, failure_reason)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, referenceId);
            ps.setString(2, fromAccount);
            ps.setString(3, toAccount);
            ps.setBigDecimal(4, amount);
            ps.setString(5, status);
            ps.setString(6, failureReason);
            ps.executeUpdate();
        }
    }

    private void recordFailedTransferSafely(String fromAccount, String toAccount, BigDecimal amount, String reason) {
        try (Connection conn = DatabaseInitializer.getConnection()) {
            String refId = "TXN-FAIL-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            BigDecimal safeAmount = amount != null && amount.compareTo(BigDecimal.ZERO) >= 0 && amount.scale() <= 2
                    ? amount
                    : BigDecimal.ZERO;
            recordTransaction(conn, refId, fromAccount, toAccount, safeAmount, "FAILED", reason);
        } catch (SQLException e) {
            LOG.warn("Could not persist failed audit transaction: {}", e.getMessage());
        }
    }

    private String generateNextAccountNumber(Connection conn) throws SQLException {
        while (true) {
            String candidate = "ACC" + ACCOUNT_SEQUENCE.getAndIncrement();
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT 1 FROM accounts WHERE account_number = ?")) {
                ps.setString(1, candidate);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return candidate;
                    }
                }
            }
        }
    }

    private static BigDecimal parsePositiveAmountOrNull(String raw) {
        if (isBlank(raw)) {
            return null;
        }
        try {
            BigDecimal val = new BigDecimal(raw.trim());
            return val.compareTo(BigDecimal.ZERO) > 0 && val.scale() <= 2 ? val : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static boolean isBlank(String val) {
        return val == null || val.trim().isEmpty();
    }
}
