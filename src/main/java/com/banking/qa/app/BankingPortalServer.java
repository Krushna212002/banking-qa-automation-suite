package com.banking.qa.app;

import com.banking.qa.utils.ConfigReader;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Embedded HTTP server hosting the NeoBank application with cookie-based sessions and MySQL persistence.
 */
public class BankingPortalServer {

    private static final Logger LOG = LogManager.getLogger(BankingPortalServer.class);
    private static final String SESSION_COOKIE = "NEO_SESSION";

    private final int port;
    private final BankingService bankingService;
    private final Map<String, BankingService.UserSession> sessions = new ConcurrentHashMap<>();
    private HttpServer server;
    private ExecutorService executor;

    public BankingPortalServer(int port) {
        this.port = port;
        this.bankingService = new BankingService();
    }

    public synchronized void start() {
        if (server != null) {
            return;
        }
        try {
            server = HttpServer.create(new InetSocketAddress("0.0.0.0", port), 50);
            executor = Executors.newFixedThreadPool(8);
            server.setExecutor(executor);

            server.createContext("/", this::handleRoot);
            server.createContext("/login", this::handleLogin);
            server.createContext("/logout", this::handleLogout);
            server.createContext("/dashboard", this::handleDashboard);
            server.createContext("/create-account", this::handleCreateAccount);
            server.createContext("/transfer", this::handleTransfer);
            server.createContext("/transactions", this::handleTransactions);

            server.start();
            LOG.info("BankingPortalServer started on port {}", port);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to start BankingPortalServer on port " + port, e);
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
        LOG.info("BankingPortalServer stopped.");
    }

    public static void main(String[] args) {
        DatabaseInitializer.resetAndSeedData();
        BankingPortalServer portal = new BankingPortalServer(ConfigReader.getAppPort());
        portal.start();
        Runtime.getRuntime().addShutdownHook(new Thread(portal::stop));
    }

    private void handleRoot(HttpExchange exchange) throws IOException {
        Optional<BankingService.UserSession> session = getAuthenticatedSession(exchange);
        redirect(exchange, session.isPresent() ? "/dashboard" : "/login");
    }

    private void handleLogin(HttpExchange exchange) throws IOException {
        if ("GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendHtml(exchange, 200, HtmlTemplates.renderLoginPage(null));
            return;
        }
        if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            Map<String, String> form = parseFormBody(exchange);
            String email = form.get("email");
            String password = form.get("password");

            Optional<BankingService.UserSession> auth = bankingService.authenticate(email, password);
            if (auth.isPresent()) {
                String token = UUID.randomUUID().toString();
                sessions.put(token, auth.get());
                exchange.getResponseHeaders().add("Set-Cookie",
                        SESSION_COOKIE + "=" + token + "; HttpOnly; Path=/; SameSite=Lax");
                redirect(exchange, "/dashboard");
            } else {
                sendHtml(exchange, 401, HtmlTemplates.renderLoginPage("Invalid email or password."));
            }
            return;
        }
        sendHtml(exchange, 405, "Method Not Allowed");
    }

    private void handleLogout(HttpExchange exchange) throws IOException {
        String token = extractSessionToken(exchange);
        if (token != null) {
            sessions.remove(token);
        }
        exchange.getResponseHeaders().add("Set-Cookie",
                SESSION_COOKIE + "=deleted; HttpOnly; Path=/; Max-Age=0");
        redirect(exchange, "/login");
    }

    private void handleDashboard(HttpExchange exchange) throws IOException {
        Optional<BankingService.UserSession> session = getAuthenticatedSession(exchange);
        if (session.isEmpty()) {
            redirect(exchange, "/login");
            return;
        }
        BankingService.DashboardSummary summary = bankingService.getDashboardSummary();
        sendHtml(exchange, 200, HtmlTemplates.renderDashboardPage(session.get(), summary));
    }

    private void handleCreateAccount(HttpExchange exchange) throws IOException {
        if (getAuthenticatedSession(exchange).isEmpty()) {
            redirect(exchange, "/login");
            return;
        }
        if ("GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendHtml(exchange, 200, HtmlTemplates.renderCreateAccountPage(null, null));
            return;
        }
        if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            Map<String, String> form = parseFormBody(exchange);
            BankingService.OperationResult result = bankingService.createAccount(
                    form.get("fullName"),
                    form.get("email"),
                    form.get("phone"),
                    form.get("accountType"),
                    form.get("initialDeposit")
            );
            String html = result.success()
                    ? HtmlTemplates.renderCreateAccountPage(result.message(), null)
                    : HtmlTemplates.renderCreateAccountPage(null, result.message());
            sendHtml(exchange, result.success() ? 200 : 400, html);
            return;
        }
        sendHtml(exchange, 405, "Method Not Allowed");
    }

    private void handleTransfer(HttpExchange exchange) throws IOException {
        if (getAuthenticatedSession(exchange).isEmpty()) {
            redirect(exchange, "/login");
            return;
        }
        if ("GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            List<BankingService.AccountView> accounts = bankingService.getAllAccounts();
            sendHtml(exchange, 200, HtmlTemplates.renderTransferPage(accounts, null, null));
            return;
        }
        if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            Map<String, String> form = parseFormBody(exchange);
            BankingService.OperationResult result = bankingService.transferFunds(
                    form.get("fromAccount"),
                    form.get("toAccount"),
                    form.get("amount")
            );
            List<BankingService.AccountView> accounts = bankingService.getAllAccounts();
            String html = result.success()
                    ? HtmlTemplates.renderTransferPage(accounts, result.message(), null)
                    : HtmlTemplates.renderTransferPage(accounts, null, result.message());
            sendHtml(exchange, result.success() ? 200 : 400, html);
            return;
        }
        sendHtml(exchange, 405, "Method Not Allowed");
    }

    private void handleTransactions(HttpExchange exchange) throws IOException {
        if (getAuthenticatedSession(exchange).isEmpty()) {
            redirect(exchange, "/login");
            return;
        }
        Map<String, String> query = parseQueryParams(exchange.getRequestURI().getRawQuery());
        String account = query.get("account");
        String status = query.get("status");
        String search = query.get("search");

        List<BankingService.TransactionView> txs = bankingService.getTransactions(account, status, search);
        sendHtml(exchange, 200, HtmlTemplates.renderTransactionsPage(txs, account, status, search));
    }

    private Optional<BankingService.UserSession> getAuthenticatedSession(HttpExchange exchange) {
        String token = extractSessionToken(exchange);
        if (token == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(sessions.get(token));
    }

    private String extractSessionToken(HttpExchange exchange) {
        List<String> cookies = exchange.getRequestHeaders().get("Cookie");
        if (cookies == null) {
            return null;
        }
        for (String header : cookies) {
            for (String part : header.split(";")) {
                String trimmed = part.trim();
                if (trimmed.startsWith(SESSION_COOKIE + "=")) {
                    String value = trimmed.substring((SESSION_COOKIE + "=").length()).trim();
                    if (!value.isEmpty() && !"deleted".equals(value)) {
                        return value;
                    }
                }
            }
        }
        return null;
    }

    private Map<String, String> parseFormBody(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody()) {
            String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            return parseUrlEncoded(body);
        }
    }

    private Map<String, String> parseQueryParams(String rawQuery) {
        if (rawQuery == null || rawQuery.isBlank()) {
            return Map.of();
        }
        return parseUrlEncoded(rawQuery);
    }

    private Map<String, String> parseUrlEncoded(String raw) {
        Map<String, String> map = new HashMap<>();
        if (raw == null || raw.isBlank()) {
            return map;
        }
        for (String pair : raw.split("&")) {
            int idx = pair.indexOf('=');
            if (idx > 0) {
                String key = URLDecoder.decode(pair.substring(0, idx), StandardCharsets.UTF_8);
                String val = URLDecoder.decode(pair.substring(idx + 1), StandardCharsets.UTF_8);
                map.put(key, val);
            }
        }
        return map;
    }

    private void redirect(HttpExchange exchange, String location) throws IOException {
        exchange.getResponseHeaders().set("Location", location);
        exchange.sendResponseHeaders(302, -1);
        exchange.close();
    }

    private void sendHtml(HttpExchange exchange, int statusCode, String html) throws IOException {
        byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}
