package com.banking.qa.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 * Domain models and DTOs for the NeoBank core banking platform.
 */
public final class BankingModels {

    private BankingModels() {
    }

    public record User(
            long id,
            String email,
            String fullName,
            String role,
            String phone,
            String city,
            boolean twoFactorEnabled,
            boolean txAlertsEnabled,
            String linkedAccountNumber,
            Timestamp createdAt
    ) {
        public boolean isAdmin() {
            return "ADMIN".equalsIgnoreCase(role);
        }
    }

    public record Account(
            long id,
            String accountNumber,
            long customerId,
            String customerName,
            String customerEmail,
            String accountType,
            BigDecimal balance,
            BigDecimal dailyLimit,
            String status,
            String freezeReason,
            String currency,
            Timestamp createdAt
    ) {
    }

    public record TransactionRecord(
            long id,
            String txReference,
            String fromAccountNumber,
            String toAccountNumber,
            String txType,
            BigDecimal amount,
            String status,
            String description,
            String scheduledDate,
            String initiatedBy,
            Timestamp createdAt
    ) {
    }

    public record Beneficiary(
            long id,
            String ownerEmail,
            String beneficiaryName,
            String accountNumber,
            String bankName,
            String ifscOrRouting,
            String nickname,
            boolean verified,
            Timestamp createdAt
    ) {
    }

    public record Loan(
            long id,
            String loanNumber,
            String applicantEmail,
            String targetAccountNumber,
            String loanType,
            BigDecimal principalAmount,
            BigDecimal annualInterestRate,
            int tenureMonths,
            BigDecimal monthlyEmi,
            String purpose,
            String status,
            String reviewedBy,
            String reviewNotes,
            Timestamp createdAt
    ) {
    }

    public record AuditLog(
            long id,
            String actorEmail,
            String actorRole,
            String action,
            String targetEntity,
            String details,
            String ipAddress,
            Timestamp createdAt
    ) {
    }

    public record DashboardStats(
            BigDecimal totalLiquidity,
            int totalAccounts,
            int activeAccounts,
            int frozenAccounts,
            int pendingLoans,
            BigDecimal totalLoanBook,
            BigDecimal txVolume30d,
            int txCount30d,
            BigDecimal savingsLiquidity,
            BigDecimal currentLiquidity,
            BigDecimal salaryLiquidity
    ) {
    }

    public record PagedResult<T>(
            java.util.List<T> items,
            int page,
            int pageSize,
            int totalItems,
            int totalPages
    ) {
    }

    public record OperationResult<T>(
            boolean success,
            String message,
            T data
    ) {
        public static <T> OperationResult<T> ok(String message, T data) {
            return new OperationResult<>(true, message, data);
        }

        public static <T> OperationResult<T> fail(String message) {
            return new OperationResult<>(false, message, null);
        }
    }
}
