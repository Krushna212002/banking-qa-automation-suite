package com.banking.qa.app;

import com.banking.qa.config.ConfigManager;
import com.banking.qa.config.PasswordUtil;
import com.banking.qa.db.DatabaseInitializer;
import com.banking.qa.model.BankingModels.*;
import com.banking.qa.service.BankingService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Embedded HTTP server hosting the NeoBank Enterprise Core Banking Portal
 * with NEO_SESSION cookie authentication, strict RBAC (HTTP 403), and standalone execution.
 */
public class BankingPortalServer {

    private static final Logger LOG = LogManager.getLogger(BankingPortalServer.class);
    private static final String SESSION_COOKIE = "NEO_SESSION";
    private static final int PAGE_SIZE = 6;

    private final int port;
    private final BankingService bankingService;
    private final Map<String, String> sessions = new ConcurrentHashMap<>();
    private HttpServer server;
    private ExecutorService executor;

    public BankingPortalServer(int port) {
        this.port = port;
        this.bankingService = new BankingService();
    }

    public static void main(String[] args) throws InterruptedException {
        DatabaseInitializer.initialize();
        int port = ConfigManager.getPortalPort();
        BankingPortalServer portal = new BankingPortalServer(port);
        portal.start();

        CountDownLatch shutdownLatch = new CountDownLatch(1);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            LOG.info("Shutdown signal received; stopping NeoBank portal...");
            portal.stop();
            shutdownLatch.countDown();
        }, "neobank-shutdown-hook"));

        LOG.info("NeoBank Core Banking Portal running at http://localhost:{} (Ctrl+C to stop)", portal.getPort());
        shutdownLatch.await();
    }

    public synchronized void start() {
        if (server != null) {
            return;
        }
        try {
            server = HttpServer.create(new InetSocketAddress(port), 0);
            executor = Executors.newVirtualThreadPerTaskExecutor();
            server.setExecutor(executor);

            server.createContext("/", this::handleRoot);
            server.createContext("/login", this::handleLogin);
            server.createContext("/logout", this::handleLogout);
            server.createContext("/dashboard", this::handleDashboard);
            server.createContext("/accounts", this::handleAccounts);
            server.createContext("/accounts/status", this::handleAccountStatus);
            server.createContext("/create-account", this::handleCreateAccount);
            server.createContext("/beneficiaries", this::handleBeneficiaries);
            server.createContext("/beneficiaries/add", this::handleBeneficiaryAdd);
            server.createContext("/beneficiaries/verify", this::handleBeneficiaryVerify);
            server.createContext("/beneficiaries/delete", this::handleBeneficiaryDelete);
            server.createContext("/transfer", this::handleTransfer);
            server.createContext("/loans", this::handleLoans);
            server.createContext("/loans/apply", this::handleLoanApply);
            server.createContext("/loans/review", this::handleLoanReview);
            server.createContext("/transactions", this::handleTransactions);
            server.createContext("/transactions/export.csv", this::handleTransactionsExportCsv);
            server.createContext("/audit-logs", this::handleAuditLogs);
            server.createContext("/profile", this::handleProfile);

            server.start();
            LOG.info("Embedded HttpServer started on port {}", getPort());
        } catch (IOException e) {
            throw new IllegalStateException("Unable to start NeoBank portal on port " + port, e);
        }
    }

    public synchronized void stop() {
        if (server != null) {
            server.stop(0);
            server = null;
        }
        if (executor != null) {
            executor.shutdownNow();
            executor = null;
        }
        sessions.clear();
    }

    public int getPort() {
        return server != null ? server.getAddress().getPort() : port;
    }

    private void handleRoot(HttpExchange ex) throws IOException {
        User user = getAuthenticatedUser(ex);
        redirect(ex, user == null ? "/login" : "/dashboard");
    }

    private void handleLogin(HttpExchange ex) throws IOException {
        if ("GET".equalsIgnoreCase(ex.getRequestMethod())) {
            User existing = getAuthenticatedUser(ex);
            if (existing != null) {
                redirect(ex, "/dashboard");
                return;
            }
            sendHtml(ex, 200, HtmlTemplates.loginPage(queryParam(ex, "error")));
            return;
        }

        if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
            Map<String, String> form = parseForm(ex);
            String email = form.get("email");
            String password = form.get("password");
            String ip = ex.getRemoteAddress() != null ? ex.getRemoteAddress().getAddress().getHostAddress() : "127.0.0.1";

            OperationResult<User> auth = bankingService.authenticate(email, password, ip);
            if (!auth.success()) {
                sendHtml(ex, 401, HtmlTemplates.loginPage(auth.message()));
                return;
            }
            String token = PasswordUtil.generateSessionToken();
            sessions.put(token, auth.data().email());
            ex.getResponseHeaders().add("Set-Cookie", SESSION_COOKIE + "=" + token + "; Path=/; HttpOnly; SameSite=Lax");
            redirect(ex, "/dashboard");
            return;
        }

        sendHtml(ex, 405, "Method Not Allowed");
    }

    private void handleLogout(HttpExchange ex) throws IOException {
        String token = readCookie(ex, SESSION_COOKIE);
        if (token != null) {
            sessions.remove(token);
        }
        ex.getResponseHeaders().add("Set-Cookie", SESSION_COOKIE + "=; Path=/; Max-Age=0; HttpOnly; SameSite=Lax");
        redirect(ex, "/login");
    }

    private void handleDashboard(HttpExchange ex) throws IOException {
        User user = requireUser(ex);
        if (user == null) {
            return;
        }
        DashboardStats stats = bankingService.getDashboardStats(user);
        PagedResult<Account> accts = bankingService.searchAccounts(user, "", "ALL", 1, 6);
        PagedResult<TransactionRecord> recent = bankingService.searchTransactions(user, "ALL", "ALL", "", 1, 20);
        sendHtml(ex, 200, HtmlTemplates.dashboardPage(
                user, stats, accts.items(), recent.items(), stats.pendingLoans(),
                queryParam(ex, "success"), queryParam(ex, "error")));
    }

    private void handleAccounts(HttpExchange ex) throws IOException {
        User user = requireUser(ex);
        if (user == null) {
            return;
        }
        String q = nonNull(queryParam(ex, "q"));
        String status = nonBlankOr(queryParam(ex, "status"), "ALL");
        int page = parseIntOr(queryParam(ex, "page"), 1);

        PagedResult<Account> paged = bankingService.searchAccounts(user, q, status, page, PAGE_SIZE);
        int pendingLoans = bankingService.getDashboardStats(user).pendingLoans();
        sendHtml(ex, 200, HtmlTemplates.accountsPage(
                user, paged, q, status, pendingLoans,
                queryParam(ex, "success"), queryParam(ex, "error")));
    }

    private void handleAccountStatus(HttpExchange ex) throws IOException {
        User user = requireAdmin(ex, "/accounts/status");
        if (user == null) {
            return;
        }
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
            redirect(ex, "/accounts");
            return;
        }
        Map<String, String> form = parseForm(ex);
        OperationResult<Account> res = bankingService.updateAccountStatus(
                user, form.get("accountNumber"), form.get("targetStatus"), form.get("reason"));
        redirectWithFlash(ex, "/accounts", res.success(), res.message());
    }

    private void handleCreateAccount(HttpExchange ex) throws IOException {
        User user = requireAdmin(ex, "/create-account");
        if (user == null) {
            return;
        }
        int pendingLoans = bankingService.getDashboardStats(user).pendingLoans();
        if ("GET".equalsIgnoreCase(ex.getRequestMethod())) {
            sendHtml(ex, 200, HtmlTemplates.createAccountPage(
                    user, pendingLoans, queryParam(ex, "success"), queryParam(ex, "error")));
            return;
        }
        if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
            Map<String, String> form = parseForm(ex);
            BigDecimal deposit = parseDecimal(form.get("initialDeposit"));
            BigDecimal limit = parseDecimal(form.get("dailyLimit"));
            if (deposit == null) {
                redirectWithFlash(ex, "/create-account", false, "Initial deposit must be a valid decimal number.");
                return;
            }
            OperationResult<Account> res = bankingService.createAccount(
                    user,
                    form.get("fullName"),
                    form.get("email"),
                    form.get("phone"),
                    form.get("city"),
                    form.get("accountType"),
                    deposit,
                    limit);
            redirectWithFlash(ex, "/create-account", res.success(), res.message());
        }
    }

    private void handleBeneficiaries(HttpExchange ex) throws IOException {
        User user = requireUser(ex);
        if (user == null) {
            return;
        }
        List<Beneficiary> list = bankingService.listBeneficiaries(user);
        int pendingLoans = bankingService.getDashboardStats(user).pendingLoans();
        sendHtml(ex, 200, HtmlTemplates.beneficiariesPage(
                user, list, pendingLoans, queryParam(ex, "success"), queryParam(ex, "error")));
    }

    private void handleBeneficiaryAdd(HttpExchange ex) throws IOException {
        User user = requireUser(ex);
        if (user == null) {
            return;
        }
        if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
            Map<String, String> form = parseForm(ex);
            OperationResult<Beneficiary> res = bankingService.addBeneficiary(
                    user,
                    form.get("beneficiaryName"),
                    form.get("accountNumber"),
                    form.get("bankName"),
                    form.get("routingCode"),
                    form.get("nickname"));
            redirectWithFlash(ex, "/beneficiaries", res.success(), res.message());
            return;
        }
        redirect(ex, "/beneficiaries");
    }

    private void handleBeneficiaryVerify(HttpExchange ex) throws IOException {
        User user = requireUser(ex);
        if (user == null) {
            return;
        }
        if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
            Map<String, String> form = parseForm(ex);
            long id = parseLongOr(form.get("id"), -1);
            OperationResult<Void> res = bankingService.verifyBeneficiary(user, id);
            redirectWithFlash(ex, "/beneficiaries", res.success(), res.message());
            return;
        }
        redirect(ex, "/beneficiaries");
    }

    private void handleBeneficiaryDelete(HttpExchange ex) throws IOException {
        User user = requireUser(ex);
        if (user == null) {
            return;
        }
        if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
            Map<String, String> form = parseForm(ex);
            long id = parseLongOr(form.get("id"), -1);
            OperationResult<Void> res = bankingService.deleteBeneficiary(user, id);
            redirectWithFlash(ex, "/beneficiaries", res.success(), res.message());
            return;
        }
        redirect(ex, "/beneficiaries");
    }

    private void handleTransfer(HttpExchange ex) throws IOException {
        User user = requireUser(ex);
        if (user == null) {
            return;
        }
        if ("GET".equalsIgnoreCase(ex.getRequestMethod())) {
            List<Account> accounts = bankingService.listActiveAccountsForSelector(user);
            List<Beneficiary> beneficiaries = bankingService.listBeneficiaries(user);
            int pendingLoans = bankingService.getDashboardStats(user).pendingLoans();
            sendHtml(ex, 200, HtmlTemplates.transferPage(
                    user, accounts, beneficiaries, pendingLoans,
                    queryParam(ex, "success"), queryParam(ex, "error")));
            return;
        }
        if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
            Map<String, String> form = parseForm(ex);
            BigDecimal amount = parseDecimal(form.get("amount"));
            if (amount == null) {
                redirectWithFlash(ex, "/transfer", false, "Transfer amount must be a valid positive number.");
                return;
            }
            LocalDate scheduled = parseDate(form.get("scheduledDate"));
            OperationResult<TransactionRecord> res = bankingService.transferFunds(
                    user,
                    form.get("fromAccount"),
                    form.get("toAccount"),
                    amount,
                    form.get("description"),
                    scheduled);
            redirectWithFlash(ex, "/transfer", res.success(), res.message());
        }
    }

    private void handleLoans(HttpExchange ex) throws IOException {
        User user = requireUser(ex);
        if (user == null) {
            return;
        }
        List<Loan> loans = bankingService.listLoans(user);
        List<Account> accounts = bankingService.listActiveAccountsForSelector(user);
        int pendingLoans = bankingService.getDashboardStats(user).pendingLoans();
        sendHtml(ex, 200, HtmlTemplates.loansPage(
                user, loans, accounts, pendingLoans,
                queryParam(ex, "success"), queryParam(ex, "error")));
    }

    private void handleLoanApply(HttpExchange ex) throws IOException {
        User user = requireUser(ex);
        if (user == null) {
            return;
        }
        if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
            Map<String, String> form = parseForm(ex);
            BigDecimal principal = parseDecimal(form.get("principal"));
            BigDecimal rate = parseDecimal(form.get("interestRate"));
            int tenure = parseIntOr(form.get("tenureMonths"), 0);
            if (principal == null || rate == null) {
                redirectWithFlash(ex, "/loans", false, "Loan principal and interest rate must be valid numbers.");
                return;
            }
            OperationResult<Loan> res = bankingService.applyForLoan(
                    user,
                    form.get("loanType"),
                    form.get("targetAccount"),
                    principal,
                    rate,
                    tenure,
                    form.get("purpose"));
            redirectWithFlash(ex, "/loans", res.success(), res.message());
            return;
        }
        redirect(ex, "/loans");
    }

    private void handleLoanReview(HttpExchange ex) throws IOException {
        User user = requireAdmin(ex, "/loans/review");
        if (user == null) {
            return;
        }
        if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
            Map<String, String> form = parseForm(ex);
            boolean approve = "APPROVE".equalsIgnoreCase(form.get("decision"));
            OperationResult<Loan> res = bankingService.reviewLoan(
                    user, form.get("loanNumber"), approve, form.get("notes"));
            redirectWithFlash(ex, "/loans", res.success(), res.message());
            return;
        }
        redirect(ex, "/loans");
    }

    private void handleTransactions(HttpExchange ex) throws IOException {
        User user = requireUser(ex);
        if (user == null) {
            return;
        }
        String acct = nonBlankOr(queryParam(ex, "account"), "ALL");
        String type = nonBlankOr(queryParam(ex, "type"), "ALL");
        String q = nonNull(queryParam(ex, "q"));
        int page = parseIntOr(queryParam(ex, "page"), 1);

        PagedResult<TransactionRecord> paged = bankingService.searchTransactions(user, acct, type, q, page, PAGE_SIZE);
        int pendingLoans = bankingService.getDashboardStats(user).pendingLoans();
        sendHtml(ex, 200, HtmlTemplates.transactionsPage(user, paged, acct, type, q, pendingLoans));
    }

    private void handleTransactionsExportCsv(HttpExchange ex) throws IOException {
        User user = requireUser(ex);
        if (user == null) {
            return;
        }
        String acct = nonBlankOr(queryParam(ex, "account"), "ALL");
        String type = nonBlankOr(queryParam(ex, "type"), "ALL");
        String q = nonNull(queryParam(ex, "q"));

        String csv = bankingService.exportTransactionsCsv(user, acct, type, q);
        byte[] bytes = csv.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "text/csv; charset=utf-8");
        ex.getResponseHeaders().set("Content-Disposition", "attachment; filename=\"neobank-statement.csv\"");
        ex.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    private void handleAuditLogs(HttpExchange ex) throws IOException {
        User user = requireAdmin(ex, "/audit-logs");
        if (user == null) {
            return;
        }
        String action = nonBlankOr(queryParam(ex, "action"), "ALL");
        String q = nonNull(queryParam(ex, "q"));
        int page = parseIntOr(queryParam(ex, "page"), 1);

        PagedResult<AuditLog> paged = bankingService.searchAuditLogs(action, q, page, 15);
        int pendingLoans = bankingService.getDashboardStats(user).pendingLoans();
        sendHtml(ex, 200, HtmlTemplates.auditLogsPage(user, paged, action, q, pendingLoans));
    }

    private void handleProfile(HttpExchange ex) throws IOException {
        User user = requireUser(ex);
        if (user == null) {
            return;
        }
        int pendingLoans = bankingService.getDashboardStats(user).pendingLoans();
        if ("GET".equalsIgnoreCase(ex.getRequestMethod())) {
            sendHtml(ex, 200, HtmlTemplates.profilePage(
                    user, pendingLoans, queryParam(ex, "success"), queryParam(ex, "error")));
            return;
        }
        if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
            Map<String, String> form = parseForm(ex);
            boolean twoFa = "true".equalsIgnoreCase(form.get("twoFactorEnabled"));
            boolean alerts = "true".equalsIgnoreCase(form.get("txAlertsEnabled"));
            OperationResult<User> res = bankingService.updateProfile(
                    user, form.get("fullName"), form.get("phone"), form.get("city"), twoFa, alerts);
            redirectWithFlash(ex, "/profile", res.success(), res.message());
        }
    }

    // --- Auth & HTTP Utilities ---

    private User getAuthenticatedUser(HttpExchange ex) {
        String token = readCookie(ex, SESSION_COOKIE);
        if (token == null) {
            return null;
        }
        String email = sessions.get(token);
        if (email == null) {
            return null;
        }
        return bankingService.getUserByEmail(email);
    }

    private User requireUser(HttpExchange ex) throws IOException {
        User user = getAuthenticatedUser(ex);
        if (user == null) {
            redirect(ex, "/login");
            return null;
        }
        return user;
    }

    private User requireAdmin(HttpExchange ex, String path) throws IOException {
        User user = requireUser(ex);
        if (user == null) {
            return null;
        }
        if (!user.isAdmin()) {
            int pending = bankingService.getDashboardStats(user).pendingLoans();
            sendHtml(ex, 403, HtmlTemplates.accessDeniedPage(user, "ADMIN", path, pending));
            return null;
        }
        return user;
    }

    private String readCookie(HttpExchange ex, String name) {
        List<String> cookies = ex.getRequestHeaders().get("Cookie");
        if (cookies == null) {
            return null;
        }
        for (String header : cookies) {
            for (String part : header.split(";")) {
                String trimmed = part.trim();
                int eq = trimmed.indexOf('=');
                if (eq > 0 && trimmed.substring(0, eq).trim().equals(name)) {
                    return trimmed.substring(eq + 1).trim();
                }
            }
        }
        return null;
    }

    private Map<String, String> parseForm(HttpExchange ex) throws IOException {
        String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        return parseQueryString(body);
    }

    private String queryParam(HttpExchange ex, String key) {
        String raw = ex.getRequestURI().getRawQuery();
        if (raw == null || raw.isBlank()) {
            return null;
        }
        return parseQueryString(raw).get(key);
    }

    private Map<String, String> parseQueryString(String qs) {
        Map<String, String> map = new HashMap<>();
        if (qs == null || qs.isBlank()) {
            return map;
        }
        for (String pair : qs.split("&")) {
            int idx = pair.indexOf('=');
            if (idx >= 0) {
                String k = URLDecoder.decode(pair.substring(0, idx), StandardCharsets.UTF_8);
                String v = URLDecoder.decode(pair.substring(idx + 1), StandardCharsets.UTF_8);
                map.put(k, v);
            }
        }
        return map;
    }

    private void redirect(HttpExchange ex, String location) throws IOException {
        ex.getResponseHeaders().set("Location", location);
        ex.sendResponseHeaders(303, -1);
        ex.close();
    }

    private void redirectWithFlash(HttpExchange ex, String path, boolean success, String message) throws IOException {
        String key = success ? "success" : "error";
        String encoded = URLEncoder.encode(message == null ? "" : message, StandardCharsets.UTF_8);
        redirect(ex, path + "?" + key + "=" + encoded);
    }

    private void sendHtml(HttpExchange ex, int statusCode, String html) throws IOException {
        byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        ex.getResponseHeaders().set("Cache-Control", "no-store");
        ex.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    private BigDecimal parseDecimal(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return new BigDecimal(raw.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private LocalDate parseDate(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(raw.trim());
        } catch (Exception e) {
            return null;
        }
    }

    private int parseIntOr(String raw, int fallback) {
        if (raw == null || raw.isBlank()) {
            return fallback;
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private long parseLongOr(String raw, long fallback) {
        if (raw == null || raw.isBlank()) {
            return fallback;
        }
        try {
            return Long.parseLong(raw.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private String nonNull(String s) {
        return s == null ? "" : s;
    }

    private String nonBlankOr(String s, String fallback) {
        return (s == null || s.isBlank()) ? fallback : s.trim();
    }
}
