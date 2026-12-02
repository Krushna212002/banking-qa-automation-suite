package com.banking.qa.db;

import com.banking.qa.config.PasswordUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Creates normalized MySQL 8 schema tables and seeds deterministic Marathi enterprise banking data in INR.
 */
public final class DatabaseInitializer {

    private static final Logger LOG = LogManager.getLogger(DatabaseInitializer.class);

    private DatabaseInitializer() {
    }

    public static synchronized void initialize() {
        LOG.info("Initializing NeoBank MySQL schema and Marathi/INR seed data...");
        try (Connection conn = DatabaseConnectionFactory.getConnection()) {
            conn.setAutoCommit(false);
            try {
                resetSchema(conn);
                seedUsers(conn);
                seedCustomersAndAccounts(conn);
                seedBeneficiaries(conn);
                seedLoans(conn);
                seedTransactions(conn);
                seedAuditLogs(conn);
                conn.commit();
                LOG.info("NeoBank database schema and seed data initialized successfully.");
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to initialize banking_qa database", e);
        }
    }

    private static void resetSchema(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("SET FOREIGN_KEY_CHECKS = 0");
            stmt.execute("DROP TABLE IF EXISTS audit_logs");
            stmt.execute("DROP TABLE IF EXISTS loans");
            stmt.execute("DROP TABLE IF EXISTS beneficiaries");
            stmt.execute("DROP TABLE IF EXISTS transactions");
            stmt.execute("DROP TABLE IF EXISTS accounts");
            stmt.execute("DROP TABLE IF EXISTS customers");
            stmt.execute("DROP TABLE IF EXISTS users");
            stmt.execute("SET FOREIGN_KEY_CHECKS = 1");

            stmt.execute("""
                    CREATE TABLE users (
                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                        email VARCHAR(150) NOT NULL UNIQUE,
                        password_hash VARCHAR(255) NOT NULL,
                        full_name VARCHAR(150) NOT NULL,
                        role ENUM('ADMIN', 'CUSTOMER') NOT NULL,
                        phone VARCHAR(30) NOT NULL,
                        city VARCHAR(100) NOT NULL,
                        two_factor_enabled BOOLEAN NOT NULL DEFAULT FALSE,
                        tx_alerts_enabled BOOLEAN NOT NULL DEFAULT TRUE,
                        linked_account_number VARCHAR(30) NULL,
                        created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
                    """);

            stmt.execute("""
                    CREATE TABLE customers (
                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                        customer_code VARCHAR(30) NOT NULL UNIQUE,
                        full_name VARCHAR(150) NOT NULL,
                        email VARCHAR(150) NOT NULL UNIQUE,
                        phone VARCHAR(30) NOT NULL,
                        city VARCHAR(100) NOT NULL,
                        kyc_status VARCHAR(30) NOT NULL DEFAULT 'VERIFIED',
                        risk_tier VARCHAR(30) NOT NULL DEFAULT 'LOW',
                        created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
                    """);

            stmt.execute("""
                    CREATE TABLE accounts (
                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                        account_number VARCHAR(30) NOT NULL UNIQUE,
                        customer_id BIGINT NOT NULL,
                        account_type ENUM('SAVINGS', 'CURRENT', 'SALARY') NOT NULL,
                        balance DECIMAL(15,2) NOT NULL DEFAULT 0.00,
                        daily_limit DECIMAL(15,2) NOT NULL DEFAULT 100000.00,
                        status ENUM('ACTIVE', 'FROZEN') NOT NULL DEFAULT 'ACTIVE',
                        freeze_reason VARCHAR(255) NULL,
                        currency VARCHAR(10) NOT NULL DEFAULT 'INR',
                        created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                        CONSTRAINT fk_accounts_customer FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE CASCADE,
                        INDEX idx_accounts_status (status),
                        INDEX idx_accounts_type (account_type)
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
                    """);

            stmt.execute("""
                    CREATE TABLE transactions (
                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                        tx_reference VARCHAR(40) NOT NULL UNIQUE,
                        from_account_number VARCHAR(30) NULL,
                        to_account_number VARCHAR(30) NULL,
                        tx_type ENUM('TRANSFER', 'DEPOSIT', 'WITHDRAWAL', 'LOAN_DISBURSAL', 'SCHEDULED_TRANSFER') NOT NULL,
                        amount DECIMAL(15,2) NOT NULL,
                        status ENUM('COMPLETED', 'SCHEDULED', 'FAILED') NOT NULL DEFAULT 'COMPLETED',
                        description VARCHAR(255) NOT NULL,
                        scheduled_date DATE NULL,
                        initiated_by VARCHAR(150) NOT NULL,
                        created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        INDEX idx_tx_from (from_account_number),
                        INDEX idx_tx_to (to_account_number),
                        INDEX idx_tx_type (tx_type),
                        INDEX idx_tx_created (created_at)
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
                    """);

            stmt.execute("""
                    CREATE TABLE beneficiaries (
                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                        owner_email VARCHAR(150) NOT NULL,
                        beneficiary_name VARCHAR(150) NOT NULL,
                        account_number VARCHAR(30) NOT NULL,
                        bank_name VARCHAR(120) NOT NULL,
                        ifsc_or_routing VARCHAR(40) NOT NULL,
                        nickname VARCHAR(80) NULL,
                        verified BOOLEAN NOT NULL DEFAULT TRUE,
                        created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        UNIQUE KEY uk_owner_beneficiary_acct (owner_email, account_number),
                        INDEX idx_beneficiary_owner (owner_email)
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
                    """);

            stmt.execute("""
                    CREATE TABLE loans (
                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                        loan_number VARCHAR(30) NOT NULL UNIQUE,
                        applicant_email VARCHAR(150) NOT NULL,
                        target_account_number VARCHAR(30) NOT NULL,
                        loan_type ENUM('PERSONAL', 'HOME', 'AUTO') NOT NULL,
                        principal_amount DECIMAL(15,2) NOT NULL,
                        annual_interest_rate DECIMAL(5,2) NOT NULL,
                        tenure_months INT NOT NULL,
                        monthly_emi DECIMAL(15,2) NOT NULL,
                        purpose VARCHAR(255) NOT NULL,
                        status ENUM('PENDING', 'APPROVED', 'REJECTED') NOT NULL DEFAULT 'PENDING',
                        reviewed_by VARCHAR(150) NULL,
                        review_notes VARCHAR(255) NULL,
                        created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                        INDEX idx_loans_status (status),
                        INDEX idx_loans_applicant (applicant_email)
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
                    """);

            stmt.execute("""
                    CREATE TABLE audit_logs (
                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                        actor_email VARCHAR(150) NOT NULL,
                        actor_role VARCHAR(30) NOT NULL,
                        action VARCHAR(80) NOT NULL,
                        target_entity VARCHAR(100) NOT NULL,
                        details VARCHAR(500) NOT NULL,
                        ip_address VARCHAR(60) NOT NULL DEFAULT '127.0.0.1',
                        created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        INDEX idx_audit_action (action),
                        INDEX idx_audit_created (created_at)
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
                    """);
        }
    }

    private static void seedUsers(Connection conn) throws SQLException {
        String sql = """
                INSERT INTO users (email, password_hash, full_name, role, phone, city, two_factor_enabled, tx_alerts_enabled, linked_account_number)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            insertUser(ps, "admin@neobank.test", "Bank@123", "Omkar Pendharkar", "ADMIN",
                    "+91-8263859253", "Nashik", true, true, null);
            insertUser(ps, "atharva.kulkarni@neobank.test", "Customer@123", "Atharva Kulkarni", "CUSTOMER",
                    "+91-20-6712-4142", "Pune", false, true, "ACC1001");
        }
    }

    private static void insertUser(PreparedStatement ps, String email, String password, String fullName,
                                   String role, String phone, String city, boolean twoFa,
                                   boolean txAlerts, String linkedAccount) throws SQLException {
        ps.setString(1, email);
        ps.setString(2, PasswordUtil.hashPassword(password));
        ps.setString(3, fullName);
        ps.setString(4, role);
        ps.setString(5, phone);
        ps.setString(6, city);
        ps.setBoolean(7, twoFa);
        ps.setBoolean(8, txAlerts);
        ps.setString(9, linkedAccount);
        ps.executeUpdate();
    }

    private static void seedCustomersAndAccounts(Connection conn) throws SQLException {
        Object[][] records = {
                {"CUST-1001", "Atharva Kulkarni", "atharva.kulkarni@neobank.test", "+91-20-6712-4142", "Pune", "VERIFIED", "LOW",
                        "ACC1001", "SAVINGS", "85000.00", "25000.00", "ACTIVE", null},
                {"CUST-1002", "Snehal Patil", "snehal.patil@neobank.test", "+91-22-4091-1002", "Mumbai", "VERIFIED", "LOW",
                        "ACC1002", "CURRENT", "142500.00", "50000.00", "ACTIVE", null},
                {"CUST-1003", "Omkar Joshi", "omkar.joshi@neobank.test", "+91-253-241-1003", "Nashik", "VERIFIED", "LOW",
                        "ACC1003", "SALARY", "48200.00", "20000.00", "ACTIVE", null},
                {"CUST-1004", "Pranali Gokhale", "pranali.gokhale@neobank.test", "+91-712-254-1004", "Nagpur", "REVIEW", "MEDIUM",
                        "ACC1004", "SAVINGS", "19500.00", "15000.00", "FROZEN", "Pending enhanced KYC document verification"},
                {"CUST-1005", "Siddharth Sawant", "siddharth.sawant@neobank.test", "+91-22-2534-1005", "Thane", "VERIFIED", "LOW",
                        "ACC1005", "CURRENT", "215000.00", "75000.00", "ACTIVE", null},
                {"CUST-1006", "Madhuri Chitale", "madhuri.chitale@neobank.test", "+91-231-265-1006", "Kolhapur", "VERIFIED", "LOW",
                        "ACC1006", "SAVINGS", "64300.00", "25000.00", "ACTIVE", null},
                {"CUST-1007", "Rohit Bhosale", "rohit.bhosale@neobank.test", "+91-2162-234-1007", "Satara", "VERIFIED", "LOW",
                        "ACC1007", "SALARY", "52800.00", "20000.00", "ACTIVE", null},
                {"CUST-1008", "Tejaswini Marathe", "tejaswini.marathe@neobank.test", "+91-233-237-1008", "Sangli", "HOLD", "HIGH",
                        "ACC1008", "CURRENT", "31000.00", "30000.00", "FROZEN", "Unusual cross-border wire velocity alert"},
                {"CUST-1009", "Mandar Phadke", "mandar.phadke@neobank.test", "+91-20-2543-1009", "Pune", "VERIFIED", "LOW",
                        "ACC1009", "SAVINGS", "97450.00", "35000.00", "ACTIVE", null},
                {"CUST-1010", "Kalyani Oak", "kalyani.oak@neobank.test", "+91-22-2640-1010", "Mumbai", "VERIFIED", "LOW",
                        "ACC1010", "CURRENT", "175000.00", "60000.00", "ACTIVE", null}
        };

        String custSql = """
                INSERT INTO customers (customer_code, full_name, email, phone, city, kyc_status, risk_tier)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        String acctSql = """
                INSERT INTO accounts (account_number, customer_id, account_type, balance, daily_limit, status, freeze_reason, currency)
                VALUES (?, ?, ?, ?, ?, ?, ?, 'INR')
                """;

        try (PreparedStatement custPs = conn.prepareStatement(custSql, Statement.RETURN_GENERATED_KEYS);
             PreparedStatement acctPs = conn.prepareStatement(acctSql)) {
            for (Object[] r : records) {
                custPs.setString(1, (String) r[0]);
                custPs.setString(2, (String) r[1]);
                custPs.setString(3, (String) r[2]);
                custPs.setString(4, (String) r[3]);
                custPs.setString(5, (String) r[4]);
                custPs.setString(6, (String) r[5]);
                custPs.setString(7, (String) r[6]);
                custPs.executeUpdate();

                try (var keys = custPs.getGeneratedKeys()) {
                    keys.next();
                    long customerId = keys.getLong(1);
                    acctPs.setString(1, (String) r[7]);
                    acctPs.setLong(2, customerId);
                    acctPs.setString(3, (String) r[8]);
                    acctPs.setBigDecimal(4, new BigDecimal((String) r[9]));
                    acctPs.setBigDecimal(5, new BigDecimal((String) r[10]));
                    acctPs.setString(6, (String) r[11]);
                    acctPs.setString(7, (String) r[12]);
                    acctPs.executeUpdate();
                }
            }
        }
    }

    private static void seedBeneficiaries(Connection conn) throws SQLException {
        String sql = """
                INSERT INTO beneficiaries (owner_email, beneficiary_name, account_number, bank_name, ifsc_or_routing, nickname, verified)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            insertBeneficiary(ps, "atharva.kulkarni@neobank.test", "Snehal Patil", "ACC1002", "HDFC Bank", "HDFC0000148", "Snehal Ops", true);
            insertBeneficiary(ps, "atharva.kulkarni@neobank.test", "Suhasini Kale", "ACC1003", "State Bank of India", "SBIN0000454", "Suhasini Nashik", true);
            insertBeneficiary(ps, "atharva.kulkarni@neobank.test", "Nikhil Tendulkar", "ACC1005", "ICICI Bank", "ICIC0000005", "Nikhil Treasury", true);
            insertBeneficiary(ps, "admin@neobank.test", "Atharva Kulkarni", "ACC1001", "HDFC Bank", "HDFC0000148", "Retail Demo", true);
            insertBeneficiary(ps, "admin@neobank.test", "Snehal Patil", "ACC1002", "State Bank of India", "SBIN0000454", "Snehal Corp", true);
        }
    }

    private static void insertBeneficiary(PreparedStatement ps, String owner, String name, String acct,
                                          String bank, String routing, String nickname, boolean verified) throws SQLException {
        ps.setString(1, owner);
        ps.setString(2, name);
        ps.setString(3, acct);
        ps.setString(4, bank);
        ps.setString(5, routing);
        ps.setString(6, nickname);
        ps.setBoolean(7, verified);
        ps.executeUpdate();
    }

    private static void seedLoans(Connection conn) throws SQLException {
        String sql = """
                INSERT INTO loans (loan_number, applicant_email, target_account_number, loan_type, principal_amount, annual_interest_rate, tenure_months, monthly_emi, purpose, status, reviewed_by, review_notes)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            BigDecimal p1 = new BigDecimal("15000.00");
            BigDecimal r1 = new BigDecimal("10.50");
            int t1 = 24;
            insertLoan(ps, "LN-1001", "atharva.kulkarni@neobank.test", "ACC1001", "PERSONAL",
                    p1, r1, t1, calculateMonthlyEmi(p1, r1, t1),
                    "Home office workstation and solar backup upgrade in Pune", "PENDING", null, null);

            BigDecimal p2 = new BigDecimal("120000.00");
            BigDecimal r2 = new BigDecimal("8.25");
            int t2 = 120;
            insertLoan(ps, "LN-1002", "atharva.kulkarni@neobank.test", "ACC1001", "HOME",
                    p2, r2, t2, calculateMonthlyEmi(p2, r2, t2),
                    "Kothrud residential property bridge financing", "APPROVED", "admin@neobank.test",
                    "Verified income coverage and prime credit tier");
        }
    }

    private static void insertLoan(PreparedStatement ps, String loanNo, String applicant, String targetAcct,
                                   String type, BigDecimal principal, BigDecimal rate, int tenure,
                                   BigDecimal emi, String purpose, String status, String reviewedBy,
                                   String notes) throws SQLException {
        ps.setString(1, loanNo);
        ps.setString(2, applicant);
        ps.setString(3, targetAcct);
        ps.setString(4, type);
        ps.setBigDecimal(5, principal);
        ps.setBigDecimal(6, rate);
        ps.setInt(7, tenure);
        ps.setBigDecimal(8, emi);
        ps.setString(9, purpose);
        ps.setString(10, status);
        ps.setString(11, reviewedBy);
        ps.setString(12, notes);
        ps.executeUpdate();
    }

    private static void seedTransactions(Connection conn) throws SQLException {
        String sql = """
                INSERT INTO transactions (tx_reference, from_account_number, to_account_number, tx_type, amount, status, description, scheduled_date, initiated_by)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            insertTx(ps, "TXN-2026-0001", null, "ACC1001", "DEPOSIT", "50000.00", "COMPLETED",
                    "Initial wealth account funding", null, "atharva.kulkarni@neobank.test");
            insertTx(ps, "TXN-2026-0002", null, "ACC1001", "LOAN_DISBURSAL", "120000.00", "COMPLETED",
                    "Disbursal for approved loan LN-1002", null, "admin@neobank.test");
            insertTx(ps, "TXN-2026-0003", "ACC1001", "ACC1002", "TRANSFER", "4500.00", "COMPLETED",
                    "Q4 consulting retainer settlement", null, "atharva.kulkarni@neobank.test");
            insertTx(ps, "TXN-2026-0004", "ACC1002", "ACC1005", "TRANSFER", "12500.00", "COMPLETED",
                    "Mumbai-Thane treasury liquidity sweep", null, "admin@neobank.test");
            insertTx(ps, "TXN-2026-0005", "ACC1005", "ACC1003", "TRANSFER", "6200.00", "COMPLETED",
                    "Nashik payroll disbursement batch #44", null, "admin@neobank.test");
            insertTx(ps, "TXN-2026-0006", "ACC1001", null, "WITHDRAWAL", "1200.00", "COMPLETED",
                    "ATM card cash withdrawal Pune FC Road", null, "atharva.kulkarni@neobank.test");
            insertTx(ps, "TXN-2026-0007", null, "ACC1009", "DEPOSIT", "25000.00", "COMPLETED",
                    "Quarterly dividend reinvestment", null, "admin@neobank.test");
            insertTx(ps, "TXN-2026-0008", "ACC1010", "ACC1006", "TRANSFER", "8400.00", "COMPLETED",
                    "Kolhapur vendor invoice settlement INV-892", null, "admin@neobank.test");
        }
    }

    private static void insertTx(PreparedStatement ps, String ref, String fromAcct, String toAcct,
                                 String type, String amount, String status, String desc,
                                 String scheduledDate, String initiatedBy) throws SQLException {
        ps.setString(1, ref);
        ps.setString(2, fromAcct);
        ps.setString(3, toAcct);
        ps.setString(4, type);
        ps.setBigDecimal(5, new BigDecimal(amount));
        ps.setString(6, status);
        ps.setString(7, desc);
        if (scheduledDate == null) {
            ps.setNull(8, java.sql.Types.DATE);
        } else {
            ps.setDate(8, java.sql.Date.valueOf(scheduledDate));
        }
        ps.setString(9, initiatedBy);
        ps.executeUpdate();
    }

    private static void seedAuditLogs(Connection conn) throws SQLException {
        String sql = """
                INSERT INTO audit_logs (actor_email, actor_role, action, target_entity, details, ip_address)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            insertAudit(ps, "system@neobank.test", "ADMIN", "SYSTEM_BOOT", "banking_qa",
                    "Core banking ledger initialized with deterministic Marathi/INR enterprise seed dataset", "127.0.0.1");
            insertAudit(ps, "admin@neobank.test", "ADMIN", "ACCOUNT_FROZEN", "ACC1004",
                    "Frozen pending enhanced KYC document verification (Nagpur branch)", "10.20.1.14");
            insertAudit(ps, "admin@neobank.test", "ADMIN", "ACCOUNT_FROZEN", "ACC1008",
                    "Frozen due to unusual cross-border wire velocity alert (Sangli branch)", "10.20.1.14");
            insertAudit(ps, "admin@neobank.test", "ADMIN", "LOAN_APPROVED", "LN-1002",
                    "Approved HOME loan LN-1002 (INR 1,20,000.00) by Omkar Pendharkar (Nashik) and credited ACC1001", "10.20.1.14");
            insertAudit(ps, "atharva.kulkarni@neobank.test", "CUSTOMER", "LOAN_APPLIED", "LN-1001",
                    "Submitted PERSONAL loan application for INR 15,000.00 over 24 months", "192.168.1.40");
        }
    }

    private static void insertAudit(PreparedStatement ps, String email, String role, String action,
                                    String target, String details, String ip) throws SQLException {
        ps.setString(1, email);
        ps.setString(2, role);
        ps.setString(3, action);
        ps.setString(4, target);
        ps.setString(5, details);
        ps.setString(6, ip);
        ps.executeUpdate();
    }

    public static BigDecimal calculateMonthlyEmi(BigDecimal principal, BigDecimal annualRatePercent, int tenureMonths) {
        if (tenureMonths <= 0) {
            throw new IllegalArgumentException("Tenure must be positive");
        }
        if (annualRatePercent.compareTo(BigDecimal.ZERO) <= 0) {
            return principal.divide(BigDecimal.valueOf(tenureMonths), 2, RoundingMode.HALF_UP);
        }
        MathContext mc = new MathContext(16, RoundingMode.HALF_UP);
        BigDecimal monthlyRate = annualRatePercent.divide(BigDecimal.valueOf(1200), mc);
        BigDecimal onePlusR = BigDecimal.ONE.add(monthlyRate, mc);
        BigDecimal factor = onePlusR.pow(tenureMonths, mc);
        BigDecimal numerator = principal.multiply(monthlyRate, mc).multiply(factor, mc);
        BigDecimal denominator = factor.subtract(BigDecimal.ONE, mc);
        return numerator.divide(denominator, 2, RoundingMode.HALF_UP);
    }
}
