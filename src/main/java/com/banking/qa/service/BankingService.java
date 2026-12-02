package com.banking.qa.service;

import com.banking.qa.config.PasswordUtil;
import com.banking.qa.db.DatabaseConnectionFactory;
import com.banking.qa.db.DatabaseInitializer;
import com.banking.qa.model.BankingModels.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Transactional core banking service backed by MySQL 8 with row-level locking
 * (SELECT ... FOR UPDATE), explicit commit/rollback boundaries, and audit trails.
 */
public class BankingService {

    private static final Logger LOG = LogManager.getLogger(BankingService.class);
    private static final Set<String> VALID_ACCOUNT_TYPES = Set.of("SAVINGS", "CURRENT", "SALARY");
    private static final Set<String> VALID_LOAN_TYPES = Set.of("PERSONAL", "HOME", "AUTO");

    public OperationResult<User> authenticate(String email, String password, String ipAddress) {
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            return OperationResult.fail("Email and password are required.");
        }
        String normalizedEmail = email.trim().toLowerCase();
        String sql = "SELECT id, email, password_hash, full_name, role, phone, city, two_factor_enabled, tx_alerts_enabled, linked_account_number, created_at FROM users WHERE LOWER(email) = ?";
        try (Connection conn = DatabaseConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, normalizedEmail);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    recordAuditSafe(normalizedEmail, "UNKNOWN", "LOGIN_FAILED", normalizedEmail,
                            "Authentication rejected: unknown email", ipAddress);
                    return OperationResult.fail("Invalid email or password.");
                }
                String storedHash = rs.getString("password_hash");
                if (!PasswordUtil.verifyPassword(password, storedHash)) {
                    recordAuditSafe(normalizedEmail, rs.getString("role"), "LOGIN_FAILED", normalizedEmail,
                            "Authentication rejected: invalid credentials", ipAddress);
                    return OperationResult.fail("Invalid email or password.");
                }
                User user = mapUser(rs);
                recordAuditSafe(user.email(), user.role(), "USER_LOGIN", user.email(),
                        "Authenticated session established", ipAddress);
                return OperationResult.ok("Login successful", user);
            }
        } catch (SQLException e) {
            LOG.error("Database error during login for {}", normalizedEmail, e);
            return OperationResult.fail("Authentication service temporarily unavailable.");
        }
    }

    public User getUserByEmail(String email) {
        String sql = "SELECT id, email, full_name, role, phone, city, two_factor_enabled, tx_alerts_enabled, linked_account_number, created_at FROM users WHERE LOWER(email) = ?";
        try (Connection conn = DatabaseConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim().toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapUser(rs);
                }
            }
        } catch (SQLException e) {
            LOG.error("Error fetching user {}", email, e);
        }
        return null;
    }

    public DashboardStats getDashboardStats(User user) {
        try (Connection conn = DatabaseConnectionFactory.getConnection()) {
            boolean admin = user.isAdmin();
            String acctWhere = admin ? "" : " WHERE account_number = ?";
            String acctSql = """
                    SELECT
                        COALESCE(SUM(balance), 0.00) AS total_liq,
                        COUNT(*) AS total_cnt,
                        COALESCE(SUM(CASE WHEN status = 'ACTIVE' THEN 1 ELSE 0 END), 0) AS active_cnt,
                        COALESCE(SUM(CASE WHEN status = 'FROZEN' THEN 1 ELSE 0 END), 0) AS frozen_cnt,
                        COALESCE(SUM(CASE WHEN account_type = 'SAVINGS' THEN balance ELSE 0.00 END), 0.00) AS savings_liq,
                        COALESCE(SUM(CASE WHEN account_type = 'CURRENT' THEN balance ELSE 0.00 END), 0.00) AS current_liq,
                        COALESCE(SUM(CASE WHEN account_type = 'SALARY' THEN balance ELSE 0.00 END), 0.00) AS salary_liq
                    FROM accounts
                    """ + acctWhere;

            BigDecimal totalLiquidity = BigDecimal.ZERO;
            int totalAccounts = 0;
            int activeAccounts = 0;
            int frozenAccounts = 0;
            BigDecimal savingsLiq = BigDecimal.ZERO;
            BigDecimal currentLiq = BigDecimal.ZERO;
            BigDecimal salaryLiq = BigDecimal.ZERO;

            try (PreparedStatement ps = conn.prepareStatement(acctSql)) {
                if (!admin) {
                    ps.setString(1, safeAccount(user));
                }
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        totalLiquidity = rs.getBigDecimal("total_liq");
                        totalAccounts = rs.getInt("total_cnt");
                        activeAccounts = rs.getInt("active_cnt");
                        frozenAccounts = rs.getInt("frozen_cnt");
                        savingsLiq = rs.getBigDecimal("savings_liq");
                        currentLiq = rs.getBigDecimal("current_liq");
                        salaryLiq = rs.getBigDecimal("salary_liq");
                    }
                }
            }

            String loanWhere = admin ? "" : " WHERE LOWER(applicant_email) = ?";
            String loanSql = """
                    SELECT
                        COALESCE(SUM(CASE WHEN status = 'PENDING' THEN 1 ELSE 0 END), 0) AS pending_cnt,
                        COALESCE(SUM(CASE WHEN status = 'APPROVED' THEN principal_amount ELSE 0.00 END), 0.00) AS loan_book
                    FROM loans
                    """ + loanWhere;

            int pendingLoans = 0;
            BigDecimal totalLoanBook = BigDecimal.ZERO;
            try (PreparedStatement ps = conn.prepareStatement(loanSql)) {
                if (!admin) {
                    ps.setString(1, user.email().toLowerCase());
                }
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        pendingLoans = rs.getInt("pending_cnt");
                        totalLoanBook = rs.getBigDecimal("loan_book");
                    }
                }
            }

            String txWhere = admin ? "" : " WHERE from_account_number = ? OR to_account_number = ?";
            String txSql = """
                    SELECT
                        COALESCE(SUM(amount), 0.00) AS tx_vol,
                        COUNT(*) AS tx_cnt
                    FROM transactions
                    """ + txWhere;

            BigDecimal txVolume = BigDecimal.ZERO;
            int txCount = 0;
            try (PreparedStatement ps = conn.prepareStatement(txSql)) {
                if (!admin) {
                    String acct = safeAccount(user);
                    ps.setString(1, acct);
                    ps.setString(2, acct);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        txVolume = rs.getBigDecimal("tx_vol");
                        txCount = rs.getInt("tx_cnt");
                    }
                }
            }

            return new DashboardStats(totalLiquidity, totalAccounts, activeAccounts, frozenAccounts,
                    pendingLoans, totalLoanBook, txVolume, txCount, savingsLiq, currentLiq, salaryLiq);
        } catch (SQLException e) {
            LOG.error("Error computing dashboard stats", e);
            return new DashboardStats(BigDecimal.ZERO, 0, 0, 0, 0,
                    BigDecimal.ZERO, BigDecimal.ZERO, 0, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);
        }
    }

    public OperationResult<Account> createAccount(User actor, String fullName, String email, String phone,
                                                  String city, String accountType, BigDecimal initialDeposit,
                                                  BigDecimal dailyLimit) {
        if (fullName == null || fullName.isBlank()) {
            return OperationResult.fail("Customer full name is required.");
        }
        if (email == null || !email.trim().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            return OperationResult.fail("A valid customer email address is required.");
        }
        if (phone == null || phone.isBlank() || city == null || city.isBlank()) {
            return OperationResult.fail("Customer phone and city are required.");
        }
        String normalizedType = accountType == null ? "" : accountType.trim().toUpperCase();
        if (!VALID_ACCOUNT_TYPES.contains(normalizedType)) {
            return OperationResult.fail("Invalid account type. Choose SAVINGS, CURRENT, or SALARY.");
        }
        if (initialDeposit == null || initialDeposit.compareTo(BigDecimal.ZERO) < 0) {
            return OperationResult.fail("Initial deposit cannot be negative.");
        }
        if (hasMoreThanTwoDecimals(initialDeposit)) {
            return OperationResult.fail("Initial deposit must have at most 2 decimal places.");
        }
        BigDecimal effectiveLimit = (dailyLimit == null || dailyLimit.compareTo(BigDecimal.ZERO) <= 0)
                ? new BigDecimal("25000.00") : dailyLimit;
        if (hasMoreThanTwoDecimals(effectiveLimit)) {
            return OperationResult.fail("Daily limit must have at most 2 decimal places.");
        }

        String normalizedEmail = email.trim().toLowerCase();

        try (Connection conn = DatabaseConnectionFactory.getConnection()) {
            conn.setAutoCommit(false);
            try {
                if (existsEmail(conn, "customers", normalizedEmail) || existsEmail(conn, "users", normalizedEmail)) {
                    conn.rollback();
                    return OperationResult.fail("A customer or user with email '" + normalizedEmail + "' already exists.");
                }

                String customerCode = nextCode(conn, "customers", "customer_code", "CUST-", 1001);
                long customerId;
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO customers (customer_code, full_name, email, phone, city, kyc_status, risk_tier) VALUES (?, ?, ?, ?, ?, 'VERIFIED', 'LOW')",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, customerCode);
                    ps.setString(2, fullName.trim());
                    ps.setString(3, normalizedEmail);
                    ps.setString(4, phone.trim());
                    ps.setString(5, city.trim());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        customerId = keys.getLong(1);
                    }
                }

                String accountNumber = nextCode(conn, "accounts", "account_number", "ACC", 1001);
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO accounts (account_number, customer_id, account_type, balance, daily_limit, status, currency) VALUES (?, ?, ?, ?, ?, 'ACTIVE', 'INR')")) {
                    ps.setString(1, accountNumber);
                    ps.setLong(2, customerId);
                    ps.setString(3, normalizedType);
                    ps.setBigDecimal(4, initialDeposit);
                    ps.setBigDecimal(5, effectiveLimit);
                    ps.executeUpdate();
                }

                if (initialDeposit.compareTo(BigDecimal.ZERO) > 0) {
                    insertTransaction(conn, null, accountNumber, "DEPOSIT", initialDeposit, "COMPLETED",
                            "Opening deposit for " + accountNumber, null, actor.email());
                }

                insertAudit(conn, actor.email(), actor.role(), "ACCOUNT_CREATED", accountNumber,
                        "Created " + normalizedType + " account for " + fullName.trim() + " (" + normalizedEmail + ") with opening balance ₹" + initialDeposit);

                conn.commit();
                Account created = findAccountByNumber(conn, accountNumber);
                return OperationResult.ok("Account " + accountNumber + " created successfully.", created);
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            LOG.error("Failed to create account for {}", normalizedEmail, e);
            return OperationResult.fail("Account creation failed: " + e.getMessage());
        }
    }

    public OperationResult<TransactionRecord> transferFunds(User actor, String fromAccount, String toAccount,
                                                            BigDecimal amount, String description,
                                                            LocalDate scheduledDate) {
        if (fromAccount == null || fromAccount.isBlank() || toAccount == null || toAccount.isBlank()) {
            return OperationResult.fail("Both source and destination account numbers are required.");
        }
        String src = fromAccount.trim().toUpperCase();
        String dst = toAccount.trim().toUpperCase();

        if (src.equals(dst)) {
            return OperationResult.fail("Source and destination accounts cannot be the same.");
        }
        if (!actor.isAdmin() && actor.linkedAccountNumber() != null
                && !actor.linkedAccountNumber().equalsIgnoreCase(src)) {
            return OperationResult.fail("Access denied: you may only transfer from your linked account " + actor.linkedAccountNumber());
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return OperationResult.fail("Transfer amount must be greater than zero.");
        }
        if (hasMoreThanTwoDecimals(amount)) {
            return OperationResult.fail("Transfer amount must have at most 2 decimal places.");
        }
        String desc = (description == null || description.isBlank()) ? "NeoBank electronic transfer" : description.trim();
        boolean isScheduled = scheduledDate != null && scheduledDate.isAfter(LocalDate.now());

        try (Connection conn = DatabaseConnectionFactory.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // Lock accounts in deterministic lexicographical order to prevent deadlocks
                String first = src.compareTo(dst) <= 0 ? src : dst;
                String second = src.compareTo(dst) <= 0 ? dst : src;

                Account firstAcc = lockAccountForUpdate(conn, first);
                Account secondAcc = lockAccountForUpdate(conn, second);

                Account fromAcc = src.equals(first) ? firstAcc : secondAcc;
                Account toAcc = dst.equals(first) ? firstAcc : secondAcc;

                if (fromAcc == null) {
                    conn.rollback();
                    return OperationResult.fail("Source account " + src + " was not found.");
                }
                if (toAcc == null) {
                    conn.rollback();
                    return OperationResult.fail("Destination account " + dst + " was not found.");
                }
                if ("FROZEN".equalsIgnoreCase(fromAcc.status())) {
                    conn.rollback();
                    return OperationResult.fail("Source account " + src + " is FROZEN and cannot send funds.");
                }
                if ("FROZEN".equalsIgnoreCase(toAcc.status())) {
                    conn.rollback();
                    return OperationResult.fail("Destination account " + dst + " is FROZEN and cannot receive funds.");
                }

                BigDecimal todayTotal = getTodayOutgoingTotal(conn, src);
                if (todayTotal.add(amount).compareTo(fromAcc.dailyLimit()) > 0) {
                    conn.rollback();
                    return OperationResult.fail("Transfer exceeds daily limit of ₹" + fromAcc.dailyLimit()
                            + " (used today: ₹" + todayTotal + ").");
                }
                if (fromAcc.balance().compareTo(amount) < 0) {
                    conn.rollback();
                    return OperationResult.fail("Insufficient balance in " + src + ". Available: ₹" + fromAcc.balance());
                }

                String txRef;
                if (isScheduled) {
                    txRef = insertTransaction(conn, src, dst, "SCHEDULED_TRANSFER", amount,
                            "SCHEDULED", desc, scheduledDate, actor.email());
                    insertAudit(conn, actor.email(), actor.role(), "TRANSFER_SCHEDULED", txRef,
                            "Scheduled ₹" + amount + " from " + src + " to " + dst + " for " + scheduledDate);
                } else {
                    try (PreparedStatement debitPs = conn.prepareStatement(
                            "UPDATE accounts SET balance = balance - ? WHERE account_number = ?")) {
                        debitPs.setBigDecimal(1, amount);
                        debitPs.setString(2, src);
                        debitPs.executeUpdate();
                    }
                    try (PreparedStatement creditPs = conn.prepareStatement(
                            "UPDATE accounts SET balance = balance + ? WHERE account_number = ?")) {
                        creditPs.setBigDecimal(1, amount);
                        creditPs.setString(2, dst);
                        creditPs.executeUpdate();
                    }
                    txRef = insertTransaction(conn, src, dst, "TRANSFER", amount,
                            "COMPLETED", desc, null, actor.email());
                    insertAudit(conn, actor.email(), actor.role(), "FUND_TRANSFER", txRef,
                            "Transferred ₹" + amount + " from " + src + " to " + dst);
                }

                conn.commit();
                TransactionRecord record = findTransactionByRef(conn, txRef);
                String msg = isScheduled
                        ? "Scheduled transfer " + txRef + " queued for " + scheduledDate
                        : "Transfer " + txRef + " completed: ₹" + amount + " sent to " + dst;
                return OperationResult.ok(msg, record);
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            LOG.error("Fund transfer failed {} -> {}", src, dst, e);
            return OperationResult.fail("Fund transfer failed: " + e.getMessage());
        }
    }

    public OperationResult<Account> updateAccountStatus(User actor, String accountNumber, String targetStatus, String reason) {
        if (!actor.isAdmin()) {
            return OperationResult.fail("RBAC violation: only ADMIN users can freeze or unfreeze accounts.");
        }
        if (accountNumber == null || accountNumber.isBlank()) {
            return OperationResult.fail("Account number is required.");
        }
        String normalizedStatus = targetStatus == null ? "" : targetStatus.trim().toUpperCase();
        if (!"ACTIVE".equals(normalizedStatus) && !"FROZEN".equals(normalizedStatus)) {
            return OperationResult.fail("Target status must be ACTIVE or FROZEN.");
        }
        if (reason == null || reason.isBlank()) {
            return OperationResult.fail("A compliance reason is mandatory when changing account status.");
        }

        String acctNo = accountNumber.trim().toUpperCase();
        String trimmedReason = reason.trim();

        try (Connection conn = DatabaseConnectionFactory.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Account existing = lockAccountForUpdate(conn, acctNo);
                if (existing == null) {
                    conn.rollback();
                    return OperationResult.fail("Account " + acctNo + " does not exist.");
                }

                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE accounts SET status = ?, freeze_reason = ? WHERE account_number = ?")) {
                    ps.setString(1, normalizedStatus);
                    ps.setString(2, "FROZEN".equals(normalizedStatus) ? trimmedReason : null);
                    ps.setString(3, acctNo);
                    ps.executeUpdate();
                }

                String action = "FROZEN".equals(normalizedStatus) ? "ACCOUNT_FROZEN" : "ACCOUNT_UNFROZEN";
                insertAudit(conn, actor.email(), actor.role(), action, acctNo,
                        "Changed status from " + existing.status() + " to " + normalizedStatus + " | Reason: " + trimmedReason);

                conn.commit();
                Account updated = findAccountByNumber(conn, acctNo);
                return OperationResult.ok("Account " + acctNo + " is now " + normalizedStatus + ".", updated);
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            LOG.error("Status update failed for {}", acctNo, e);
            return OperationResult.fail("Failed to update account status: " + e.getMessage());
        }
    }

    public List<Beneficiary> listBeneficiaries(User user) {
        List<Beneficiary> list = new ArrayList<>();
        String sql = user.isAdmin()
                ? "SELECT id, owner_email, beneficiary_name, account_number, bank_name, ifsc_or_routing, nickname, verified, created_at FROM beneficiaries ORDER BY id DESC"
                : "SELECT id, owner_email, beneficiary_name, account_number, bank_name, ifsc_or_routing, nickname, verified, created_at FROM beneficiaries WHERE LOWER(owner_email) = ? ORDER BY id DESC";
        try (Connection conn = DatabaseConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (!user.isAdmin()) {
                ps.setString(1, user.email().toLowerCase());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapBeneficiary(rs));
                }
            }
        } catch (SQLException e) {
            LOG.error("Error listing beneficiaries", e);
        }
        return list;
    }

    public OperationResult<Beneficiary> addBeneficiary(User actor, String name, String accountNumber,
                                                       String bankName, String routingCode, String nickname) {
        if (name == null || name.isBlank() || accountNumber == null || accountNumber.isBlank()
                || bankName == null || bankName.isBlank() || routingCode == null || routingCode.isBlank()) {
            return OperationResult.fail("Beneficiary name, account number, bank name, and routing code are required.");
        }
        String acctNo = accountNumber.trim().toUpperCase();
        if (actor.linkedAccountNumber() != null && actor.linkedAccountNumber().equalsIgnoreCase(acctNo)) {
            return OperationResult.fail("You cannot add your own linked account as a beneficiary.");
        }

        try (Connection conn = DatabaseConnectionFactory.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement dup = conn.prepareStatement(
                        "SELECT id FROM beneficiaries WHERE LOWER(owner_email) = ? AND account_number = ?")) {
                    dup.setString(1, actor.email().toLowerCase());
                    dup.setString(2, acctNo);
                    try (ResultSet rs = dup.executeQuery()) {
                        if (rs.next()) {
                            conn.rollback();
                            return OperationResult.fail("Beneficiary account " + acctNo + " is already saved.");
                        }
                    }
                }

                long id;
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO beneficiaries (owner_email, beneficiary_name, account_number, bank_name, ifsc_or_routing, nickname, verified) VALUES (?, ?, ?, ?, ?, ?, TRUE)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, actor.email().toLowerCase());
                    ps.setString(2, name.trim());
                    ps.setString(3, acctNo);
                    ps.setString(4, bankName.trim());
                    ps.setString(5, routingCode.trim().toUpperCase());
                    ps.setString(6, nickname == null ? "" : nickname.trim());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        id = keys.getLong(1);
                    }
                }

                insertAudit(conn, actor.email(), actor.role(), "BENEFICIARY_ADDED", acctNo,
                        "Added beneficiary " + name.trim() + " (" + acctNo + ")");
                conn.commit();

                try (PreparedStatement fetch = conn.prepareStatement(
                        "SELECT id, owner_email, beneficiary_name, account_number, bank_name, ifsc_or_routing, nickname, verified, created_at FROM beneficiaries WHERE id = ?")) {
                    fetch.setLong(1, id);
                    try (ResultSet rs = fetch.executeQuery()) {
                        rs.next();
                        return OperationResult.ok("Beneficiary " + name.trim() + " added.", mapBeneficiary(rs));
                    }
                }
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            LOG.error("Error adding beneficiary", e);
            return OperationResult.fail("Could not add beneficiary: " + e.getMessage());
        }
    }

    public OperationResult<Void> verifyBeneficiary(User actor, long beneficiaryId) {
        try (Connection conn = DatabaseConnectionFactory.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String sql = actor.isAdmin()
                        ? "UPDATE beneficiaries SET verified = TRUE WHERE id = ?"
                        : "UPDATE beneficiaries SET verified = TRUE WHERE id = ? AND LOWER(owner_email) = ?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setLong(1, beneficiaryId);
                    if (!actor.isAdmin()) {
                        ps.setString(2, actor.email().toLowerCase());
                    }
                    int updated = ps.executeUpdate();
                    if (updated == 0) {
                        conn.rollback();
                        return OperationResult.fail("Beneficiary not found or access denied.");
                    }
                }
                insertAudit(conn, actor.email(), actor.role(), "BENEFICIARY_VERIFIED", "BEN-" + beneficiaryId,
                        "Verified payee record #" + beneficiaryId);
                conn.commit();
                return OperationResult.ok("Beneficiary verified.", null);
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            return OperationResult.fail("Verification failed: " + e.getMessage());
        }
    }

    public OperationResult<Void> deleteBeneficiary(User actor, long beneficiaryId) {
        try (Connection conn = DatabaseConnectionFactory.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String sql = actor.isAdmin()
                        ? "DELETE FROM beneficiaries WHERE id = ?"
                        : "DELETE FROM beneficiaries WHERE id = ? AND LOWER(owner_email) = ?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setLong(1, beneficiaryId);
                    if (!actor.isAdmin()) {
                        ps.setString(2, actor.email().toLowerCase());
                    }
                    int deleted = ps.executeUpdate();
                    if (deleted == 0) {
                        conn.rollback();
                        return OperationResult.fail("Beneficiary not found or access denied.");
                    }
                }
                insertAudit(conn, actor.email(), actor.role(), "BENEFICIARY_DELETED", "BEN-" + beneficiaryId,
                        "Removed beneficiary #" + beneficiaryId);
                conn.commit();
                return OperationResult.ok("Beneficiary removed.", null);
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            return OperationResult.fail("Delete failed: " + e.getMessage());
        }
    }

    public OperationResult<Loan> applyForLoan(User actor, String loanType, String targetAccountNumber,
                                              BigDecimal principal, BigDecimal annualInterestRate,
                                              int tenureMonths, String purpose) {
        String normalizedType = loanType == null ? "" : loanType.trim().toUpperCase();
        if (!VALID_LOAN_TYPES.contains(normalizedType)) {
            return OperationResult.fail("Loan type must be PERSONAL, HOME, or AUTO.");
        }
        if (targetAccountNumber == null || targetAccountNumber.isBlank()) {
            return OperationResult.fail("Target disbursal account is required.");
        }
        String targetAcct = targetAccountNumber.trim().toUpperCase();
        if (!actor.isAdmin() && actor.linkedAccountNumber() != null
                && !actor.linkedAccountNumber().equalsIgnoreCase(targetAcct)) {
            return OperationResult.fail("Customers may only request disbursal into their linked account.");
        }
        if (principal == null || principal.compareTo(new BigDecimal("500.00")) < 0 || hasMoreThanTwoDecimals(principal)) {
            return OperationResult.fail("Loan principal must be at least ₹500.00 with at most 2 decimal places.");
        }
        if (annualInterestRate == null || annualInterestRate.compareTo(BigDecimal.ZERO) <= 0
                || annualInterestRate.compareTo(new BigDecimal("40.00")) > 0) {
            return OperationResult.fail("Annual interest rate must be between 0.01% and 40.00%.");
        }
        if (tenureMonths < 6 || tenureMonths > 360) {
            return OperationResult.fail("Tenure must be between 6 and 360 months.");
        }
        String cleanPurpose = (purpose == null || purpose.isBlank()) ? normalizedType + " financing" : purpose.trim();
        BigDecimal emi = DatabaseInitializer.calculateMonthlyEmi(principal, annualInterestRate, tenureMonths);

        try (Connection conn = DatabaseConnectionFactory.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Account acct = findAccountByNumber(conn, targetAcct);
                if (acct == null) {
                    conn.rollback();
                    return OperationResult.fail("Target account " + targetAcct + " does not exist.");
                }
                if ("FROZEN".equalsIgnoreCase(acct.status())) {
                    conn.rollback();
                    return OperationResult.fail("Cannot apply for disbursal to frozen account " + targetAcct + ".");
                }

                String loanNumber = nextCode(conn, "loans", "loan_number", "LN-", 1001);
                try (PreparedStatement ps = conn.prepareStatement(
                        """
                        INSERT INTO loans (loan_number, applicant_email, target_account_number, loan_type, principal_amount, annual_interest_rate, tenure_months, monthly_emi, purpose, status)
                        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 'PENDING')
                        """)) {
                    ps.setString(1, loanNumber);
                    ps.setString(2, actor.email().toLowerCase());
                    ps.setString(3, targetAcct);
                    ps.setString(4, normalizedType);
                    ps.setBigDecimal(5, principal);
                    ps.setBigDecimal(6, annualInterestRate);
                    ps.setInt(7, tenureMonths);
                    ps.setBigDecimal(8, emi);
                    ps.setString(9, cleanPurpose);
                    ps.executeUpdate();
                }

                insertAudit(conn, actor.email(), actor.role(), "LOAN_APPLIED", loanNumber,
                        "Applied for " + normalizedType + " loan of ₹" + principal + " over " + tenureMonths + "m (EMI ₹" + emi + ")");
                conn.commit();

                Loan created = findLoanByNumber(conn, loanNumber);
                return OperationResult.ok("Loan application " + loanNumber + " submitted (EMI ₹" + emi + "/mo).", created);
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            LOG.error("Loan application failed", e);
            return OperationResult.fail("Loan application failed: " + e.getMessage());
        }
    }

    public OperationResult<Loan> reviewLoan(User actor, String loanNumber, boolean approve, String notes) {
        if (!actor.isAdmin()) {
            return OperationResult.fail("RBAC violation: only ADMIN underwriters can approve or reject loans.");
        }
        if (loanNumber == null || loanNumber.isBlank()) {
            return OperationResult.fail("Loan number is required.");
        }
        String cleanLoanNo = loanNumber.trim().toUpperCase();
        String cleanNotes = (notes == null || notes.isBlank())
                ? (approve ? "Approved by underwriting desk" : "Rejected by underwriting desk")
                : notes.trim();

        try (Connection conn = DatabaseConnectionFactory.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Loan loan = lockLoanForUpdate(conn, cleanLoanNo);
                if (loan == null) {
                    conn.rollback();
                    return OperationResult.fail("Loan " + cleanLoanNo + " not found.");
                }
                if (!"PENDING".equalsIgnoreCase(loan.status())) {
                    conn.rollback();
                    return OperationResult.fail("Loan " + cleanLoanNo + " is already " + loan.status() + ".");
                }

                if (approve) {
                    Account target = lockAccountForUpdate(conn, loan.targetAccountNumber());
                    if (target == null || "FROZEN".equalsIgnoreCase(target.status())) {
                        conn.rollback();
                        return OperationResult.fail("Target disbursal account " + loan.targetAccountNumber() + " is unavailable or frozen.");
                    }

                    try (PreparedStatement ps = conn.prepareStatement(
                            "UPDATE loans SET status = 'APPROVED', reviewed_by = ?, review_notes = ? WHERE loan_number = ?")) {
                        ps.setString(1, actor.email());
                        ps.setString(2, cleanNotes);
                        ps.setString(3, cleanLoanNo);
                        ps.executeUpdate();
                    }

                    try (PreparedStatement credit = conn.prepareStatement(
                            "UPDATE accounts SET balance = balance + ? WHERE account_number = ?")) {
                        credit.setBigDecimal(1, loan.principalAmount());
                        credit.setString(2, loan.targetAccountNumber());
                        credit.executeUpdate();
                    }

                    String txRef = insertTransaction(conn, null, loan.targetAccountNumber(), "LOAN_DISBURSAL",
                            loan.principalAmount(), "COMPLETED",
                            "Disbursal for approved loan " + cleanLoanNo, null, actor.email());

                    insertAudit(conn, actor.email(), actor.role(), "LOAN_APPROVED", cleanLoanNo,
                            "Approved loan " + cleanLoanNo + ", credited ₹" + loan.principalAmount()
                                    + " to " + loan.targetAccountNumber() + " (" + txRef + ")");
                } else {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "UPDATE loans SET status = 'REJECTED', reviewed_by = ?, review_notes = ? WHERE loan_number = ?")) {
                        ps.setString(1, actor.email());
                        ps.setString(2, cleanNotes);
                        ps.setString(3, cleanLoanNo);
                        ps.executeUpdate();
                    }
                    insertAudit(conn, actor.email(), actor.role(), "LOAN_REJECTED", cleanLoanNo,
                            "Rejected loan " + cleanLoanNo + " | Notes: " + cleanNotes);
                }

                conn.commit();
                Loan updated = findLoanByNumber(conn, cleanLoanNo);
                return OperationResult.ok("Loan " + cleanLoanNo + " marked " + updated.status() + ".", updated);
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            LOG.error("Loan review failed for {}", cleanLoanNo, e);
            return OperationResult.fail("Loan review failed: " + e.getMessage());
        }
    }

    public List<Loan> listLoans(User user) {
        List<Loan> list = new ArrayList<>();
        String sql = user.isAdmin()
                ? "SELECT id, loan_number, applicant_email, target_account_number, loan_type, principal_amount, annual_interest_rate, tenure_months, monthly_emi, purpose, status, reviewed_by, review_notes, created_at FROM loans ORDER BY id DESC"
                : "SELECT id, loan_number, applicant_email, target_account_number, loan_type, principal_amount, annual_interest_rate, tenure_months, monthly_emi, purpose, status, reviewed_by, review_notes, created_at FROM loans WHERE LOWER(applicant_email) = ? ORDER BY id DESC";
        try (Connection conn = DatabaseConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (!user.isAdmin()) {
                ps.setString(1, user.email().toLowerCase());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapLoan(rs));
                }
            }
        } catch (SQLException e) {
            LOG.error("Error listing loans", e);
        }
        return list;
    }

    public PagedResult<Account> searchAccounts(User actor, String query, String statusFilter, int page, int pageSize) {
        int safePage = Math.max(1, page);
        int safeSize = Math.max(1, Math.min(50, pageSize));
        StringBuilder where = new StringBuilder(" WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (!actor.isAdmin()) {
            where.append(" AND a.account_number = ?");
            params.add(safeAccount(actor));
        }
        if (statusFilter != null && !statusFilter.isBlank() && !"ALL".equalsIgnoreCase(statusFilter)) {
            where.append(" AND a.status = ?");
            params.add(statusFilter.trim().toUpperCase());
        }
        if (query != null && !query.isBlank()) {
            String like = "%" + query.trim().toLowerCase() + "%";
            where.append(" AND (LOWER(a.account_number) LIKE ? OR LOWER(c.full_name) LIKE ? OR LOWER(c.email) LIKE ? OR LOWER(a.account_type) LIKE ?)");
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }

        String baseFrom = " FROM accounts a INNER JOIN customers c ON a.customer_id = c.id" + where;
        try (Connection conn = DatabaseConnectionFactory.getConnection()) {
            int totalItems = countQuery(conn, "SELECT COUNT(*)" + baseFrom, params);
            int totalPages = Math.max(1, (int) Math.ceil((double) totalItems / safeSize));
            int boundedPage = Math.min(safePage, totalPages);
            int offset = (boundedPage - 1) * safeSize;

            String selectSql = """
                    SELECT a.id, a.account_number, a.customer_id, c.full_name, c.email,
                           a.account_type, a.balance, a.daily_limit, a.status, a.freeze_reason,
                           a.currency, a.created_at
                    """ + baseFrom + " ORDER BY a.account_number ASC LIMIT ? OFFSET ?";

            List<Account> items = new ArrayList<>();
            try (PreparedStatement ps = conn.prepareStatement(selectSql)) {
                int idx = bindParams(ps, params);
                ps.setInt(idx++, safeSize);
                ps.setInt(idx, offset);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        items.add(mapAccount(rs));
                    }
                }
            }
            return new PagedResult<>(items, boundedPage, safeSize, totalItems, totalPages);
        } catch (SQLException e) {
            LOG.error("Account search failed", e);
            return new PagedResult<>(List.of(), 1, safeSize, 0, 1);
        }
    }

    public List<Account> listActiveAccountsForSelector(User user) {
        List<Account> list = new ArrayList<>();
        String sql = user.isAdmin()
                ? "SELECT a.id, a.account_number, a.customer_id, c.full_name, c.email, a.account_type, a.balance, a.daily_limit, a.status, a.freeze_reason, a.currency, a.created_at FROM accounts a INNER JOIN customers c ON a.customer_id = c.id ORDER BY a.account_number ASC"
                : "SELECT a.id, a.account_number, a.customer_id, c.full_name, c.email, a.account_type, a.balance, a.daily_limit, a.status, a.freeze_reason, a.currency, a.created_at FROM accounts a INNER JOIN customers c ON a.customer_id = c.id WHERE a.account_number = ?";
        try (Connection conn = DatabaseConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (!user.isAdmin()) {
                ps.setString(1, safeAccount(user));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapAccount(rs));
                }
            }
        } catch (SQLException e) {
            LOG.error("Error loading accounts for selector", e);
        }
        return list;
    }

    public PagedResult<TransactionRecord> searchTransactions(User actor, String accountFilter, String typeFilter,
                                                             String query, int page, int pageSize) {
        int safePage = Math.max(1, page);
        int safeSize = Math.max(1, Math.min(100, pageSize));
        StringBuilder where = new StringBuilder(" WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (!actor.isAdmin()) {
            String linked = safeAccount(actor);
            where.append(" AND (from_account_number = ? OR to_account_number = ?)");
            params.add(linked);
            params.add(linked);
        }
        if (accountFilter != null && !accountFilter.isBlank() && !"ALL".equalsIgnoreCase(accountFilter)) {
            String acct = accountFilter.trim().toUpperCase();
            where.append(" AND (from_account_number = ? OR to_account_number = ?)");
            params.add(acct);
            params.add(acct);
        }
        if (typeFilter != null && !typeFilter.isBlank() && !"ALL".equalsIgnoreCase(typeFilter)) {
            where.append(" AND tx_type = ?");
            params.add(typeFilter.trim().toUpperCase());
        }
        if (query != null && !query.isBlank()) {
            String like = "%" + query.trim().toLowerCase() + "%";
            where.append(" AND (LOWER(tx_reference) LIKE ? OR LOWER(description) LIKE ? OR LOWER(COALESCE(from_account_number,'')) LIKE ? OR LOWER(COALESCE(to_account_number,'')) LIKE ?)");
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }

        String baseFrom = " FROM transactions" + where;
        try (Connection conn = DatabaseConnectionFactory.getConnection()) {
            int totalItems = countQuery(conn, "SELECT COUNT(*)" + baseFrom, params);
            int totalPages = Math.max(1, (int) Math.ceil((double) totalItems / safeSize));
            int boundedPage = Math.min(safePage, totalPages);
            int offset = (boundedPage - 1) * safeSize;

            String selectSql = """
                    SELECT id, tx_reference, from_account_number, to_account_number, tx_type, amount, status, description, scheduled_date, initiated_by, created_at
                    """ + baseFrom + " ORDER BY id DESC LIMIT ? OFFSET ?";
            List<TransactionRecord> items = new ArrayList<>();
            try (PreparedStatement ps = conn.prepareStatement(selectSql)) {
                int idx = bindParams(ps, params);
                ps.setInt(idx++, safeSize);
                ps.setInt(idx, offset);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        items.add(mapTransaction(rs));
                    }
                }
            }
            return new PagedResult<>(items, boundedPage, safeSize, totalItems, totalPages);
        } catch (SQLException e) {
            LOG.error("Transaction search failed", e);
            return new PagedResult<>(List.of(), 1, safeSize, 0, 1);
        }
    }

    public String exportTransactionsCsv(User actor, String accountFilter, String typeFilter, String query) {
        PagedResult<TransactionRecord> all = searchTransactions(actor, accountFilter, typeFilter, query, 1, 5000);
        StringBuilder sb = new StringBuilder();
        sb.append("Reference,Type,FromAccount,ToAccount,Amount (INR),Status,Description,InitiatedBy,CreatedAt\n");
        for (TransactionRecord tx : all.items()) {
            sb.append(csvEscape(tx.txReference())).append(',')
                    .append(csvEscape(tx.txType())).append(',')
                    .append(csvEscape(tx.fromAccountNumber() == null ? "-" : tx.fromAccountNumber())).append(',')
                    .append(csvEscape(tx.toAccountNumber() == null ? "-" : tx.toAccountNumber())).append(',')
                    .append(tx.amount().toPlainString()).append(',')
                    .append(csvEscape(tx.status())).append(',')
                    .append(csvEscape(tx.description())).append(',')
                    .append(csvEscape(tx.initiatedBy())).append(',')
                    .append(csvEscape(tx.createdAt() == null ? "" : tx.createdAt().toString()))
                    .append('\n');
        }
        return sb.toString();
    }

    public PagedResult<AuditLog> searchAuditLogs(String actionFilter, String query, int page, int pageSize) {
        int safePage = Math.max(1, page);
        int safeSize = Math.max(1, Math.min(100, pageSize));
        StringBuilder where = new StringBuilder(" WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (actionFilter != null && !actionFilter.isBlank() && !"ALL".equalsIgnoreCase(actionFilter)) {
            where.append(" AND action = ?");
            params.add(actionFilter.trim().toUpperCase());
        }
        if (query != null && !query.isBlank()) {
            String like = "%" + query.trim().toLowerCase() + "%";
            where.append(" AND (LOWER(actor_email) LIKE ? OR LOWER(target_entity) LIKE ? OR LOWER(details) LIKE ? OR LOWER(action) LIKE ?)");
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }

        String baseFrom = " FROM audit_logs" + where;
        try (Connection conn = DatabaseConnectionFactory.getConnection()) {
            int totalItems = countQuery(conn, "SELECT COUNT(*)" + baseFrom, params);
            int totalPages = Math.max(1, (int) Math.ceil((double) totalItems / safeSize));
            int boundedPage = Math.min(safePage, totalPages);
            int offset = (boundedPage - 1) * safeSize;

            String selectSql = "SELECT id, actor_email, actor_role, action, target_entity, details, ip_address, created_at"
                    + baseFrom + " ORDER BY id DESC LIMIT ? OFFSET ?";
            List<AuditLog> items = new ArrayList<>();
            try (PreparedStatement ps = conn.prepareStatement(selectSql)) {
                int idx = bindParams(ps, params);
                ps.setInt(idx++, safeSize);
                ps.setInt(idx, offset);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        items.add(new AuditLog(
                                rs.getLong("id"),
                                rs.getString("actor_email"),
                                rs.getString("actor_role"),
                                rs.getString("action"),
                                rs.getString("target_entity"),
                                rs.getString("details"),
                                rs.getString("ip_address"),
                                rs.getTimestamp("created_at")
                        ));
                    }
                }
            }
            return new PagedResult<>(items, boundedPage, safeSize, totalItems, totalPages);
        } catch (SQLException e) {
            LOG.error("Audit log search failed", e);
            return new PagedResult<>(List.of(), 1, safeSize, 0, 1);
        }
    }

    public OperationResult<User> updateProfile(User actor, String fullName, String phone, String city,
                                               boolean twoFactorEnabled, boolean txAlertsEnabled) {
        if (fullName == null || fullName.isBlank() || phone == null || phone.isBlank() || city == null || city.isBlank()) {
            return OperationResult.fail("Full name, phone, and city cannot be empty.");
        }
        try (Connection conn = DatabaseConnectionFactory.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE users SET full_name = ?, phone = ?, city = ?, two_factor_enabled = ?, tx_alerts_enabled = ? WHERE LOWER(email) = ?")) {
                    ps.setString(1, fullName.trim());
                    ps.setString(2, phone.trim());
                    ps.setString(3, city.trim());
                    ps.setBoolean(4, twoFactorEnabled);
                    ps.setBoolean(5, txAlertsEnabled);
                    ps.setString(6, actor.email().toLowerCase());
                    ps.executeUpdate();
                }
                try (PreparedStatement custPs = conn.prepareStatement(
                        "UPDATE customers SET full_name = ?, phone = ?, city = ? WHERE LOWER(email) = ?")) {
                    custPs.setString(1, fullName.trim());
                    custPs.setString(2, phone.trim());
                    custPs.setString(3, city.trim());
                    custPs.setString(4, actor.email().toLowerCase());
                    custPs.executeUpdate();
                }
                insertAudit(conn, actor.email(), actor.role(), "PROFILE_UPDATED", actor.email(),
                        "Updated profile settings (2FA=" + twoFactorEnabled + ", alerts=" + txAlertsEnabled + ")");
                conn.commit();
                return OperationResult.ok("Profile and security preferences updated.", getUserByEmail(actor.email()));
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            LOG.error("Profile update failed", e);
            return OperationResult.fail("Failed to update profile: " + e.getMessage());
        }
    }

    // --- Internal transactional helpers ---

    private Account lockAccountForUpdate(Connection conn, String accountNumber) throws SQLException {
        String sql = """
                SELECT a.id, a.account_number, a.customer_id, c.full_name, c.email,
                       a.account_type, a.balance, a.daily_limit, a.status, a.freeze_reason,
                       a.currency, a.created_at
                FROM accounts a
                INNER JOIN customers c ON a.customer_id = c.id
                WHERE a.account_number = ?
                FOR UPDATE
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapAccount(rs) : null;
            }
        }
    }

    private Account findAccountByNumber(Connection conn, String accountNumber) throws SQLException {
        String sql = """
                SELECT a.id, a.account_number, a.customer_id, c.full_name, c.email,
                       a.account_type, a.balance, a.daily_limit, a.status, a.freeze_reason,
                       a.currency, a.created_at
                FROM accounts a
                INNER JOIN customers c ON a.customer_id = c.id
                WHERE a.account_number = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapAccount(rs) : null;
            }
        }
    }

    private Loan lockLoanForUpdate(Connection conn, String loanNumber) throws SQLException {
        String sql = """
                SELECT id, loan_number, applicant_email, target_account_number, loan_type,
                       principal_amount, annual_interest_rate, tenure_months, monthly_emi,
                       purpose, status, reviewed_by, review_notes, created_at
                FROM loans WHERE loan_number = ? FOR UPDATE
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, loanNumber);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapLoan(rs) : null;
            }
        }
    }

    private Loan findLoanByNumber(Connection conn, String loanNumber) throws SQLException {
        String sql = """
                SELECT id, loan_number, applicant_email, target_account_number, loan_type,
                       principal_amount, annual_interest_rate, tenure_months, monthly_emi,
                       purpose, status, reviewed_by, review_notes, created_at
                FROM loans WHERE loan_number = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, loanNumber);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapLoan(rs) : null;
            }
        }
    }

    private BigDecimal getTodayOutgoingTotal(Connection conn, String accountNumber) throws SQLException {
        String sql = """
                SELECT COALESCE(SUM(amount), 0.00)
                FROM transactions
                WHERE from_account_number = ?
                  AND status = 'COMPLETED'
                  AND DATE(created_at) = CURRENT_DATE()
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getBigDecimal(1) : BigDecimal.ZERO;
            }
        }
    }

    private String insertTransaction(Connection conn, String fromAcct, String toAcct, String txType,
                                     BigDecimal amount, String status, String description,
                                     LocalDate scheduledDate, String initiatedBy) throws SQLException {
        String txRef = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String sql = """
                INSERT INTO transactions (tx_reference, from_account_number, to_account_number, tx_type, amount, status, description, scheduled_date, initiated_by)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, txRef);
            ps.setString(2, fromAcct);
            ps.setString(3, toAcct);
            ps.setString(4, txType);
            ps.setBigDecimal(5, amount);
            ps.setString(6, status);
            ps.setString(7, description);
            if (scheduledDate == null) {
                ps.setNull(8, Types.DATE);
            } else {
                ps.setDate(8, Date.valueOf(scheduledDate));
            }
            ps.setString(9, initiatedBy);
            ps.executeUpdate();
        }
        return txRef;
    }

    private TransactionRecord findTransactionByRef(Connection conn, String txRef) throws SQLException {
        String sql = "SELECT id, tx_reference, from_account_number, to_account_number, tx_type, amount, status, description, scheduled_date, initiated_by, created_at FROM transactions WHERE tx_reference = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, txRef);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapTransaction(rs) : null;
            }
        }
    }

    private void insertAudit(Connection conn, String email, String role, String action,
                             String targetEntity, String details) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO audit_logs (actor_email, actor_role, action, target_entity, details, ip_address) VALUES (?, ?, ?, ?, ?, '127.0.0.1')")) {
            ps.setString(1, email);
            ps.setString(2, role);
            ps.setString(3, action);
            ps.setString(4, targetEntity);
            ps.setString(5, details);
            ps.executeUpdate();
        }
    }

    private void recordAuditSafe(String email, String role, String action, String target, String details, String ip) {
        try (Connection conn = DatabaseConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "INSERT INTO audit_logs (actor_email, actor_role, action, target_entity, details, ip_address) VALUES (?, ?, ?, ?, ?, ?)")) {
            ps.setString(1, email);
            ps.setString(2, role);
            ps.setString(3, action);
            ps.setString(4, target);
            ps.setString(5, details);
            ps.setString(6, ip == null ? "127.0.0.1" : ip);
            ps.executeUpdate();
        } catch (SQLException e) {
            LOG.warn("Could not write audit log {}: {}", action, e.getMessage());
        }
    }

    private boolean existsEmail(Connection conn, String table, String email) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM " + table + " WHERE LOWER(email) = ?")) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private String nextCode(Connection conn, String table, String column, String prefix, int start) throws SQLException {
        String sql = "SELECT " + column + " FROM " + table + " ORDER BY id DESC LIMIT 1";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                String last = rs.getString(1);
                String digits = last.replaceAll("\\D+", "");
                if (!digits.isEmpty()) {
                    return prefix + (Integer.parseInt(digits) + 1);
                }
            }
        }
        return prefix + start;
    }

    private int countQuery(Connection conn, String sql, List<Object> params) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            bindParams(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private int bindParams(PreparedStatement ps, List<Object> params) throws SQLException {
        int idx = 1;
        for (Object p : params) {
            ps.setObject(idx++, p);
        }
        return idx;
    }

    private boolean hasMoreThanTwoDecimals(BigDecimal value) {
        return value.stripTrailingZeros().scale() > 2;
    }

    private String safeAccount(User user) {
        return user.linkedAccountNumber() == null ? "__NONE__" : user.linkedAccountNumber();
    }

    private String csvEscape(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    private User mapUser(ResultSet rs) throws SQLException {
        return new User(
                rs.getLong("id"),
                rs.getString("email"),
                rs.getString("full_name"),
                rs.getString("role"),
                rs.getString("phone"),
                rs.getString("city"),
                rs.getBoolean("two_factor_enabled"),
                rs.getBoolean("tx_alerts_enabled"),
                rs.getString("linked_account_number"),
                rs.getTimestamp("created_at")
        );
    }

    private Account mapAccount(ResultSet rs) throws SQLException {
        return new Account(
                rs.getLong("id"),
                rs.getString("account_number"),
                rs.getLong("customer_id"),
                rs.getString("full_name"),
                rs.getString("email"),
                rs.getString("account_type"),
                rs.getBigDecimal("balance"),
                rs.getBigDecimal("daily_limit"),
                rs.getString("status"),
                rs.getString("freeze_reason"),
                rs.getString("currency"),
                rs.getTimestamp("created_at")
        );
    }

    private TransactionRecord mapTransaction(ResultSet rs) throws SQLException {
        Date sched = rs.getDate("scheduled_date");
        return new TransactionRecord(
                rs.getLong("id"),
                rs.getString("tx_reference"),
                rs.getString("from_account_number"),
                rs.getString("to_account_number"),
                rs.getString("tx_type"),
                rs.getBigDecimal("amount"),
                rs.getString("status"),
                rs.getString("description"),
                sched == null ? null : sched.toString(),
                rs.getString("initiated_by"),
                rs.getTimestamp("created_at")
        );
    }

    private Beneficiary mapBeneficiary(ResultSet rs) throws SQLException {
        return new Beneficiary(
                rs.getLong("id"),
                rs.getString("owner_email"),
                rs.getString("beneficiary_name"),
                rs.getString("account_number"),
                rs.getString("bank_name"),
                rs.getString("ifsc_or_routing"),
                rs.getString("nickname"),
                rs.getBoolean("verified"),
                rs.getTimestamp("created_at")
        );
    }

    private Loan mapLoan(ResultSet rs) throws SQLException {
        return new Loan(
                rs.getLong("id"),
                rs.getString("loan_number"),
                rs.getString("applicant_email"),
                rs.getString("target_account_number"),
                rs.getString("loan_type"),
                rs.getBigDecimal("principal_amount"),
                rs.getBigDecimal("annual_interest_rate"),
                rs.getInt("tenure_months"),
                rs.getBigDecimal("monthly_emi"),
                rs.getString("purpose"),
                rs.getString("status"),
                rs.getString("reviewed_by"),
                rs.getString("review_notes"),
                rs.getTimestamp("created_at")
        );
    }
}
