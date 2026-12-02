package com.banking.qa.app;

import java.math.BigDecimal;
import java.util.List;

/**
 * Renders clean, responsive NeoBank HTML pages with semantic data-testid attributes for deterministic Selenium locators.
 */
public final class HtmlTemplates {

    private HtmlTemplates() {
    }

    private static final String SHARED_STYLES = """
            <style>
                :root {
                    --bg: #0f172a;
                    --surface: #111827;
                    --card: #1e293b;
                    --border: #334155;
                    --text: #f8fafc;
                    --muted: #94a3b8;
                    --primary: #3b82f6;
                    --primary-hover: #2563eb;
                    --success-bg: #064e3b;
                    --success-text: #a7f3d0;
                    --error-bg: #7f1d1d;
                    --error-text: #fecaca;
                    --warn: #f59e0b;
                }
                * { box-sizing: border-box; margin: 0; padding: 0; }
                body {
                    font-family: 'Segoe UI', system-ui, -apple-system, sans-serif;
                    background: linear-gradient(135deg, #0b1120 0%, #172554 100%);
                    color: var(--text);
                    min-height: 100vh;
                    line-height: 1.5;
                }
                .navbar {
                    background: rgba(15, 23, 42, 0.95);
                    border-bottom: 1px solid var(--border);
                    padding: 1rem 2rem;
                    display: flex;
                    justify-content: space-between;
                    align-items: center;
                    flex-wrap: wrap;
                    gap: 1rem;
                }
                .brand {
                    font-size: 1.25rem;
                    font-weight: 700;
                    color: #60a5fa;
                    letter-spacing: 0.4px;
                }
                .nav-links { display: flex; gap: 0.75rem; align-items: center; flex-wrap: wrap; }
                .nav-links a {
                    color: var(--text);
                    text-decoration: none;
                    padding: 0.45rem 0.85rem;
                    border-radius: 6px;
                    font-size: 0.92rem;
                    border: 1px solid transparent;
                }
                .nav-links a:hover, .nav-links a.active {
                    background: var(--card);
                    border-color: var(--border);
                }
                .nav-links a.logout { color: #fca5a5; border-color: #7f1d1d; }
                .container { max-width: 1120px; margin: 2rem auto; padding: 0 1.25rem; }
                .card {
                    background: rgba(30, 41, 59, 0.94);
                    border: 1px solid var(--border);
                    border-radius: 12px;
                    padding: 1.5rem;
                    box-shadow: 0 12px 30px rgba(0, 0, 0, 0.3);
                    margin-bottom: 1.5rem;
                }
                .login-wrap { max-width: 440px; margin: 5rem auto; padding: 0 1rem; }
                h1, h2 { margin-bottom: 0.5rem; font-weight: 600; }
                .subtitle { color: var(--muted); margin-bottom: 1.25rem; font-size: 0.95rem; }
                .kpi-grid {
                    display: grid;
                    grid-template-columns: repeat(auto-fit, minmax(210px, 1fr));
                    gap: 1rem;
                    margin-bottom: 1.5rem;
                }
                .kpi-card {
                    background: var(--card);
                    border: 1px solid var(--border);
                    border-radius: 10px;
                    padding: 1.15rem;
                }
                .kpi-label { color: var(--muted); font-size: 0.85rem; text-transform: uppercase; }
                .kpi-value { font-size: 1.65rem; font-weight: 700; margin-top: 0.35rem; color: #93c5fd; }
                .form-grid { display: grid; gap: 1rem; max-width: 620px; }
                .form-group { display: flex; flex-direction: column; gap: 0.35rem; }
                label { font-size: 0.9rem; color: #cbd5e1; font-weight: 500; }
                input, select {
                    background: #0f172a;
                    color: var(--text);
                    border: 1px solid var(--border);
                    border-radius: 8px;
                    padding: 0.65rem 0.8rem;
                    font-size: 0.95rem;
                }
                input:focus, select:focus { outline: 2px solid var(--primary); border-color: transparent; }
                .btn {
                    background: var(--primary);
                    color: white;
                    border: none;
                    border-radius: 8px;
                    padding: 0.7rem 1.25rem;
                    font-size: 0.95rem;
                    font-weight: 600;
                    cursor: pointer;
                    width: fit-content;
                }
                .btn:hover { background: var(--primary-hover); }
                .alert {
                    padding: 0.85rem 1rem;
                    border-radius: 8px;
                    margin-bottom: 1.15rem;
                    font-weight: 500;
                    border: 1px solid transparent;
                }
                .alert-success { background: var(--success-bg); color: var(--success-text); border-color: #059669; }
                .alert-error { background: var(--error-bg); color: var(--error-text); border-color: #dc2626; }
                table { width: 100%; border-collapse: collapse; margin-top: 0.75rem; font-size: 0.92rem; }
                th, td {
                    text-align: left;
                    padding: 0.75rem;
                    border-bottom: 1px solid var(--border);
                }
                th { color: var(--muted); font-weight: 600; background: rgba(15, 23, 42, 0.6); }
                .badge {
                    display: inline-block;
                    padding: 0.2rem 0.55rem;
                    border-radius: 999px;
                    font-size: 0.78rem;
                    font-weight: 700;
                }
                .badge-active, .badge-success { background: #065f46; color: #6ee7b7; }
                .badge-frozen, .badge-failed { background: #7f1d1d; color: #fca5a5; }
                .filter-bar { display: flex; gap: 0.75rem; flex-wrap: wrap; align-items: end; margin-bottom: 1rem; }
            </style>
            """;

    public static String renderLoginPage(String errorMessage) {
        String alertHtml = errorMessage != null && !errorMessage.isBlank()
                ? "<div class='alert alert-error' data-testid='error-message'>" + escape(errorMessage) + "</div>"
                : "";
        return """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                    <meta charset="UTF-8">
                    <title>NeoBank Portal - Login</title>
                    %s
                </head>
                <body>
                    <div class="login-wrap">
                        <div class="card">
                            <div class="brand" style="margin-bottom: 0.75rem;">NeoBank Enterprise QA Portal</div>
                            <h1 data-testid="login-heading">Sign In</h1>
                            <p class="subtitle">Access core accounts, atomic transfers, and audit ledger</p>
                            %s
                            <form method="POST" action="/login" class="form-grid" novalidate>
                                <div class="form-group">
                                    <label for="email">Corporate Email</label>
                                    <input type="text" id="email" name="email" data-testid="email-input"
                                           placeholder="admin@neobank.test" autocomplete="username">
                                </div>
                                <div class="form-group">
                                    <label for="password">Password</label>
                                    <input type="password" id="password" name="password" data-testid="password-input"
                                           placeholder="Enter password" autocomplete="current-password">
                                </div>
                                <button type="submit" class="btn" data-testid="login-button">Sign In</button>
                            </form>
                        </div>
                    </div>
                </body>
                </html>
                """.formatted(SHARED_STYLES, alertHtml);
    }

    public static String renderDashboardPage(BankingService.UserSession session,
                                             BankingService.DashboardSummary summary) {
        StringBuilder rows = new StringBuilder();
        for (BankingService.AccountView acc : summary.accounts()) {
            String badgeClass = "ACTIVE".equalsIgnoreCase(acc.status()) ? "badge-active" : "badge-frozen";
            rows.append("""
                    <tr data-testid="account-row-%s">
                        <td data-testid="account-number-%s">%s</td>
                        <td data-testid="customer-name-%s">%s</td>
                        <td data-testid="customer-email-%s">%s</td>
                        <td data-testid="account-type-%s">%s</td>
                        <td data-testid="account-balance-%s">%.2f</td>
                        <td data-testid="account-limit-%s">%.2f</td>
                        <td><span class="badge %s" data-testid="account-status-%s">%s</span></td>
                    </tr>
                    """.formatted(
                    escape(acc.accountNumber()),
                    escape(acc.accountNumber()), escape(acc.accountNumber()),
                    escape(acc.accountNumber()), escape(acc.customerName()),
                    escape(acc.accountNumber()), escape(acc.email()),
                    escape(acc.accountNumber()), escape(acc.accountType()),
                    escape(acc.accountNumber()), acc.balance(),
                    escape(acc.accountNumber()), acc.dailyLimit(),
                    badgeClass, escape(acc.accountNumber()), escape(acc.status())
            ));
        }

        return """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                    <meta charset="UTF-8">
                    <title>NeoBank Portal - Dashboard</title>
                    %s
                </head>
                <body>
                    %s
                    <div class="container">
                        <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:1rem;">
                            <div>
                                <h1 data-testid="dashboard-heading">Executive Banking Dashboard</h1>
                                <p class="subtitle" data-testid="welcome-banner">Signed in as %s (%s)</p>
                            </div>
                        </div>

                        <div class="kpi-grid">
                            <div class="kpi-card">
                                <div class="kpi-label">Total Accounts</div>
                                <div class="kpi-value" data-testid="kpi-total-accounts">%d</div>
                            </div>
                            <div class="kpi-card">
                                <div class="kpi-label">Active Accounts</div>
                                <div class="kpi-value" data-testid="kpi-active-accounts">%d</div>
                            </div>
                            <div class="kpi-card">
                                <div class="kpi-label">Frozen Accounts</div>
                                <div class="kpi-value" data-testid="kpi-frozen-accounts">%d</div>
                            </div>
                            <div class="kpi-card">
                                <div class="kpi-label">Total Liquidity</div>
                                <div class="kpi-value" data-testid="kpi-total-liquidity">%.2f</div>
                            </div>
                        </div>

                        <div class="card">
                            <h2>Live Customer Accounts (MySQL)</h2>
                            <table data-testid="accounts-table">
                                <thead>
                                    <tr>
                                        <th>Account #</th>
                                        <th>Customer</th>
                                        <th>Email</th>
                                        <th>Type</th>
                                        <th>Balance</th>
                                        <th>Daily Limit</th>
                                        <th>Status</th>
                                    </tr>
                                </thead>
                                <tbody>%s</tbody>
                            </table>
                        </div>
                    </div>
                </body>
                </html>
                """.formatted(
                SHARED_STYLES,
                renderNavBar("dashboard"),
                escape(session.fullName()),
                escape(session.email()),
                summary.totalAccounts(),
                summary.activeAccounts(),
                summary.frozenAccounts(),
                summary.totalLiquidity(),
                rows.toString()
        );
    }

    public static String renderCreateAccountPage(String successMessage, String errorMessage) {
        String banner = renderBanner(successMessage, errorMessage);
        return """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                    <meta charset="UTF-8">
                    <title>NeoBank Portal - Create Account</title>
                    %s
                </head>
                <body>
                    %s
                    <div class="container">
                        <div class="card">
                            <h1 data-testid="create-account-heading">Open New Customer Account</h1>
                            <p class="subtitle">Creates customer profile and initial deposit transaction atomically in MySQL</p>
                            %s
                            <form method="POST" action="/create-account" class="form-grid" novalidate>
                                <div class="form-group">
                                    <label for="fullName">Customer Full Name</label>
                                    <input type="text" id="fullName" name="fullName" data-testid="full-name-input"
                                           placeholder="e.g., Meera Krishnan">
                                </div>
                                <div class="form-group">
                                    <label for="email">Customer Email</label>
                                    <input type="text" id="email" name="email" data-testid="customer-email-input"
                                           placeholder="e.g., meera.k@neobank.test">
                                </div>
                                <div class="form-group">
                                    <label for="phone">Phone Number</label>
                                    <input type="text" id="phone" name="phone" data-testid="phone-input"
                                           placeholder="+91-9810099999">
                                </div>
                                <div class="form-group">
                                    <label for="accountType">Account Type</label>
                                    <select id="accountType" name="accountType" data-testid="account-type-select">
                                        <option value="SAVINGS">SAVINGS</option>
                                        <option value="CURRENT">CURRENT</option>
                                    </select>
                                </div>
                                <div class="form-group">
                                    <label for="initialDeposit">Initial Deposit</label>
                                    <input type="text" id="initialDeposit" name="initialDeposit" data-testid="initial-deposit-input"
                                           placeholder="10000.00">
                                </div>
                                <button type="submit" class="btn" data-testid="create-account-submit">Create Account</button>
                            </form>
                        </div>
                    </div>
                </body>
                </html>
                """.formatted(SHARED_STYLES, renderNavBar("create-account"), banner);
    }

    public static String renderTransferPage(List<BankingService.AccountView> accounts,
                                            String successMessage, String errorMessage) {
        StringBuilder options = new StringBuilder();
        for (BankingService.AccountView acc : accounts) {
            options.append("<option value='")
                    .append(escape(acc.accountNumber()))
                    .append("'>")
                    .append(escape(acc.accountNumber()))
                    .append(" - ")
                    .append(escape(acc.customerName()))
                    .append(" (Balance: ")
                    .append(String.format("%.2f", acc.balance()))
                    .append(", ")
                    .append(escape(acc.status()))
                    .append(")</option>");
        }
        String banner = renderBanner(successMessage, errorMessage);
        return """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                    <meta charset="UTF-8">
                    <title>NeoBank Portal - Fund Transfer</title>
                    %s
                </head>
                <body>
                    %s
                    <div class="container">
                        <div class="card">
                            <h1 data-testid="transfer-heading">Atomic Fund Transfer</h1>
                            <p class="subtitle">Executes row-locked JDBC atomic debit and credit with daily limit enforcement</p>
                            %s
                            <form method="POST" action="/transfer" class="form-grid" novalidate>
                                <div class="form-group">
                                    <label for="fromAccount">Source Account</label>
                                    <select id="fromAccount" name="fromAccount" data-testid="from-account-select">
                                        %s
                                    </select>
                                </div>
                                <div class="form-group">
                                    <label for="toAccount">Destination Account</label>
                                    <select id="toAccount" name="toAccount" data-testid="to-account-select">
                                        %s
                                    </select>
                                </div>
                                <div class="form-group">
                                    <label for="amount">Transfer Amount</label>
                                    <input type="text" id="amount" name="amount" data-testid="amount-input"
                                           placeholder="e.g., 2500.00">
                                </div>
                                <button type="submit" class="btn" data-testid="transfer-submit">Execute Transfer</button>
                            </form>
                        </div>
                    </div>
                </body>
                </html>
                """.formatted(SHARED_STYLES, renderNavBar("transfer"), banner, options, options);
    }

    public static String renderTransactionsPage(List<BankingService.TransactionView> transactions,
                                                String accountFilter, String statusFilter, String searchFilter) {
        StringBuilder rows = new StringBuilder();
        for (BankingService.TransactionView tx : transactions) {
            String badgeClass = "SUCCESS".equalsIgnoreCase(tx.status()) ? "badge-success" : "badge-failed";
            rows.append("""
                    <tr data-testid="tx-row-%s">
                        <td data-testid="tx-ref-%s">%s</td>
                        <td data-testid="tx-from-%s">%s</td>
                        <td data-testid="tx-to-%s">%s</td>
                        <td data-testid="tx-amount-%s">%.2f</td>
                        <td><span class="badge %s" data-testid="tx-status-%s">%s</span></td>
                        <td data-testid="tx-reason-%s">%s</td>
                        <td data-testid="tx-time-%s">%s</td>
                    </tr>
                    """.formatted(
                    escape(tx.referenceId()),
                    escape(tx.referenceId()), escape(tx.referenceId()),
                    escape(tx.referenceId()), escape(tx.fromAccount()),
                    escape(tx.referenceId()), escape(tx.toAccount()),
                    escape(tx.referenceId()), tx.amount(),
                    badgeClass, escape(tx.referenceId()), escape(tx.status()),
                    escape(tx.referenceId()), escape(tx.failureReason()),
                    escape(tx.referenceId()), escape(tx.createdAt())
            ));
        }

        String selectedAll = isBlank(statusFilter) || "ALL".equalsIgnoreCase(statusFilter) ? "selected" : "";
        String selectedSuccess = "SUCCESS".equalsIgnoreCase(statusFilter) ? "selected" : "";
        String selectedFailed = "FAILED".equalsIgnoreCase(statusFilter) ? "selected" : "";

        return """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                    <meta charset="UTF-8">
                    <title>NeoBank Portal - Transactions Ledger</title>
                    %s
                </head>
                <body>
                    %s
                    <div class="container">
                        <div class="card">
                            <h1 data-testid="transactions-heading">Transactions Audit Ledger</h1>
                            <p class="subtitle">Real-time MySQL transaction log for committed and rejected transfers</p>
                            <form method="GET" action="/transactions" class="filter-bar">
                                <div class="form-group">
                                    <label for="account">Account #</label>
                                    <input type="text" id="account" name="account" data-testid="filter-account-input"
                                           value="%s" placeholder="e.g., ACC2001">
                                </div>
                                <div class="form-group">
                                    <label for="status">Status</label>
                                    <select id="status" name="status" data-testid="filter-status-select">
                                        <option value="ALL" %s>ALL</option>
                                        <option value="SUCCESS" %s>SUCCESS</option>
                                        <option value="FAILED" %s>FAILED</option>
                                    </select>
                                </div>
                                <div class="form-group">
                                    <label for="search">Keyword / Reference</label>
                                    <input type="text" id="search" name="search" data-testid="filter-search-input"
                                           value="%s" placeholder="TXN-...">
                                </div>
                                <button type="submit" class="btn" data-testid="filter-submit">Filter Ledger</button>
                            </form>

                            <table data-testid="transactions-table">
                                <thead>
                                    <tr>
                                        <th>Reference ID</th>
                                        <th>From</th>
                                        <th>To</th>
                                        <th>Amount</th>
                                        <th>Status</th>
                                        <th>Failure Reason</th>
                                        <th>Timestamp</th>
                                    </tr>
                                </thead>
                                <tbody>%s</tbody>
                            </table>
                        </div>
                    </div>
                </body>
                </html>
                """.formatted(
                SHARED_STYLES,
                renderNavBar("transactions"),
                escape(nullSafe(accountFilter)),
                selectedAll, selectedSuccess, selectedFailed,
                escape(nullSafe(searchFilter)),
                rows.toString()
        );
    }

    private static String renderNavBar(String active) {
        return """
                <nav class="navbar">
                    <div class="brand">NeoBank QA Portal</div>
                    <div class="nav-links">
                        <a href="/dashboard" data-testid="nav-dashboard" class="%s">Dashboard</a>
                        <a href="/create-account" data-testid="nav-create-account" class="%s">Create Account</a>
                        <a href="/transfer" data-testid="nav-transfer" class="%s">Transfer Funds</a>
                        <a href="/transactions" data-testid="nav-transactions" class="%s">Transactions</a>
                        <a href="/logout" data-testid="nav-logout" class="logout">Logout</a>
                    </div>
                </nav>
                """.formatted(
                "dashboard".equals(active) ? "active" : "",
                "create-account".equals(active) ? "active" : "",
                "transfer".equals(active) ? "active" : "",
                "transactions".equals(active) ? "active" : ""
        );
    }

    private static String renderBanner(String successMessage, String errorMessage) {
        if (!isBlank(successMessage)) {
            return "<div class='alert alert-success' data-testid='success-message'>" + escape(successMessage) + "</div>";
        }
        if (!isBlank(errorMessage)) {
            return "<div class='alert alert-error' data-testid='error-message'>" + escape(errorMessage) + "</div>";
        }
        return "";
    }

    private static String escape(String input) {
        if (input == null) {
            return "";
        }
        return input
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private static String nullSafe(String input) {
        return input == null ? "" : input;
    }

    private static boolean isBlank(String input) {
        return input == null || input.trim().isEmpty();
    }
}
