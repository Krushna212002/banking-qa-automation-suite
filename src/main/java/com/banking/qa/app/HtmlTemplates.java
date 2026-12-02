package com.banking.qa.app;

import com.banking.qa.model.BankingModels.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * Self-contained enterprise fintech HTML5/CSS3/SVG/Canvas UI templates for NeoBank Portal.
 * Zero external CDN dependencies ensure deterministic, fast rendering in CI and local browsers.
 */
public final class HtmlTemplates {

    private HtmlTemplates() {
    }

    private static final String SHARED_CSS = """
            :root {
                --bg-canvas: #070b14;
                --bg-sidebar: #0b1120;
                --bg-card: #0f172a;
                --bg-elevated: #162033;
                --border: #1e293b;
                --border-bright: #334155;
                --text-primary: #f8fafc;
                --text-secondary: #94a3b8;
                --text-muted: #64748b;
                --accent-cyan: #38bdf8;
                --accent-indigo: #6366f1;
                --accent-emerald: #10b981;
                --accent-amber: #f59e0b;
                --accent-rose: #ef4444;
            }
            * { box-sizing: border-box; margin: 0; padding: 0; }
            body {
                font-family: 'Segoe UI', -apple-system, BlinkMacSystemFont, Roboto, sans-serif;
                background: var(--bg-canvas);
                color: var(--text-primary);
                line-height: 1.5;
                min-height: 100vh;
            }
            a { color: var(--accent-cyan); text-decoration: none; }
            a:hover { text-decoration: underline; }
            .app-shell { display: flex; min-height: 100vh; }
            .sidebar {
                width: 260px;
                flex-shrink: 0;
                background: var(--bg-sidebar);
                border-right: 1px solid var(--border);
                display: flex;
                flex-direction: column;
                padding: 20px 14px;
            }
            .brand {
                display: flex;
                align-items: center;
                gap: 12px;
                padding: 8px 10px 22px;
                border-bottom: 1px solid var(--border);
                margin-bottom: 16px;
            }
            .brand-mark {
                width: 38px;
                height: 38px;
                border-radius: 10px;
                background: linear-gradient(135deg, #0ea5e9, #6366f1);
                display: flex;
                align-items: center;
                justify-content: center;
                font-weight: 800;
                font-size: 16px;
                color: #fff;
                box-shadow: 0 6px 20px rgba(14, 165, 233, 0.25);
            }
            .brand-title { font-size: 16px; font-weight: 700; letter-spacing: 0.3px; }
            .brand-sub { font-size: 11px; color: var(--text-muted); text-transform: uppercase; letter-spacing: 1px; }
            .nav-section-label {
                font-size: 11px;
                font-weight: 600;
                text-transform: uppercase;
                letter-spacing: 1px;
                color: var(--text-muted);
                padding: 12px 12px 6px;
            }
            .nav-link {
                display: flex;
                align-items: center;
                justify-content: space-between;
                padding: 10px 12px;
                border-radius: 9px;
                color: var(--text-secondary);
                font-size: 14px;
                font-weight: 500;
                margin-bottom: 3px;
                transition: all 0.15s ease;
            }
            .nav-link:hover { background: rgba(56, 189, 248, 0.08); color: var(--text-primary); text-decoration: none; }
            .nav-link.active {
                background: linear-gradient(90deg, rgba(56, 189, 248, 0.16), rgba(99, 102, 241, 0.12));
                color: var(--accent-cyan);
                border: 1px solid rgba(56, 189, 248, 0.28);
            }
            .nav-left { display: flex; align-items: center; gap: 10px; }
            .nav-badge {
                background: rgba(245, 158, 11, 0.16);
                color: var(--accent-amber);
                border: 1px solid rgba(245, 158, 11, 0.35);
                font-size: 11px;
                font-weight: 700;
                padding: 1px 7px;
                border-radius: 999px;
            }
            .main-area { flex: 1; display: flex; flex-direction: column; min-width: 0; }
            .top-header {
                height: 66px;
                background: rgba(11, 17, 32, 0.85);
                backdrop-filter: blur(8px);
                border-bottom: 1px solid var(--border);
                display: flex;
                align-items: center;
                justify-content: space-between;
                padding: 0 28px;
                position: sticky;
                top: 0;
                z-index: 20;
            }
            .header-title { font-size: 18px; font-weight: 600; }
            .header-right { display: flex; align-items: center; gap: 14px; }
            .role-pill {
                font-size: 11px;
                font-weight: 700;
                padding: 4px 10px;
                border-radius: 999px;
                letter-spacing: 0.6px;
                text-transform: uppercase;
            }
            .role-admin { background: rgba(99, 102, 241, 0.18); color: #a5b4fc; border: 1px solid rgba(99, 102, 241, 0.4); }
            .role-customer { background: rgba(16, 185, 129, 0.18); color: #6ee7b7; border: 1px solid rgba(16, 185, 129, 0.4); }
            .content { padding: 26px 28px 44px; max-width: 1440px; width: 100%; }
            .kpi-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(220px, 1fr)); gap: 16px; margin-bottom: 22px; }
            .card {
                background: var(--bg-card);
                border: 1px solid var(--border);
                border-radius: 12px;
                padding: 20px;
                box-shadow: 0 8px 24px rgba(0, 0, 0, 0.24);
            }
            .kpi-label { font-size: 12px; color: var(--text-secondary); text-transform: uppercase; letter-spacing: 0.7px; }
            .kpi-value { font-size: 26px; font-weight: 700; margin-top: 6px; font-variant-numeric: tabular-nums; }
            .kpi-sub { font-size: 12px; color: var(--text-muted); margin-top: 4px; }
            .grid-2 { display: grid; grid-template-columns: 1.5fr 1fr; gap: 18px; margin-bottom: 22px; }
            .grid-equal { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 18px; margin-bottom: 22px; }
            @media (max-width: 1024px) {
                .grid-2, .grid-equal { grid-template-columns: 1fr; }
                .sidebar { width: 215px; }
            }
            .card-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 14px; gap: 12px; flex-wrap: wrap; }
            .card-title { font-size: 15px; font-weight: 600; color: var(--text-primary); }
            .table-wrap { overflow-x: auto; }
            table { width: 100%; border-collapse: collapse; font-size: 13.5px; }
            th {
                text-align: left;
                padding: 11px 12px;
                font-size: 11.5px;
                text-transform: uppercase;
                letter-spacing: 0.6px;
                color: var(--text-muted);
                border-bottom: 1px solid var(--border);
                white-space: nowrap;
            }
            td {
                padding: 12px;
                border-bottom: 1px solid rgba(30, 41, 59, 0.7);
                color: var(--text-secondary);
                vertical-align: middle;
            }
            tr:hover td { background: rgba(22, 32, 51, 0.55); }
            .mono { font-family: 'Cascadia Code', Consolas, monospace; font-variant-numeric: tabular-nums; color: var(--text-primary); }
            .badge {
                display: inline-block;
                padding: 3px 9px;
                border-radius: 999px;
                font-size: 11px;
                font-weight: 700;
                letter-spacing: 0.4px;
            }
            .badge-active, .badge-approved, .badge-completed, .badge-verified {
                background: rgba(16, 185, 129, 0.16); color: #34d399; border: 1px solid rgba(16, 185, 129, 0.35);
            }
            .badge-frozen, .badge-rejected, .badge-failed {
                background: rgba(239, 68, 68, 0.16); color: #f87171; border: 1px solid rgba(239, 68, 68, 0.35);
            }
            .badge-pending, .badge-scheduled {
                background: rgba(245, 158, 11, 0.16); color: #fbbf24; border: 1px solid rgba(245, 158, 11, 0.35);
            }
            .badge-info {
                background: rgba(56, 189, 248, 0.15); color: #7dd3fc; border: 1px solid rgba(56, 189, 248, 0.35);
            }
            .btn {
                display: inline-flex;
                align-items: center;
                justify-content: center;
                gap: 6px;
                padding: 9px 15px;
                border-radius: 8px;
                border: 1px solid transparent;
                font-size: 13.5px;
                font-weight: 600;
                cursor: pointer;
                transition: all 0.15s ease;
                text-decoration: none;
            }
            .btn:hover { text-decoration: none; filter: brightness(1.08); }
            .btn-primary { background: linear-gradient(135deg, #0284c7, #4f46e5); color: #fff; }
            .btn-secondary { background: var(--bg-elevated); color: var(--text-primary); border-color: var(--border-bright); }
            .btn-success { background: rgba(16, 185, 129, 0.18); color: #34d399; border-color: rgba(16, 185, 129, 0.4); }
            .btn-danger { background: rgba(239, 68, 68, 0.18); color: #f87171; border-color: rgba(239, 68, 68, 0.4); }
            .btn-sm { padding: 6px 11px; font-size: 12px; }
            .form-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(220px, 1fr)); gap: 14px; }
            .form-group { display: flex; flex-direction: column; gap: 6px; margin-bottom: 12px; }
            label { font-size: 12.5px; font-weight: 600; color: var(--text-secondary); }
            input, select, textarea {
                width: 100%;
                padding: 10px 12px;
                border-radius: 8px;
                border: 1px solid var(--border-bright);
                background: #0b1222;
                color: var(--text-primary);
                font-size: 14px;
                outline: none;
            }
            input:focus, select:focus, textarea:focus { border-color: var(--accent-cyan); box-shadow: 0 0 0 2px rgba(56, 189, 248, 0.2); }
            .filter-bar { display: flex; gap: 10px; align-items: center; flex-wrap: wrap; margin-bottom: 16px; }
            .filter-bar input, .filter-bar select { width: auto; min-width: 180px; }
            .alert {
                padding: 12px 16px;
                border-radius: 10px;
                margin-bottom: 18px;
                font-size: 14px;
                font-weight: 500;
                display: flex;
                align-items: center;
                justify-content: space-between;
            }
            .alert-success { background: rgba(16, 185, 129, 0.14); border: 1px solid rgba(16, 185, 129, 0.4); color: #6ee7b7; }
            .alert-error { background: rgba(239, 68, 68, 0.14); border: 1px solid rgba(239, 68, 68, 0.4); color: #fca5a5; }
            .pagination { display: flex; align-items: center; justify-content: space-between; margin-top: 16px; }
            .modal-backdrop {
                display: none;
                position: fixed;
                inset: 0;
                background: rgba(2, 6, 23, 0.78);
                z-index: 50;
                align-items: center;
                justify-content: center;
                padding: 20px;
            }
            .modal-backdrop.open { display: flex; }
            .modal-card {
                background: var(--bg-card);
                border: 1px solid var(--border-bright);
                border-radius: 14px;
                padding: 24px;
                width: 100%;
                max-width: 460px;
                box-shadow: 0 24px 60px rgba(0, 0, 0, 0.55);
            }
            .login-split { display: grid; grid-template-columns: 1.1fr 0.9fr; min-height: 100vh; }
            @media (max-width: 900px) { .login-split { grid-template-columns: 1fr; } }
            .login-hero {
                background: radial-gradient(circle at top left, rgba(14, 165, 233, 0.22), transparent 55%),
                            radial-gradient(circle at bottom right, rgba(99, 102, 241, 0.2), transparent 55%),
                            #080e1c;
                padding: 56px;
                display: flex;
                flex-direction: column;
                justify-content: space-between;
                border-right: 1px solid var(--border);
            }
            .login-panel { display: flex; align-items: center; justify-content: center; padding: 36px; }
            .login-box { width: 100%; max-width: 420px; }
            .demo-row { display: grid; grid-template-columns: 1fr 1fr; gap: 10px; margin-top: 14px; }
            .activity-item {
                display: flex;
                justify-content: space-between;
                align-items: center;
                padding: 10px 0;
                border-bottom: 1px solid var(--border);
            }
            .activity-item:last-child { border-bottom: none; }
            """;

    public static String loginPage(String error) {
        String errorHtml = (error != null && !error.isBlank())
                ? "<div class=\"alert alert-error\" data-testid=\"login-error\">" + esc(error) + "</div>"
                : "";
        return render("""
                <!DOCTYPE html>
                <html lang="en">
                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                    <title>Sign In | NeoBank Core Banking</title>
                    <style>{{CSS}}</style>
                </head>
                <body>
                <div class="login-split">
                    <div class="login-hero">
                        <div>
                            <div class="brand" style="border-bottom:none;padding:0;margin-bottom:32px;">
                                <div class="brand-mark">NB</div>
                                <div>
                                    <div class="brand-title" style="font-size:20px;">NeoBank Enterprise</div>
                                    <div class="brand-sub">Core Ledger &amp; Treasury Suite</div>
                                </div>
                            </div>
                            <h1 style="font-size:36px;line-height:1.2;margin-bottom:16px;">
                                Institutional Core Banking.<br>Engineered for Zero-Defect Operations.
                            </h1>
                            <p style="color:var(--text-secondary);max-width:520px;font-size:15px;">
                                Real-time MySQL 8 row-locked ledger transfers, automated EMI loan underwriting,
                                payee verification, compliance freeze workflows, and tamper-evident audit logging.
                            </p>
                        </div>
                        <div class="kpi-grid" style="margin-bottom:0;">
                            <div class="card">
                                <div class="kpi-label">Ledger Isolation</div>
                                <div class="kpi-value" style="font-size:18px;color:var(--accent-cyan);">ACID + Row Locks</div>
                                <div class="kpi-sub">Deterministic FOR UPDATE ordering</div>
                            </div>
                            <div class="card">
                                <div class="kpi-label">Access Control</div>
                                <div class="kpi-value" style="font-size:18px;color:var(--accent-emerald);">Dual-Role RBAC</div>
                                <div class="kpi-sub">Strict HTTP 403 route isolation</div>
                            </div>
                        </div>
                    </div>
                    <div class="login-panel">
                        <div class="card login-box">
                            <h2 style="font-size:22px;margin-bottom:6px;">Portal Sign In</h2>
                            <p style="color:var(--text-secondary);font-size:13.5px;margin-bottom:20px;">
                                Authenticate with your NeoBank corporate or retail credentials.
                            </p>
                            {{ERROR_HTML}}
                            <form method="post" action="/login" data-testid="login-form">
                                <div class="form-group">
                                    <label for="email">Corporate / Retail Email</label>
                                    <input id="email" name="email" type="email" required placeholder="name@neobank.test" data-testid="email-input">
                                </div>
                                <div class="form-group">
                                    <label for="password">Password</label>
                                    <input id="password" name="password" type="password" required placeholder="Enter password" data-testid="password-input">
                                </div>
                                <button type="submit" class="btn btn-primary" style="width:100%;margin-top:6px;" data-testid="login-submit">
                                    Sign In to NeoBank
                                </button>
                            </form>
                            <div style="margin-top:20px;padding-top:16px;border-top:1px solid var(--border);">
                                <div style="font-size:12px;color:var(--text-muted);margin-bottom:8px;">One-Click Demo Credential Fill</div>
                                <div class="demo-row">
                                    <button type="button" class="btn btn-secondary btn-sm" data-testid="demo-admin-btn"
                                            onclick="fillCreds('admin@neobank.test','Bank@123')">Admin Demo</button>
                                    <button type="button" class="btn btn-secondary btn-sm" data-testid="demo-customer-btn"
                                            onclick="fillCreds('atharva.kulkarni@neobank.test','Customer@123')">Customer Demo</button>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
                <script>
                    function fillCreds(email, pass) {
                        document.getElementById('email').value = email;
                        document.getElementById('password').value = pass;
                    }
                </script>
                </body>
                </html>
                """, Map.of("CSS", SHARED_CSS, "ERROR_HTML", errorHtml));
    }

    public static String dashboardPage(User user, DashboardStats stats, List<Account> accounts,
                                       List<TransactionRecord> recentTx, int pendingLoansBadge,
                                       String success, String error) {
        StringBuilder acctRows = new StringBuilder();
        for (Account a : accounts) {
            acctRows.append("<tr>")
                    .append("<td class=\"mono\">").append(esc(a.accountNumber())).append("</td>")
                    .append("<td>").append(esc(a.customerName())).append("</td>")
                    .append("<td><span class=\"badge badge-info\">").append(esc(a.accountType())).append("</span></td>")
                    .append("<td class=\"mono\">").append(money(a.balance())).append("</td>")
                    .append("<td>").append(statusBadge(a.status())).append("</td>")
                    .append("</tr>");
        }
        if (accounts.isEmpty()) {
            acctRows.append("<tr><td colspan=\"5\" style=\"text-align:center;\">No accounts found.</td></tr>");
        }

        StringBuilder txList = new StringBuilder();
        for (TransactionRecord tx : recentTx) {
            txList.append("<div class=\"activity-item\">")
                    .append("<div><div style=\"font-weight:600;color:var(--text-primary);\">")
                    .append(esc(tx.txType())).append(" · <span class=\"mono\">").append(esc(tx.txReference())).append("</span></div>")
                    .append("<div style=\"font-size:12px;color:var(--text-muted);\">").append(esc(tx.description())).append("</div></div>")
                    .append("<div style=\"text-align:right;\"><div class=\"mono\" style=\"font-weight:700;\">")
                    .append(money(tx.amount())).append("</div>")
                    .append("<div>").append(statusBadge(tx.status())).append("</div></div>")
                    .append("</div>");
        }
        if (recentTx.isEmpty()) {
            txList.append("<div style=\"color:var(--text-muted);padding:12px 0;\">No recent activity.</div>");
        }

        String body = render("""
                {{ALERTS}}
                <div style="display:flex;align-items:center;justify-content:space-between;margin-bottom:18px;flex-wrap:wrap;gap:12px;">
                    <div>
                        <h1 style="font-size:22px;font-weight:700;" data-testid="dashboard-heading">{{HEADING}}</h1>
                        <p style="font-size:13px;color:var(--text-secondary);">
                            Signed in as <strong>{{FULL_NAME}}</strong> ({{EMAIL}})
                        </p>
                    </div>
                    <div style="display:flex;gap:10px;">
                        <a href="/transfer" class="btn btn-primary btn-sm" data-testid="quick-transfer-link">New Transfer</a>
                        <a href="/loans" class="btn btn-secondary btn-sm" data-testid="quick-loans-link">EMI &amp; Loans</a>
                    </div>
                </div>

                <div class="kpi-grid">
                    <div class="card">
                        <div class="kpi-label">Total Liquidity (INR)</div>
                        <div class="kpi-value" style="color:var(--accent-cyan);" data-testid="kpi-total-liquidity">{{TOTAL_LIQ}}</div>
                        <div class="kpi-sub">Across {{TOTAL_ACCTS}} ledger account(s)</div>
                    </div>
                    <div class="card">
                        <div class="kpi-label">Active vs Frozen</div>
                        <div class="kpi-value" style="color:var(--accent-emerald);" data-testid="kpi-active-accounts">{{ACTIVE_FROZEN}}</div>
                        <div class="kpi-sub">Active / Compliance Frozen</div>
                    </div>
                    <div class="card">
                        <div class="kpi-label">Pending Loans</div>
                        <div class="kpi-value" style="color:var(--accent-amber);" data-testid="kpi-pending-loans">{{PENDING_LOANS}}</div>
                        <div class="kpi-sub">Approved Book: {{LOAN_BOOK}}</div>
                    </div>
                    <div class="card">
                        <div class="kpi-label">Ledger Volume (INR)</div>
                        <div class="kpi-value" data-testid="kpi-tx-volume">{{TX_VOL}}</div>
                        <div class="kpi-sub">{{TX_CNT}} recorded ledger entries</div>
                    </div>
                </div>

                <div class="grid-2">
                    <div class="card">
                        <div class="card-header">
                            <span class="card-title">Cashflow Velocity Trend (₹ Lakhs · 6-Month Index)</span>
                            <span class="badge badge-info">Live INR Telemetry</span>
                        </div>
                        <svg viewBox="0 0 600 200" style="width:100%;height:200px;" data-testid="cashflow-chart" role="img" aria-label="Cashflow Velocity Trend in INR">
                            <defs>
                                <linearGradient id="areaGrad" x1="0" y1="0" x2="0" y2="1">
                                    <stop offset="0%" stop-color="#38bdf8" stop-opacity="0.38"/>
                                    <stop offset="100%" stop-color="#38bdf8" stop-opacity="0.02"/>
                                </linearGradient>
                            </defs>
                            <line x1="40" y1="30" x2="580" y2="30" stroke="#1e293b" stroke-dasharray="4"/>
                            <line x1="40" y1="80" x2="580" y2="80" stroke="#1e293b" stroke-dasharray="4"/>
                            <line x1="40" y1="130" x2="580" y2="130" stroke="#1e293b" stroke-dasharray="4"/>
                            <line x1="40" y1="170" x2="580" y2="170" stroke="#334155"/>
                            <text x="6" y="34" fill="#64748b" font-size="10">₹9L</text>
                            <text x="6" y="84" fill="#64748b" font-size="10">₹6L</text>
                            <text x="6" y="134" fill="#64748b" font-size="10">₹3L</text>
                            <path d="M 50 140 L 150 115 L 250 124 L 350 75 L 450 62 L 560 36 L 560 170 L 50 170 Z" fill="url(#areaGrad)"/>
                            <polyline fill="none" stroke="#38bdf8" stroke-width="3" points="50,140 150,115 250,124 350,75 450,62 560,36"/>
                            <polyline fill="none" stroke="#10b981" stroke-width="2.5" stroke-dasharray="5,4" points="50,152 150,136 250,118 350,98 450,86 560,64"/>
                            <circle cx="50" cy="140" r="4" fill="#38bdf8"><title>Jul: ₹2.1L</title></circle>
                            <circle cx="150" cy="115" r="4" fill="#38bdf8"><title>Aug: ₹3.8L</title></circle>
                            <circle cx="250" cy="124" r="4" fill="#38bdf8"><title>Sep: ₹3.2L</title></circle>
                            <circle cx="350" cy="75" r="4" fill="#38bdf8"><title>Oct: ₹6.4L</title></circle>
                            <circle cx="450" cy="62" r="4" fill="#38bdf8"><title>Nov: ₹7.1L</title></circle>
                            <circle cx="560" cy="36" r="4" fill="#38bdf8"><title>Dec: ₹8.8L</title></circle>
                            <text x="45" y="190" fill="#64748b" font-size="11">Jul</text>
                            <text x="145" y="190" fill="#64748b" font-size="11">Aug</text>
                            <text x="245" y="190" fill="#64748b" font-size="11">Sep</text>
                            <text x="345" y="190" fill="#64748b" font-size="11">Oct</text>
                            <text x="445" y="190" fill="#64748b" font-size="11">Nov</text>
                            <text x="548" y="190" fill="#64748b" font-size="11">Dec</text>
                        </svg>
                    </div>
                    <div class="card">
                        <div class="card-header">
                            <span class="card-title">Liquidity Mix by Account Type (INR)</span>
                        </div>
                        <canvas id="liquidityCanvas" width="340" height="190" style="width:100%;max-height:190px;" data-testid="liquidity-chart"></canvas>
                        <div style="display:flex;justify-content:space-around;font-size:12px;color:var(--text-secondary);margin-top:6px;">
                            <span>Savings: {{SAVINGS_LIQ}}</span>
                            <span>Current: {{CURRENT_LIQ}}</span>
                            <span>Salary: {{SALARY_LIQ}}</span>
                        </div>
                    </div>
                </div>

                <div class="grid-2">
                    <div class="card">
                        <div class="card-header">
                            <span class="card-title">Accounts Overview</span>
                            <a href="/accounts" class="btn btn-secondary btn-sm">Manage Accounts</a>
                        </div>
                        <div class="table-wrap">
                            <table data-testid="accounts-overview-table">
                                <thead>
                                    <tr><th>Account #</th><th>Holder</th><th>Type</th><th>Balance (INR)</th><th>Status</th></tr>
                                </thead>
                                <tbody>{{ACCT_ROWS}}</tbody>
                            </table>
                        </div>
                    </div>
                    <div class="card">
                        <div class="card-header">
                            <span class="card-title">Recent Activity Feed</span>
                            <a href="/transactions" class="btn btn-secondary btn-sm">Full Ledger</a>
                        </div>
                        <div data-testid="recent-activity-list">{{TX_LIST}}</div>
                    </div>
                </div>
                <script>
                    (function() {
                        const c = document.getElementById('liquidityCanvas');
                        if (!c) return;
                        const ctx = c.getContext('2d');
                        const values = [{{SAVINGS_NUM}}, {{CURRENT_NUM}}, {{SALARY_NUM}}];
                        const labels = ['Savings', 'Current', 'Salary'];
                        const colors = ['#38bdf8', '#6366f1', '#10b981'];
                        const maxVal = Math.max(1, ...values);
                        ctx.clearRect(0, 0, c.width, c.height);
                        values.forEach((v, i) => {
                            const barW = 68;
                            const x = 42 + i * 98;
                            const h = Math.max(10, Math.round((v / maxVal) * 125));
                            const y = 150 - h;
                            ctx.fillStyle = colors[i];
                            ctx.beginPath();
                            ctx.roundRect(x, y, barW, h, 6);
                            ctx.fill();
                            ctx.fillStyle = '#94a3b8';
                            ctx.font = '12px Segoe UI';
                            ctx.textAlign = 'center';
                            ctx.fillText(labels[i], x + barW / 2, 174);
                        });
                    })();
                </script>
                """, Map.ofEntries(
                Map.entry("ALERTS", alertsBanner(success, error, null, null)),
                Map.entry("HEADING", user.isAdmin() ? "Executive Treasury &amp; Risk Command" : "Personal Wealth &amp; Account Overview"),
                Map.entry("FULL_NAME", esc(user.fullName())),
                Map.entry("EMAIL", esc(user.email())),
                Map.entry("TOTAL_LIQ", money(stats.totalLiquidity())),
                Map.entry("TOTAL_ACCTS", String.valueOf(stats.totalAccounts())),
                Map.entry("ACTIVE_FROZEN", stats.activeAccounts() + " / " + stats.frozenAccounts()),
                Map.entry("PENDING_LOANS", String.valueOf(stats.pendingLoans())),
                Map.entry("LOAN_BOOK", money(stats.totalLoanBook())),
                Map.entry("TX_VOL", money(stats.txVolume30d())),
                Map.entry("TX_CNT", String.valueOf(stats.txCount30d())),
                Map.entry("SAVINGS_LIQ", money(stats.savingsLiquidity())),
                Map.entry("CURRENT_LIQ", money(stats.currentLiquidity())),
                Map.entry("SALARY_LIQ", money(stats.salaryLiquidity())),
                Map.entry("SAVINGS_NUM", stats.savingsLiquidity().toPlainString()),
                Map.entry("CURRENT_NUM", stats.currentLiquidity().toPlainString()),
                Map.entry("SALARY_NUM", stats.salaryLiquidity().toPlainString()),
                Map.entry("ACCT_ROWS", acctRows.toString()),
                Map.entry("TX_LIST", txList.toString())
        ));
        return layout(user, "Dashboard", "/dashboard", pendingLoansBadge, body);
    }

    public static String accountsPage(User user, PagedResult<Account> paged, String query, String statusFilter,
                                      int pendingLoansBadge, String success, String error) {
        StringBuilder rows = new StringBuilder();
        for (Account a : paged.items()) {
            boolean isFrozen = "FROZEN".equalsIgnoreCase(a.status());
            String nextStatus = isFrozen ? "ACTIVE" : "FROZEN";
            String btnLabel = isFrozen ? "Unfreeze" : "Freeze";
            String btnClass = isFrozen ? "btn-success" : "btn-danger";

            rows.append("<tr data-testid=\"account-row-").append(esc(a.accountNumber())).append("\">")
                    .append("<td class=\"mono\">").append(esc(a.accountNumber())).append("</td>")
                    .append("<td><div style=\"color:var(--text-primary);font-weight:600;\">").append(esc(a.customerName())).append("</div>")
                    .append("<div style=\"font-size:12px;color:var(--text-muted);\">").append(esc(a.customerEmail())).append("</div></td>")
                    .append("<td><span class=\"badge badge-info\">").append(esc(a.accountType())).append("</span></td>")
                    .append("<td class=\"mono\">").append(money(a.balance())).append("</td>")
                    .append("<td class=\"mono\">").append(money(a.dailyLimit())).append("</td>")
                    .append("<td data-testid=\"account-status-").append(esc(a.accountNumber())).append("\">")
                    .append(statusBadge(a.status()))
                    .append(a.freezeReason() != null && !a.freezeReason().isBlank()
                            ? "<div style=\"font-size:11px;color:#fca5a5;margin-top:4px;\">" + esc(a.freezeReason()) + "</div>"
                            : "")
                    .append("</td>");
            if (user.isAdmin()) {
                rows.append("<td><button type=\"button\" class=\"btn btn-sm ").append(btnClass).append("\" ")
                        .append("data-testid=\"toggle-status-btn-").append(esc(a.accountNumber())).append("\" ")
                        .append("onclick=\"openStatusModal('").append(escJs(a.accountNumber())).append("','")
                        .append(nextStatus).append("')\">").append(btnLabel).append("</button></td>");
            }
            rows.append("</tr>");
        }
        if (paged.items().isEmpty()) {
            rows.append("<tr><td colspan=\"").append(user.isAdmin() ? 7 : 6).append("\" style=\"text-align:center;\">No matching accounts found.</td></tr>");
        }

        int prevPage = Math.max(1, paged.page() - 1);
        int nextPage = Math.min(paged.totalPages(), paged.page() + 1);
        String baseFilter = "q=" + urlEnc(query) + "&status=" + urlEnc(statusFilter);

        String body = render("""
                {{ALERTS}}
                <div class="card">
                    <div class="card-header">
                        <span class="card-title">Customer Accounts Directory</span>
                        {{ONBOARD_BTN}}
                    </div>
                    <form method="get" action="/accounts" class="filter-bar">
                        <input type="text" name="q" value="{{QUERY}}" placeholder="Search account #, name, email..." data-testid="accounts-search-input">
                        <select name="status" data-testid="accounts-status-filter">
                            <option value="ALL" {{SEL_ALL}}>All Statuses</option>
                            <option value="ACTIVE" {{SEL_ACTIVE}}>ACTIVE</option>
                            <option value="FROZEN" {{SEL_FROZEN}}>FROZEN</option>
                        </select>
                        <button type="submit" class="btn btn-primary btn-sm" data-testid="accounts-filter-submit">Apply Filter</button>
                    </form>
                    <div class="table-wrap">
                        <table data-testid="accounts-table">
                            <thead>
                                <tr>
                                    <th>Account #</th><th>Customer</th><th>Type</th><th>Balance (INR)</th><th>Daily Limit (INR)</th><th>Status</th>
                                    {{ACTION_TH}}
                                </tr>
                            </thead>
                            <tbody>{{ROWS}}</tbody>
                        </table>
                    </div>
                    <div class="pagination">
                        <span style="font-size:13px;color:var(--text-muted);" data-testid="accounts-page-info">{{PAGE_INFO}}</span>
                        <div style="display:flex;gap:8px;">
                            <a class="btn btn-secondary btn-sm" data-testid="accounts-prev-btn" href="/accounts?{{BASE_FILTER}}&page={{PREV_PAGE}}">Prev</a>
                            <a class="btn btn-secondary btn-sm" data-testid="accounts-next-btn" href="/accounts?{{BASE_FILTER}}&page={{NEXT_PAGE}}">Next</a>
                        </div>
                    </div>
                </div>

                <div class="modal-backdrop" id="statusModal" data-testid="confirm-status-modal">
                    <div class="modal-card">
                        <h3 style="font-size:18px;margin-bottom:6px;" id="modalHeading">Confirm Account Status Change</h3>
                        <p style="font-size:13px;color:var(--text-secondary);margin-bottom:14px;" id="modalSub"></p>
                        <form method="post" action="/accounts/status">
                            <input type="hidden" name="accountNumber" id="modalAccountNumber">
                            <input type="hidden" name="targetStatus" id="modalTargetStatus">
                            <div class="form-group">
                                <label for="freezeReasonInput">Compliance Reason (Required for Audit Log)</label>
                                <input type="text" id="freezeReasonInput" name="reason" required
                                       placeholder="e.g. Enhanced KYC verification hold" data-testid="freeze-reason-input">
                            </div>
                            <div style="display:flex;justify-content:flex-end;gap:10px;margin-top:16px;">
                                <button type="button" class="btn btn-secondary btn-sm" data-testid="confirm-status-cancel"
                                        onclick="closeStatusModal()">Cancel</button>
                                <button type="submit" class="btn btn-primary btn-sm" data-testid="confirm-status-submit">
                                    Confirm Change
                                </button>
                            </div>
                        </form>
                    </div>
                </div>
                <script>
                    function openStatusModal(acct, target) {
                        document.getElementById('modalAccountNumber').value = acct;
                        document.getElementById('modalTargetStatus').value = target;
                        document.getElementById('modalHeading').textContent = (target === 'FROZEN' ? 'Freeze Account ' : 'Unfreeze Account ') + acct;
                        document.getElementById('modalSub').textContent = 'This action updates account status in MySQL and appends an immutable entry to audit_logs.';
                        document.getElementById('freezeReasonInput').value = '';
                        document.getElementById('statusModal').classList.add('open');
                    }
                    function closeStatusModal() {
                        document.getElementById('statusModal').classList.remove('open');
                    }
                </script>
                """, Map.ofEntries(
                Map.entry("ALERTS", alertsBanner(success, error, null, null)),
                Map.entry("ONBOARD_BTN", user.isAdmin() ? "<a href=\"/create-account\" class=\"btn btn-primary btn-sm\">+ Onboard Account</a>" : ""),
                Map.entry("QUERY", esc(query)),
                Map.entry("SEL_ALL", selected(statusFilter, "ALL")),
                Map.entry("SEL_ACTIVE", selected(statusFilter, "ACTIVE")),
                Map.entry("SEL_FROZEN", selected(statusFilter, "FROZEN")),
                Map.entry("ACTION_TH", user.isAdmin() ? "<th>Compliance Action</th>" : ""),
                Map.entry("ROWS", rows.toString()),
                Map.entry("PAGE_INFO", "Page " + paged.page() + " of " + paged.totalPages() + " (" + paged.totalItems() + " accounts)"),
                Map.entry("BASE_FILTER", baseFilter),
                Map.entry("PREV_PAGE", String.valueOf(prevPage)),
                Map.entry("NEXT_PAGE", String.valueOf(nextPage))
        ));
        return layout(user, "Accounts Directory", "/accounts", pendingLoansBadge, body);
    }

    public static String createAccountPage(User user, int pendingLoansBadge, String success, String error) {
        String body = render("""
                {{ALERTS}}
                <div class="card" style="max-width:780px;">
                    <div class="card-header">
                        <span class="card-title">Customer Onboarding &amp; Account Opening</span>
                    </div>
                    <form method="post" action="/create-account" data-testid="create-account-form">
                        <div class="form-grid">
                            <div class="form-group">
                                <label>Full Name</label>
                                <input type="text" name="fullName" required placeholder="e.g. Gauri Deshpande" data-testid="create-full-name">
                            </div>
                            <div class="form-group">
                                <label>Email Address</label>
                                <input type="email" name="email" required placeholder="gauri.deshpande@neobank.test" data-testid="create-email">
                            </div>
                            <div class="form-group">
                                <label>Phone Number</label>
                                <input type="text" name="phone" required placeholder="+91-20-2543-0199" data-testid="create-phone">
                            </div>
                            <div class="form-group">
                                <label>City (Maharashtra)</label>
                                <input type="text" name="city" required placeholder="Pune" data-testid="create-city">
                            </div>
                            <div class="form-group">
                                <label>Account Type</label>
                                <select name="accountType" data-testid="create-account-type">
                                    <option value="SAVINGS">SAVINGS</option>
                                    <option value="CURRENT">CURRENT</option>
                                    <option value="SALARY">SALARY</option>
                                </select>
                            </div>
                            <div class="form-group">
                                <label>Opening Deposit (₹ INR)</label>
                                <input type="number" step="0.01" name="initialDeposit" required value="5000.00" data-testid="create-initial-deposit">
                            </div>
                            <div class="form-group">
                                <label>Daily Transfer Limit (₹ INR)</label>
                                <input type="number" step="0.01" name="dailyLimit" required value="25000.00" data-testid="create-daily-limit">
                            </div>
                        </div>
                        <button type="submit" class="btn btn-primary" data-testid="create-account-submit">Open Core Account</button>
                    </form>
                </div>
                """, Map.of("ALERTS", alertsBanner(success, error, "create-account-success", "create-account-error")));
        return layout(user, "Customer Onboarding", "/create-account", pendingLoansBadge, body);
    }

    public static String beneficiariesPage(User user, List<Beneficiary> list, int pendingLoansBadge,
                                           String success, String error) {
        StringBuilder rows = new StringBuilder();
        for (Beneficiary b : list) {
            rows.append("<tr data-testid=\"ben-row-").append(esc(b.accountNumber())).append("\">")
                    .append("<td><div style=\"color:var(--text-primary);font-weight:600;\">").append(esc(b.beneficiaryName())).append("</div>")
                    .append("<div style=\"font-size:12px;color:var(--text-muted);\">").append(esc(b.nickname())).append("</div></td>")
                    .append("<td class=\"mono\">").append(esc(b.accountNumber())).append("</td>")
                    .append("<td>").append(esc(b.bankName())).append("</td>")
                    .append("<td class=\"mono\">").append(esc(b.ifscOrRouting())).append("</td>")
                    .append("<td>").append(b.verified()
                            ? "<span class=\"badge badge-verified\">VERIFIED</span>"
                            : "<span class=\"badge badge-pending\">UNVERIFIED</span>").append("</td>")
                    .append("<td style=\"display:flex;gap:8px;\">")
                    .append("<form method=\"post\" action=\"/beneficiaries/verify\" style=\"display:inline;\">")
                    .append("<input type=\"hidden\" name=\"id\" value=\"").append(b.id()).append("\">")
                    .append("<button type=\"submit\" class=\"btn btn-success btn-sm\" data-testid=\"ben-verify-btn-").append(b.id()).append("\">Verify</button></form>")
                    .append("<form method=\"post\" action=\"/beneficiaries/delete\" style=\"display:inline;\">")
                    .append("<input type=\"hidden\" name=\"id\" value=\"").append(b.id()).append("\">")
                    .append("<button type=\"submit\" class=\"btn btn-danger btn-sm\" data-testid=\"ben-delete-btn-").append(b.id()).append("\">Delete</button></form>")
                    .append("</td></tr>");
        }
        if (list.isEmpty()) {
            rows.append("<tr><td colspan=\"6\" style=\"text-align:center;\">No beneficiaries saved yet.</td></tr>");
        }

        String body = render("""
                {{ALERTS}}
                <div class="grid-2">
                    <div class="card">
                        <div class="card-header"><span class="card-title">Saved Beneficiaries</span></div>
                        <div class="table-wrap">
                            <table data-testid="beneficiaries-table">
                                <thead>
                                    <tr><th>Beneficiary</th><th>Account #</th><th>Bank</th><th>Routing/IFSC</th><th>Status</th><th>Actions</th></tr>
                                </thead>
                                <tbody>{{ROWS}}</tbody>
                            </table>
                        </div>
                    </div>
                    <div class="card">
                        <div class="card-header"><span class="card-title">Add Verified Payee</span></div>
                        <form method="post" action="/beneficiaries/add">
                            <div class="form-group">
                                <label>Beneficiary Full Name</label>
                                <input type="text" name="beneficiaryName" required placeholder="e.g. Suhasini Kale" data-testid="ben-name-input">
                            </div>
                            <div class="form-group">
                                <label>Account Number</label>
                                <input type="text" name="accountNumber" required placeholder="ACC1006" data-testid="ben-account-input">
                            </div>
                            <div class="form-group">
                                <label>Bank Name</label>
                                <input type="text" name="bankName" required value="HDFC Bank" data-testid="ben-bank-input">
                            </div>
                            <div class="form-group">
                                <label>IFSC Code</label>
                                <input type="text" name="routingCode" required placeholder="HDFC0000148" data-testid="ben-routing-input">
                            </div>
                            <div class="form-group">
                                <label>Nickname</label>
                                <input type="text" name="nickname" placeholder="Pune Vendor / Family" data-testid="ben-nickname-input">
                            </div>
                            <button type="submit" class="btn btn-primary" style="width:100%;" data-testid="ben-add-submit">Save Beneficiary</button>
                        </form>
                    </div>
                </div>
                """, Map.of("ALERTS", alertsBanner(success, error, null, null), "ROWS", rows.toString()));
        return layout(user, "Beneficiaries", "/beneficiaries", pendingLoansBadge, body);
    }

    public static String transferPage(User user, List<Account> sourceAccounts, List<Beneficiary> beneficiaries,
                                      int pendingLoansBadge, String success, String error) {
        StringBuilder fromOptions = new StringBuilder();
        for (Account a : sourceAccounts) {
            fromOptions.append("<option value=\"").append(esc(a.accountNumber())).append("\" ")
                    .append("data-limit=\"").append(a.dailyLimit().toPlainString()).append("\" ")
                    .append("data-balance=\"").append(a.balance().toPlainString()).append("\">")
                    .append(esc(a.accountNumber())).append(" — ").append(esc(a.customerName()))
                    .append(" (").append(money(a.balance())).append(" | ").append(esc(a.status())).append(")")
                    .append("</option>");
        }

        StringBuilder benOptions = new StringBuilder("<option value=\"\">-- Select Saved Beneficiary (Optional) --</option>");
        for (Beneficiary b : beneficiaries) {
            benOptions.append("<option value=\"").append(esc(b.accountNumber())).append("\">")
                    .append(esc(b.beneficiaryName())).append(" (").append(esc(b.accountNumber())).append(")")
                    .append("</option>");
        }

        String body = render("""
                {{ALERTS}}
                <div class="grid-2">
                    <div class="card">
                        <div class="card-header">
                            <span class="card-title">Instant &amp; Scheduled Fund Transfer</span>
                            <span class="badge badge-info">Zero-Fee Internal Rail</span>
                        </div>
                        <form method="post" action="/transfer" data-testid="transfer-form">
                            <div class="form-grid">
                                <div class="form-group">
                                    <label>Source Account</label>
                                    <select name="fromAccount" id="fromAccountSelect" onchange="updatePreview()" data-testid="transfer-from-account">{{FROM_OPTS}}</select>
                                </div>
                                <div class="form-group">
                                    <label>Quick Beneficiary Picker</label>
                                    <select id="benPicker" onchange="pickBeneficiary()" data-testid="transfer-beneficiary-select">{{BEN_OPTS}}</select>
                                </div>
                                <div class="form-group">
                                    <label>Destination Account #</label>
                                    <input type="text" name="toAccount" id="toAccountInput" required placeholder="ACC1002" data-testid="transfer-to-account">
                                </div>
                                <div class="form-group">
                                    <label>Transfer Amount (₹ INR)</label>
                                    <input type="text" name="amount" id="amountInput" required placeholder="1500.00" oninput="updatePreview()" data-testid="transfer-amount">
                                </div>
                                <div class="form-group">
                                    <label>Scheduled Date (Optional — leave blank for instant)</label>
                                    <input type="date" name="scheduledDate" data-testid="transfer-scheduled-date">
                                </div>
                                <div class="form-group">
                                    <label>Payment Reference / Memo</label>
                                    <input type="text" name="description" placeholder="Invoice / Retainer settlement" data-testid="transfer-description">
                                </div>
                            </div>
                            <button type="submit" class="btn btn-primary" data-testid="transfer-submit">Execute Secure Transfer</button>
                        </form>
                    </div>
                    <div class="card">
                        <div class="card-header"><span class="card-title">Pre-Flight Limit &amp; Fee Preview (INR)</span></div>
                        <div data-testid="transfer-limit-preview" style="display:flex;flex-direction:column;gap:12px;">
                            <div class="activity-item">
                                <span>Available Balance</span>
                                <span class="mono" id="previewBalance">--</span>
                            </div>
                            <div class="activity-item">
                                <span>Daily Transfer Cap</span>
                                <span class="mono" id="previewLimit">--</span>
                            </div>
                            <div class="activity-item">
                                <span>Platform Wire Fee</span>
                                <span class="mono" style="color:var(--accent-emerald);">₹0.00 (INR)</span>
                            </div>
                            <div class="activity-item">
                                <span>Settlement Rail</span>
                                <span class="badge badge-active">Atomic Row-Locked NEFT/IMPS</span>
                            </div>
                        </div>
                    </div>
                </div>
                <script>
                    function pickBeneficiary() {
                        const val = document.getElementById('benPicker').value;
                        if (val) document.getElementById('toAccountInput').value = val;
                    }
                    function updatePreview() {
                        const sel = document.getElementById('fromAccountSelect');
                        if (!sel || !sel.selectedOptions.length) return;
                        const opt = sel.selectedOptions[0];
                        document.getElementById('previewBalance').textContent = '₹' + Number(opt.dataset.balance || 0).toLocaleString('en-IN', {minimumFractionDigits:2, maximumFractionDigits:2});
                        document.getElementById('previewLimit').textContent = '₹' + Number(opt.dataset.limit || 0).toLocaleString('en-IN', {minimumFractionDigits:2, maximumFractionDigits:2});
                    }
                    updatePreview();
                </script>
                """, Map.of(
                "ALERTS", alertsBanner(success, error, "transfer-success", "transfer-error"),
                "FROM_OPTS", fromOptions.toString(),
                "BEN_OPTS", benOptions.toString()
        ));
        return layout(user, "Fund Transfer", "/transfer", pendingLoansBadge, body);
    }

    public static String loansPage(User user, List<Loan> loans, List<Account> targetAccounts,
                                   int pendingLoansBadge, String success, String error) {
        StringBuilder acctOptions = new StringBuilder();
        for (Account a : targetAccounts) {
            acctOptions.append("<option value=\"").append(esc(a.accountNumber())).append("\">")
                    .append(esc(a.accountNumber())).append(" — ").append(esc(a.customerName()))
                    .append("</option>");
        }

        StringBuilder rows = new StringBuilder();
        for (Loan l : loans) {
            boolean isPending = "PENDING".equalsIgnoreCase(l.status());
            rows.append("<tr data-testid=\"loan-row-").append(esc(l.loanNumber())).append("\">")
                    .append("<td class=\"mono\">").append(esc(l.loanNumber())).append("</td>")
                    .append("<td>").append(esc(l.loanType())).append("</td>")
                    .append("<td class=\"mono\">").append(esc(l.targetAccountNumber())).append("</td>")
                    .append("<td class=\"mono\">").append(money(l.principalAmount())).append("</td>")
                    .append("<td class=\"mono\">").append(l.annualInterestRate()).append("% / ").append(l.tenureMonths()).append("m</td>")
                    .append("<td class=\"mono\">").append(money(l.monthlyEmi())).append("</td>")
                    .append("<td data-testid=\"loan-status-").append(esc(l.loanNumber())).append("\">").append(statusBadge(l.status())).append("</td>");
            if (user.isAdmin()) {
                rows.append("<td>");
                if (isPending) {
                    rows.append("<div style=\"display:flex;gap:6px;\">")
                            .append("<form method=\"post\" action=\"/loans/review\" style=\"display:inline;\">")
                            .append("<input type=\"hidden\" name=\"loanNumber\" value=\"").append(esc(l.loanNumber())).append("\">")
                            .append("<input type=\"hidden\" name=\"decision\" value=\"APPROVE\">")
                            .append("<button type=\"submit\" class=\"btn btn-success btn-sm\" data-testid=\"loan-approve-btn-").append(esc(l.loanNumber())).append("\">Approve</button></form>")
                            .append("<form method=\"post\" action=\"/loans/review\" style=\"display:inline;\">")
                            .append("<input type=\"hidden\" name=\"loanNumber\" value=\"").append(esc(l.loanNumber())).append("\">")
                            .append("<input type=\"hidden\" name=\"decision\" value=\"REJECT\">")
                            .append("<button type=\"submit\" class=\"btn btn-danger btn-sm\" data-testid=\"loan-reject-btn-").append(esc(l.loanNumber())).append("\">Reject</button></form>")
                            .append("</div>");
                } else {
                    rows.append("<span style=\"font-size:12px;color:var(--text-muted);\">Reviewed</span>");
                }
                rows.append("</td>");
            }
            rows.append("</tr>");
        }
        if (loans.isEmpty()) {
            rows.append("<tr><td colspan=\"").append(user.isAdmin() ? 8 : 7).append("\" style=\"text-align:center;\">No loan applications found.</td></tr>");
        }

        String body = render("""
                {{ALERTS}}
                <div class="grid-equal">
                    <div class="card">
                        <div class="card-header"><span class="card-title">Interactive Reducing-Balance EMI Calculator (INR)</span></div>
                        <div class="form-grid">
                            <div class="form-group">
                                <label>Principal (₹ INR)</label>
                                <input type="number" id="calcPrincipal" value="25000" oninput="recalcEmi()" data-testid="emi-calc-principal">
                            </div>
                            <div class="form-group">
                                <label>Annual Rate (%)</label>
                                <input type="number" step="0.1" id="calcRate" value="9.5" oninput="recalcEmi()" data-testid="emi-calc-rate">
                            </div>
                            <div class="form-group">
                                <label>Tenure (Months)</label>
                                <input type="number" id="calcTenure" value="36" oninput="recalcEmi()" data-testid="emi-calc-tenure">
                            </div>
                        </div>
                        <div style="margin-top:8px;padding:14px;border-radius:10px;background:var(--bg-elevated);display:flex;justify-content:space-between;align-items:center;">
                            <span style="color:var(--text-secondary);">Estimated Monthly EMI (INR)</span>
                            <span class="mono" style="font-size:22px;font-weight:700;color:var(--accent-cyan);" id="calcResult" data-testid="emi-calc-result">₹800.82</span>
                        </div>
                    </div>

                    <div class="card">
                        <div class="card-header"><span class="card-title">Submit Loan Application</span></div>
                        <form method="post" action="/loans/apply">
                            <div class="form-grid">
                                <div class="form-group">
                                    <label>Loan Product</label>
                                    <select name="loanType" data-testid="loan-type-select">
                                        <option value="PERSONAL">PERSONAL</option>
                                        <option value="HOME">HOME</option>
                                        <option value="AUTO">AUTO</option>
                                    </select>
                                </div>
                                <div class="form-group">
                                    <label>Disbursal Target Account</label>
                                    <select name="targetAccount" data-testid="loan-target-account">{{ACCT_OPTS}}</select>
                                </div>
                                <div class="form-group">
                                    <label>Principal Amount (₹ INR)</label>
                                    <input type="number" step="0.01" name="principal" required value="10000.00" data-testid="loan-principal-input">
                                </div>
                                <div class="form-group">
                                    <label>Interest Rate (%)</label>
                                    <input type="number" step="0.01" name="interestRate" required value="9.50" data-testid="loan-rate-input">
                                </div>
                                <div class="form-group">
                                    <label>Tenure (Months)</label>
                                    <input type="number" name="tenureMonths" required value="24" data-testid="loan-tenure-input">
                                </div>
                                <div class="form-group">
                                    <label>Purpose</label>
                                    <input type="text" name="purpose" required placeholder="Working capital / Home renovation" data-testid="loan-purpose-input">
                                </div>
                            </div>
                            <button type="submit" class="btn btn-primary" data-testid="loan-apply-submit">Submit Loan Application</button>
                        </form>
                    </div>
                </div>

                <div class="card">
                    <div class="card-header"><span class="card-title">Loan Origination &amp; Underwriting Queue (INR)</span></div>
                    <div class="table-wrap">
                        <table data-testid="loans-table">
                            <thead>
                                <tr>
                                    <th>Loan #</th><th>Product</th><th>Disbursal Acct</th><th>Principal (INR)</th>
                                    <th>Rate / Tenure</th><th>Monthly EMI (INR)</th><th>Status</th>{{UNDERWRITING_TH}}
                                </tr>
                            </thead>
                            <tbody>{{ROWS}}</tbody>
                        </table>
                    </div>
                </div>
                <script>
                    function recalcEmi() {
                        const p = parseFloat(document.getElementById('calcPrincipal').value) || 0;
                        const annual = parseFloat(document.getElementById('calcRate').value) || 0;
                        const n = parseInt(document.getElementById('calcTenure').value, 10) || 1;
                        let emi = 0;
                        if (annual <= 0) {
                            emi = p / n;
                        } else {
                            const r = annual / 1200;
                            const f = Math.pow(1 + r, n);
                            emi = (p * r * f) / (f - 1);
                        }
                        document.getElementById('calcResult').textContent = '₹' + emi.toFixed(2);
                    }
                    recalcEmi();
                </script>
                """, Map.of(
                "ALERTS", alertsBanner(success, error, "loan-success", "loan-error"),
                "ACCT_OPTS", acctOptions.toString(),
                "UNDERWRITING_TH", user.isAdmin() ? "<th>Underwriting</th>" : "",
                "ROWS", rows.toString()
        ));
        return layout(user, "Loans & Underwriting", "/loans", pendingLoansBadge, body);
    }

    public static String transactionsPage(User user, PagedResult<TransactionRecord> paged, String accountFilter,
                                          String typeFilter, String query, int pendingLoansBadge) {
        StringBuilder rows = new StringBuilder();
        for (TransactionRecord tx : paged.items()) {
            rows.append("<tr data-testid=\"tx-row-").append(esc(tx.txReference())).append("\">")
                    .append("<td class=\"mono\">").append(esc(tx.txReference())).append("</td>")
                    .append("<td><span class=\"badge badge-info\">").append(esc(tx.txType())).append("</span></td>")
                    .append("<td class=\"mono\">").append(esc(tx.fromAccountNumber() == null ? "-" : tx.fromAccountNumber())).append("</td>")
                    .append("<td class=\"mono\">").append(esc(tx.toAccountNumber() == null ? "-" : tx.toAccountNumber())).append("</td>")
                    .append("<td class=\"mono\">").append(money(tx.amount())).append("</td>")
                    .append("<td>").append(statusBadge(tx.status())).append("</td>")
                    .append("<td>").append(esc(tx.description())).append("</td>")
                    .append("<td style=\"font-size:12px;\">").append(esc(tx.initiatedBy())).append("</td>")
                    .append("</tr>");
        }
        if (paged.items().isEmpty()) {
            rows.append("<tr><td colspan=\"8\" style=\"text-align:center;\">No matching ledger transactions.</td></tr>");
        }

        String filterQs = "account=" + urlEnc(accountFilter) + "&type=" + urlEnc(typeFilter) + "&q=" + urlEnc(query);
        int prevPage = Math.max(1, paged.page() - 1);
        int nextPage = Math.min(paged.totalPages(), paged.page() + 1);

        String body = render("""
                <div class="card">
                    <div class="card-header">
                        <span class="card-title">Transaction Ledger &amp; Statements</span>
                        <a href="/transactions/export.csv?{{FILTER_QS}}" class="btn btn-success btn-sm" data-testid="export-csv-btn">
                            Download CSV Statement
                        </a>
                    </div>
                    <form method="get" action="/transactions" class="filter-bar">
                        <input type="text" name="q" value="{{QUERY}}" placeholder="Search reference, memo, account..." data-testid="tx-search-input">
                        <input type="text" name="account" value="{{ACCT_FILTER}}" placeholder="Account # (e.g. ACC1001)" data-testid="tx-account-filter">
                        <select name="type" data-testid="tx-type-filter">
                            <option value="ALL" {{SEL_ALL}}>All Types</option>
                            <option value="TRANSFER" {{SEL_TRANSFER}}>TRANSFER</option>
                            <option value="DEPOSIT" {{SEL_DEPOSIT}}>DEPOSIT</option>
                            <option value="WITHDRAWAL" {{SEL_WITHDRAWAL}}>WITHDRAWAL</option>
                            <option value="LOAN_DISBURSAL" {{SEL_LOAN}}>LOAN_DISBURSAL</option>
                            <option value="SCHEDULED_TRANSFER" {{SEL_SCHED}}>SCHEDULED_TRANSFER</option>
                        </select>
                        <button type="submit" class="btn btn-primary btn-sm" data-testid="tx-filter-submit">Filter Ledger</button>
                    </form>
                    <div class="table-wrap">
                        <table data-testid="transactions-table">
                            <thead>
                                <tr><th>Reference</th><th>Type</th><th>From</th><th>To</th><th>Amount (INR)</th><th>Status</th><th>Description</th><th>Initiated By</th></tr>
                            </thead>
                            <tbody>{{ROWS}}</tbody>
                        </table>
                    </div>
                    <div class="pagination">
                        <span style="font-size:13px;color:var(--text-muted);" data-testid="tx-page-info">{{PAGE_INFO}}</span>
                        <div style="display:flex;gap:8px;">
                            <a class="btn btn-secondary btn-sm" data-testid="tx-prev-btn" href="/transactions?{{FILTER_QS}}&page={{PREV_PAGE}}">Prev</a>
                            <a class="btn btn-secondary btn-sm" data-testid="tx-next-btn" href="/transactions?{{FILTER_QS}}&page={{NEXT_PAGE}}">Next</a>
                        </div>
                    </div>
                </div>
                """, Map.ofEntries(
                Map.entry("FILTER_QS", filterQs),
                Map.entry("QUERY", esc(query)),
                Map.entry("ACCT_FILTER", esc("ALL".equalsIgnoreCase(accountFilter) ? "" : accountFilter)),
                Map.entry("SEL_ALL", selected(typeFilter, "ALL")),
                Map.entry("SEL_TRANSFER", selected(typeFilter, "TRANSFER")),
                Map.entry("SEL_DEPOSIT", selected(typeFilter, "DEPOSIT")),
                Map.entry("SEL_WITHDRAWAL", selected(typeFilter, "WITHDRAWAL")),
                Map.entry("SEL_LOAN", selected(typeFilter, "LOAN_DISBURSAL")),
                Map.entry("SEL_SCHED", selected(typeFilter, "SCHEDULED_TRANSFER")),
                Map.entry("ROWS", rows.toString()),
                Map.entry("PAGE_INFO", "Page " + paged.page() + " of " + paged.totalPages() + " (" + paged.totalItems() + " entries)"),
                Map.entry("PREV_PAGE", String.valueOf(prevPage)),
                Map.entry("NEXT_PAGE", String.valueOf(nextPage))
        ));
        return layout(user, "Transaction Ledger", "/transactions", pendingLoansBadge, body);
    }

    public static String auditLogsPage(User user, PagedResult<AuditLog> paged, String actionFilter, String query, int pendingLoansBadge) {
        StringBuilder rows = new StringBuilder();
        for (AuditLog log : paged.items()) {
            rows.append("<tr>")
                    .append("<td class=\"mono\">#").append(log.id()).append("</td>")
                    .append("<td>").append(esc(log.actorEmail())).append("</td>")
                    .append("<td><span class=\"badge badge-info\">").append(esc(log.actorRole())).append("</span></td>")
                    .append("<td class=\"mono\">").append(esc(log.action())).append("</td>")
                    .append("<td class=\"mono\">").append(esc(log.targetEntity())).append("</td>")
                    .append("<td>").append(esc(log.details())).append("</td>")
                    .append("<td style=\"font-size:12px;\">").append(log.createdAt() == null ? "" : esc(log.createdAt().toString())).append("</td>")
                    .append("</tr>");
        }
        if (paged.items().isEmpty()) {
            rows.append("<tr><td colspan=\"7\" style=\"text-align:center;\">No audit events matched your filter.</td></tr>");
        }

        String body = render("""
                <div class="card">
                    <div class="card-header">
                        <span class="card-title">Security &amp; Compliance Audit Trail</span>
                        <span class="badge badge-info">Admin Only · Immutable Log</span>
                    </div>
                    <form method="get" action="/audit-logs" class="filter-bar">
                        <input type="text" name="q" value="{{QUERY}}" placeholder="Search actor, target, details..." data-testid="audit-search-input">
                        <select name="action" data-testid="audit-action-filter">
                            <option value="ALL" {{SEL_ALL}}>All Events</option>
                            <option value="USER_LOGIN" {{SEL_LOGIN}}>USER_LOGIN</option>
                            <option value="ACCOUNT_CREATED" {{SEL_CREATED}}>ACCOUNT_CREATED</option>
                            <option value="ACCOUNT_FROZEN" {{SEL_FROZEN}}>ACCOUNT_FROZEN</option>
                            <option value="ACCOUNT_UNFROZEN" {{SEL_UNFROZEN}}>ACCOUNT_UNFROZEN</option>
                            <option value="FUND_TRANSFER" {{SEL_TRANSFER}}>FUND_TRANSFER</option>
                            <option value="LOAN_APPROVED" {{SEL_LOAN}}>LOAN_APPROVED</option>
                        </select>
                        <button type="submit" class="btn btn-primary btn-sm" data-testid="audit-filter-submit">Filter Audit Trail</button>
                    </form>
                    <div class="table-wrap">
                        <table data-testid="audit-logs-table">
                            <thead>
                                <tr><th>ID</th><th>Actor</th><th>Role</th><th>Action</th><th>Target</th><th>Details</th><th>Timestamp</th></tr>
                            </thead>
                            <tbody>{{ROWS}}</tbody>
                        </table>
                    </div>
                </div>
                """, Map.of(
                "QUERY", esc(query),
                "SEL_ALL", selected(actionFilter, "ALL"),
                "SEL_LOGIN", selected(actionFilter, "USER_LOGIN"),
                "SEL_CREATED", selected(actionFilter, "ACCOUNT_CREATED"),
                "SEL_FROZEN", selected(actionFilter, "ACCOUNT_FROZEN"),
                "SEL_UNFROZEN", selected(actionFilter, "ACCOUNT_UNFROZEN"),
                "SEL_TRANSFER", selected(actionFilter, "FUND_TRANSFER"),
                "SEL_LOAN", selected(actionFilter, "LOAN_APPROVED"),
                "ROWS", rows.toString()
        ));
        return layout(user, "Security Audit Logs", "/audit-logs", pendingLoansBadge, body);
    }

    public static String profilePage(User user, int pendingLoansBadge, String success, String error) {
        String body = render("""
                {{ALERTS}}
                <div class="card" style="max-width:680px;">
                    <div class="card-header">
                        <span class="card-title">Profile &amp; Security Controls</span>
                        <span class="badge badge-info">{{ROLE}}</span>
                    </div>
                    <form method="post" action="/profile">
                        <div class="form-grid">
                            <div class="form-group">
                                <label>Full Name</label>
                                <input type="text" name="fullName" required value="{{FULL_NAME}}" data-testid="profile-fullname-input">
                            </div>
                            <div class="form-group">
                                <label>Email (Read-Only)</label>
                                <input type="email" value="{{EMAIL}}" disabled>
                            </div>
                            <div class="form-group">
                                <label>Phone Number</label>
                                <input type="text" name="phone" required value="{{PHONE}}" data-testid="profile-phone-input">
                            </div>
                            <div class="form-group">
                                <label>City</label>
                                <input type="text" name="city" required value="{{CITY}}" data-testid="profile-city-input">
                            </div>
                        </div>
                        <div style="display:flex;flex-direction:column;gap:10px;margin:14px 0 18px;">
                            <label style="display:flex;align-items:center;gap:10px;cursor:pointer;">
                                <input type="checkbox" name="twoFactorEnabled" value="true" style="width:auto;" {{TWO_FA_CHECKED}} data-testid="profile-2fa-toggle">
                                <span>Enable Hardware / TOTP Two-Factor Authentication (2FA)</span>
                            </label>
                            <label style="display:flex;align-items:center;gap:10px;cursor:pointer;">
                                <input type="checkbox" name="txAlertsEnabled" value="true" style="width:auto;" {{ALERTS_CHECKED}} data-testid="profile-alerts-toggle">
                                <span>Receive Instant Real-Time Transaction Security Alerts</span>
                            </label>
                        </div>
                        <button type="submit" class="btn btn-primary" data-testid="profile-save-submit">Save Security Preferences</button>
                    </form>
                </div>
                """, Map.of(
                "ALERTS", alertsBanner(success, error, null, null),
                "ROLE", esc(user.role()),
                "FULL_NAME", esc(user.fullName()),
                "EMAIL", esc(user.email()),
                "PHONE", esc(user.phone()),
                "CITY", esc(user.city()),
                "TWO_FA_CHECKED", user.twoFactorEnabled() ? "checked" : "",
                "ALERTS_CHECKED", user.txAlertsEnabled() ? "checked" : ""
        ));
        return layout(user, "Profile & Security", "/profile", pendingLoansBadge, body);
    }

    public static String accessDeniedPage(User user, String requiredRole, String attemptedPath, int pendingLoansBadge) {
        String body = render("""
                <div class="card" style="max-width:680px;border-color:rgba(239,68,68,0.45);" data-testid="access-denied-banner">
                    <div style="display:flex;align-items:center;gap:12px;margin-bottom:12px;">
                        <span class="badge badge-frozen">HTTP 403 FORBIDDEN</span>
                        <h2 style="font-size:20px;color:#fca5a5;">Role-Based Access Control (RBAC) Enforcement</h2>
                    </div>
                    <p style="color:var(--text-secondary);margin-bottom:16px;">
                        Access to <span class="mono">{{PATH}}</span> requires
                        <strong>{{REQUIRED_ROLE}}</strong> privileges. Your active session role is
                        <strong>{{USER_ROLE}}</strong>.
                    </p>
                    <a href="/dashboard" class="btn btn-primary btn-sm" data-testid="back-to-dashboard-btn">Return to Dashboard</a>
                </div>
                """, Map.of(
                "PATH", esc(attemptedPath),
                "REQUIRED_ROLE", esc(requiredRole),
                "USER_ROLE", esc(user.role())
        ));
        return layout(user, "Access Denied", attemptedPath, pendingLoansBadge, body);
    }

    private static String layout(User user, String pageTitle, String activePath, int pendingLoansBadge, String bodyHtml) {
        String roleClass = user.isAdmin() ? "role-admin" : "role-customer";
        String adminSection = user.isAdmin()
                ? "<div class=\"nav-section-label\">Administration</div>"
                + navLink("/create-account", "New Onboarding", activePath, null, "nav-create-account")
                + navLink("/audit-logs", "Security Audit Logs", activePath, null, "nav-audit-logs")
                : "";

        String coreLinks = navLink("/dashboard", "Dashboard", activePath, null, "nav-dashboard")
                + navLink("/accounts", "Accounts", activePath, null, "nav-accounts")
                + navLink("/transfer", "Fund Transfer", activePath, null, "nav-transfer")
                + navLink("/beneficiaries", "Beneficiaries", activePath, null, "nav-beneficiaries")
                + navLink("/loans", "Loans & EMI", activePath, pendingLoansBadge > 0 ? String.valueOf(pendingLoansBadge) : null, "nav-loans")
                + navLink("/transactions", "Transactions", activePath, null, "nav-transactions")
                + adminSection
                + "<div class=\"nav-section-label\">Preferences</div>"
                + navLink("/profile", "Profile & 2FA", activePath, null, "nav-profile");

        return render("""
                <!DOCTYPE html>
                <html lang="en">
                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                    <title>{{PAGE_TITLE}} | NeoBank Portal</title>
                    <style>{{CSS}}</style>
                </head>
                <body>
                <div class="app-shell">
                    <aside class="sidebar" data-testid="sidebar-nav">
                        <div class="brand">
                            <div class="brand-mark">NB</div>
                            <div>
                                <div class="brand-title">NeoBank Core</div>
                                <div class="brand-sub">v2.0 Enterprise</div>
                            </div>
                        </div>
                        <div class="nav-section-label">Core Banking</div>
                        {{NAV_LINKS}}
                    </aside>
                    <div class="main-area">
                        <header class="top-header" data-testid="top-header">
                            <div class="header-title">{{PAGE_TITLE}}</div>
                            <div class="header-right">
                                <span style="font-size:13px;color:var(--text-secondary);">{{FULL_NAME}}</span>
                                <span class="role-pill {{ROLE_CLASS}}" data-testid="user-role-badge">{{ROLE}}</span>
                                <a href="/logout" class="btn btn-secondary btn-sm" data-testid="logout-btn">Logout</a>
                            </div>
                        </header>
                        <main class="content">
                            {{BODY}}
                        </main>
                    </div>
                </div>
                </body>
                </html>
                """, Map.of(
                "PAGE_TITLE", esc(pageTitle),
                "CSS", SHARED_CSS,
                "NAV_LINKS", coreLinks,
                "FULL_NAME", esc(user.fullName()),
                "ROLE_CLASS", roleClass,
                "ROLE", esc(user.role()),
                "BODY", bodyHtml
        ));
    }

    private static String render(String template, Map<String, String> vars) {
        String out = template;
        for (Map.Entry<String, String> e : vars.entrySet()) {
            out = out.replace("{{" + e.getKey() + "}}", e.getValue() == null ? "" : e.getValue());
        }
        return out;
    }

    private static String navLink(String href, String label, String activePath, String badge, String testId) {
        String activeCls = href.equals(activePath) ? " active" : "";
        String badgeHtml = badge == null ? "" : "<span class=\"nav-badge\">" + esc(badge) + "</span>";
        return "<a href=\"" + href + "\" class=\"nav-link" + activeCls + "\" data-testid=\"" + testId + "\">"
                + "<span class=\"nav-left\">" + label + "</span>" + badgeHtml + "</a>";
    }

    private static String alertsBanner(String success, String error, String successTestId, String errorTestId) {
        StringBuilder sb = new StringBuilder();
        if (success != null && !success.isBlank()) {
            String tid = successTestId != null ? successTestId : "toast-banner";
            sb.append("<div class=\"alert alert-success\" data-testid=\"").append(tid).append("\">")
                    .append(esc(success)).append("</div>");
        }
        if (error != null && !error.isBlank()) {
            String tid = errorTestId != null ? errorTestId : "toast-banner";
            sb.append("<div class=\"alert alert-error\" data-testid=\"").append(tid).append("\">")
                    .append(esc(error)).append("</div>");
        }
        return sb.toString();
    }

    private static String statusBadge(String status) {
        if (status == null) {
            return "";
        }
        String s = status.toUpperCase();
        String cls = switch (s) {
            case "ACTIVE", "APPROVED", "COMPLETED", "VERIFIED" -> "badge-active";
            case "FROZEN", "REJECTED", "FAILED" -> "badge-frozen";
            case "PENDING", "SCHEDULED" -> "badge-pending";
            default -> "badge-info";
        };
        return "<span class=\"badge " + cls + "\">" + esc(s) + "</span>";
    }

    private static String money(BigDecimal amount) {
        if (amount == null) {
            return "₹0.00";
        }
        BigDecimal scaled = amount.setScale(2, RoundingMode.HALF_UP);
        boolean negative = scaled.signum() < 0;
        String plain = scaled.abs().toPlainString();
        int dotIdx = plain.indexOf('.');
        String intPart = plain.substring(0, dotIdx);
        String decPart = plain.substring(dotIdx);

        String formattedInt;
        if (intPart.length() <= 3) {
            formattedInt = intPart;
        } else {
            String lastThree = intPart.substring(intPart.length() - 3);
            String remaining = intPart.substring(0, intPart.length() - 3);
            StringBuilder sb = new StringBuilder();
            for (int i = remaining.length() - 1, count = 0; i >= 0; i--, count++) {
                if (count > 0 && count % 2 == 0) {
                    sb.append(',');
                }
                sb.append(remaining.charAt(i));
            }
            formattedInt = sb.reverse().append(',').append(lastThree).toString();
        }
        return (negative ? "-₹" : "₹") + formattedInt + decPart;
    }

    private static String selected(String current, String value) {
        return value.equalsIgnoreCase(current) ? "selected" : "";
    }

    private static String urlEnc(String v) {
        if (v == null) {
            return "";
        }
        return URLEncoder.encode(v, StandardCharsets.UTF_8);
    }

    private static String esc(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private static String escJs(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("\\", "\\\\").replace("'", "\\'");
    }
}
