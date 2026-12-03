package com.banking.qa.app;

import com.banking.qa.model.BankingModels.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 2026 Fintech Bento Grid + Floating Slim Rail + Interactive Metallic Card UI templates.
 * Preserves all backend contracts, routes, form inputs, and data-testid selectors.
 */
public final class HtmlTemplates {

    private HtmlTemplates() {
    }

    private static final String FONT_HEAD_TAGS = """
            <meta name="color-scheme" content="light dark">
            <link rel="preconnect" href="https://fonts.googleapis.com">
            <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
            <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=IBM+Plex+Mono:wght@400;500;600&family=Outfit:wght@400;500;600;700;800&display=swap" media="print" onload="this.media='all'">
            <script>
                (function() {
                    try {
                        var t = localStorage.getItem('neobank_theme') || 'light';
                        document.documentElement.setAttribute('data-theme', t);
                    } catch (e) {
                        document.documentElement.setAttribute('data-theme', 'light');
                    }
                })();
            </script>
            """;

    private static final String SHARED_CSS = """
            :root, [data-theme="light"] {
                --bg-canvas: #F4F5F0;
                --bg-surface: #FFFFFF;
                --bg-subtle: #ECEEE7;
                --bg-rail: #FFFFFF;
                --bg-input: #F9FAF6;
                --border: #E4E6DE;
                --border-strong: #CDD2C4;
                --text-primary: #111A14;
                --text-secondary: #526056;
                --text-muted: #6C7A70;
                --pine: #163300;
                --pine-hover: #214A00;
                --btn-primary-ink: #FFFFFF;
                --lime: #9FE870;
                --lime-soft: rgba(159, 232, 112, 0.28);
                --credit: #15803D;
                --credit-bg: rgba(21, 128, 61, 0.11);
                --debit: #DC2626;
                --debit-bg: rgba(220, 38, 38, 0.10);
                --amber: #B45309;
                --amber-bg: rgba(217, 119, 6, 0.12);
                --shadow-card: 0 1px 2px rgba(17, 26, 20, 0.04), 0 10px 28px rgba(17, 26, 20, 0.055);
                --shadow-float: 0 16px 40px rgba(22, 51, 0, 0.12);
            }
            [data-theme="dark"] {
                --bg-canvas: #0B120E;
                --bg-surface: #131D17;
                --bg-subtle: #1A271F;
                --bg-rail: #101914;
                --bg-input: #0F1712;
                --border: #223228;
                --border-strong: #314739;
                --text-primary: #F3F6F1;
                --text-secondary: #A9B8AE;
                --text-muted: #7C8F82;
                --pine: #9FE870;
                --pine-hover: #B4F18C;
                --btn-primary-ink: #0B1900;
                --lime: #9FE870;
                --lime-soft: rgba(159, 232, 112, 0.16);
                --credit: #4ADE80;
                --credit-bg: rgba(74, 222, 128, 0.14);
                --debit: #F87171;
                --debit-bg: rgba(248, 113, 113, 0.14);
                --amber: #FBBF24;
                --amber-bg: rgba(251, 191, 36, 0.14);
                --shadow-card: 0 2px 6px rgba(0, 0, 0, 0.25), 0 14px 34px rgba(0, 0, 0, 0.35);
                --shadow-float: 0 20px 48px rgba(0, 0, 0, 0.55);
            }
            * { box-sizing: border-box; margin: 0; padding: 0; }
            body {
                font-family: 'Outfit', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
                background: var(--bg-canvas);
                color: var(--text-primary);
                line-height: 1.5;
                min-height: 100vh;
                transition: background-color 0.2s ease, color 0.2s ease;
                -webkit-font-smoothing: antialiased;
            }
            a { color: var(--pine); text-decoration: none; font-weight: 500; }
            a:hover { text-decoration: underline; }
            .mono {
                font-family: 'IBM Plex Mono', 'Cascadia Code', Consolas, monospace;
                font-variant-numeric: tabular-nums;
            }
            .num { font-variant-numeric: tabular-nums; }

            /* Floating Slim Left Navigation Rail */
            .app-shell {
                display: flex;
                min-height: 100vh;
                padding: 16px;
                gap: 18px;
                max-width: 1580px;
                margin: 0 auto;
            }
            .rail {
                width: 232px;
                flex-shrink: 0;
                background: var(--bg-rail);
                border: 1px solid var(--border);
                border-radius: 22px;
                padding: 18px 12px;
                display: flex;
                flex-direction: column;
                justify-content: space-between;
                box-shadow: var(--shadow-card);
                position: sticky;
                top: 16px;
                height: calc(100vh - 32px);
                overflow-y: auto;
            }
            .brand {
                display: flex;
                align-items: center;
                gap: 11px;
                padding: 6px 8px 16px;
                border-bottom: 1px solid var(--border);
                margin-bottom: 12px;
            }
            .brand-mark {
                width: 38px;
                height: 38px;
                border-radius: 12px;
                background: #163300;
                color: #9FE870;
                display: flex;
                align-items: center;
                justify-content: center;
                font-weight: 800;
                font-size: 15px;
                letter-spacing: -0.4px;
                box-shadow: inset 0 1px 0 rgba(255,255,255,0.18);
                flex-shrink: 0;
            }
            .brand-title { font-size: 16px; font-weight: 700; letter-spacing: -0.2px; color: var(--text-primary); }
            .brand-sub { font-size: 11px; color: var(--text-muted); font-weight: 500; }
            .nav-group-label {
                font-size: 10.5px;
                font-weight: 700;
                text-transform: uppercase;
                letter-spacing: 0.9px;
                color: var(--text-muted);
                padding: 10px 10px 4px;
            }
            .nav-link {
                display: flex;
                align-items: center;
                justify-content: space-between;
                padding: 9px 11px;
                border-radius: 12px;
                color: var(--text-secondary);
                font-size: 13.5px;
                font-weight: 500;
                margin-bottom: 2px;
                transition: all 0.16s ease;
            }
            .nav-link:hover {
                background: var(--bg-subtle);
                color: var(--text-primary);
                text-decoration: none;
            }
            .nav-link.active {
                background: var(--lime-soft);
                color: var(--text-primary);
                font-weight: 600;
                box-shadow: inset 3px 0 0 #9FE870;
            }
            .nav-left { display: flex; align-items: center; gap: 9px; }
            .nav-icon { width: 16px; height: 16px; flex-shrink: 0; opacity: 0.85; }
            .nav-badge {
                background: #163300;
                color: #9FE870;
                font-size: 11px;
                font-weight: 700;
                padding: 1px 7px;
                border-radius: 999px;
            }
            .rail-footer {
                margin-top: 14px;
                padding-top: 12px;
                border-top: 1px solid var(--border);
                display: flex;
                flex-direction: column;
                gap: 8px;
            }
            .rail-user-chip {
                display: flex;
                align-items: center;
                gap: 10px;
                padding: 8px;
                border-radius: 12px;
                background: var(--bg-subtle);
            }
            .avatar-circle {
                width: 32px;
                height: 32px;
                border-radius: 999px;
                background: #163300;
                color: #9FE870;
                font-weight: 700;
                font-size: 12px;
                display: flex;
                align-items: center;
                justify-content: center;
                flex-shrink: 0;
            }
            .theme-toggle {
                display: inline-flex;
                align-items: center;
                justify-content: center;
                gap: 6px;
                padding: 7px 12px;
                border-radius: 999px;
                border: 1px solid var(--border-strong);
                background: var(--bg-surface);
                color: var(--text-primary);
                font-family: inherit;
                font-size: 12.5px;
                font-weight: 600;
                cursor: pointer;
                transition: all 0.15s ease;
            }
            .theme-toggle:hover { background: var(--bg-subtle); }

            /* Main Workspace & Top Header */
            .main-area { flex: 1; display: flex; flex-direction: column; min-width: 0; }
            .top-header {
                background: var(--bg-surface);
                border: 1px solid var(--border);
                border-radius: 18px;
                padding: 12px 22px;
                display: flex;
                align-items: center;
                justify-content: space-between;
                margin-bottom: 18px;
                box-shadow: var(--shadow-card);
                gap: 12px;
                flex-wrap: wrap;
            }
            .header-title { font-size: 18px; font-weight: 700; letter-spacing: -0.3px; }
            .header-right { display: flex; align-items: center; gap: 10px; flex-wrap: wrap; }
            .role-pill {
                font-size: 11px;
                font-weight: 700;
                padding: 4px 10px;
                border-radius: 999px;
                letter-spacing: 0.6px;
                text-transform: uppercase;
            }
            .role-admin { background: #163300; color: #9FE870; }
            .role-customer { background: var(--lime-soft); color: var(--text-primary); border: 1px solid rgba(22, 51, 0, 0.2); }
            .content { width: 100%; display: flex; flex-direction: column; gap: 18px; }

            /* Bento Cards & Grids */
            .bento-card {
                background: var(--bg-surface);
                border: 1px solid var(--border);
                border-radius: 20px;
                padding: 22px;
                box-shadow: var(--shadow-card);
                transition: transform 0.18s ease, box-shadow 0.18s ease;
            }
            .bento-hero-row {
                display: grid;
                grid-template-columns: 1.25fr 1fr 1.15fr;
                gap: 18px;
            }
            .kpi-strip {
                display: grid;
                grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
                gap: 16px;
            }
            .grid-2 { display: grid; grid-template-columns: 1.35fr 1fr; gap: 18px; }
            .grid-equal { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 18px; }
            @media (max-width: 1180px) {
                .bento-hero-row { grid-template-columns: 1fr 1fr; }
            }
            @media (max-width: 960px) {
                .app-shell { flex-direction: column; padding: 12px; }
                .rail {
                    width: 100%;
                    height: auto;
                    position: static;
                    border-radius: 18px;
                    padding: 12px;
                }
                .rail-nav-list { display: flex; flex-wrap: wrap; gap: 4px; }
                .nav-group-label { display: none; }
                .bento-hero-row, .grid-2, .grid-equal { grid-template-columns: 1fr; }
            }

            /* Forest Pine Hero Balance Tile */
            .hero-pine-card {
                background: radial-gradient(circle at 88% 12%, rgba(159, 232, 112, 0.24), transparent 48%),
                            radial-gradient(circle at 12% 95%, rgba(159, 232, 112, 0.14), transparent 55%),
                            #163300;
                color: #F4F7F1;
                border: 1px solid rgba(159, 232, 112, 0.25);
                border-radius: 20px;
                padding: 24px;
                box-shadow: var(--shadow-float);
                display: flex;
                flex-direction: column;
                justify-content: space-between;
                gap: 16px;
            }
            .hero-eyebrow {
                font-size: 12px;
                font-weight: 600;
                text-transform: uppercase;
                letter-spacing: 0.9px;
                color: rgba(244, 247, 241, 0.72);
            }
            .hero-balance {
                font-size: 36px;
                font-weight: 800;
                letter-spacing: -1px;
                line-height: 1.1;
                color: #FFFFFF;
                margin-top: 6px;
            }
            .acct-copy-pill {
                display: inline-flex;
                align-items: center;
                gap: 8px;
                padding: 5px 12px;
                border-radius: 999px;
                background: rgba(255, 255, 255, 0.10);
                border: 1px solid rgba(255, 255, 255, 0.18);
                color: #E7F5DC;
                font-size: 12.5px;
                cursor: pointer;
                transition: background 0.15s ease;
            }
            .acct-copy-pill:hover { background: rgba(159, 232, 112, 0.22); }
            .hero-actions { display: flex; gap: 8px; flex-wrap: wrap; }
            .pill-lime {
                background: #9FE870;
                color: #112600;
                border-radius: 999px;
                padding: 9px 16px;
                font-size: 13px;
                font-weight: 700;
                display: inline-flex;
                align-items: center;
                gap: 6px;
            }
            .pill-lime:hover { background: #B3F08C; text-decoration: none; }
            .pill-glass {
                background: rgba(255, 255, 255, 0.12);
                color: #FFFFFF;
                border: 1px solid rgba(255, 255, 255, 0.2);
                border-radius: 999px;
                padding: 9px 15px;
                font-size: 13px;
                font-weight: 600;
                display: inline-flex;
                align-items: center;
                gap: 6px;
            }
            .pill-glass:hover { background: rgba(255, 255, 255, 0.20); text-decoration: none; }

            /* 3D-Tilt Metallic Virtual Debit Card */
            .metal-card-wrap { perspective: 900px; }
            .metal-card {
                position: relative;
                overflow: hidden;
                border-radius: 20px;
                padding: 22px;
                min-height: 210px;
                background: linear-gradient(135deg, #1E3F07 0%, #102402 52%, #1B3B05 100%);
                border: 1px solid rgba(159, 232, 112, 0.32);
                color: #F3F7EF;
                box-shadow: 0 18px 36px rgba(17, 26, 20, 0.22);
                display: flex;
                flex-direction: column;
                justify-content: space-between;
                transform-style: preserve-3d;
                transition: transform 0.18s ease-out, box-shadow 0.2s ease;
            }
            .metal-card::after {
                content: "";
                position: absolute;
                inset: -40%;
                background: linear-gradient(115deg, transparent 38%, rgba(159, 232, 112, 0.16) 50%, transparent 62%);
                transform: translateX(-35%);
                transition: transform 0.55s ease;
                pointer-events: none;
            }
            .metal-card:hover::after { transform: translateX(35%); }
            .metal-card-top { display: flex; justify-content: space-between; align-items: center; }
            .metal-card-number {
                font-size: 17px;
                font-weight: 600;
                letter-spacing: 2.2px;
                color: #FFFFFF;
                margin: 14px 0 10px;
            }
            .card-toggle-btn {
                background: rgba(255, 255, 255, 0.12);
                color: #9FE870;
                border: 1px solid rgba(159, 232, 112, 0.3);
                border-radius: 999px;
                padding: 4px 10px;
                font-size: 11.5px;
                font-weight: 600;
                cursor: pointer;
                font-family: inherit;
            }

            /* KPI & Typography */
            .kpi-label { font-size: 11.5px; font-weight: 600; color: var(--text-muted); text-transform: uppercase; letter-spacing: 0.7px; }
            .kpi-value { font-size: 24px; font-weight: 700; margin-top: 6px; letter-spacing: -0.4px; color: var(--text-primary); }
            .kpi-sub { font-size: 12px; color: var(--text-secondary); margin-top: 4px; }
            .card-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 14px; gap: 10px; flex-wrap: wrap; }
            .card-title { font-size: 15.5px; font-weight: 700; letter-spacing: -0.2px; color: var(--text-primary); }

            /* Tables & Ledger */
            .table-wrap { overflow-x: auto; }
            table { width: 100%; border-collapse: collapse; font-size: 13.5px; }
            th {
                text-align: left;
                padding: 10px 12px;
                font-size: 11px;
                font-weight: 700;
                text-transform: uppercase;
                letter-spacing: 0.7px;
                color: var(--text-muted);
                border-bottom: 1px solid var(--border);
                white-space: nowrap;
            }
            td {
                padding: 12px;
                border-bottom: 1px solid var(--border);
                color: var(--text-secondary);
                vertical-align: middle;
                transition: background-color 0.12s ease;
            }
            tbody tr:hover td { background: var(--bg-subtle); }
            .amt-right { text-align: right; font-weight: 600; color: var(--text-primary); }
            .amt-credit { color: var(--credit); }
            .amt-debit { color: var(--debit); }
            .dir-chip {
                display: inline-flex;
                align-items: center;
                gap: 5px;
                padding: 3px 9px;
                border-radius: 999px;
                font-size: 11px;
                font-weight: 700;
            }
            .dir-in { background: var(--credit-bg); color: var(--credit); }
            .dir-out { background: var(--debit-bg); color: var(--debit); }

            /* Badges & Pills */
            .badge {
                display: inline-flex;
                align-items: center;
                padding: 3px 9px;
                border-radius: 999px;
                font-size: 11px;
                font-weight: 700;
                letter-spacing: 0.3px;
            }
            .badge-active, .badge-approved, .badge-completed, .badge-verified { background: var(--credit-bg); color: var(--credit); }
            .badge-frozen, .badge-rejected, .badge-failed { background: var(--debit-bg); color: var(--debit); }
            .badge-pending, .badge-scheduled { background: var(--amber-bg); color: var(--amber); }
            .badge-info { background: var(--bg-subtle); color: var(--text-primary); border: 1px solid var(--border); }

            .pill-tabs { display: inline-flex; gap: 4px; background: var(--bg-subtle); padding: 4px; border-radius: 999px; }
            .pill-tab {
                border: none;
                background: transparent;
                color: var(--text-secondary);
                font-family: inherit;
                font-size: 12px;
                font-weight: 600;
                padding: 5px 12px;
                border-radius: 999px;
                cursor: pointer;
            }
            .pill-tab.active { background: var(--bg-surface); color: var(--text-primary); box-shadow: 0 1px 3px rgba(0,0,0,0.08); }

            /* Buttons & Forms */
            .btn {
                display: inline-flex;
                align-items: center;
                justify-content: center;
                gap: 6px;
                padding: 10px 16px;
                border-radius: 999px;
                border: 1px solid transparent;
                font-family: inherit;
                font-size: 13.5px;
                font-weight: 600;
                cursor: pointer;
                transition: all 0.15s ease;
                text-decoration: none;
            }
            .btn:hover { text-decoration: none; transform: translateY(-1px); }
            .btn-primary { background: var(--pine); color: var(--btn-primary-ink); }
            .btn-primary:hover { background: var(--pine-hover); }
            .btn-secondary { background: var(--bg-subtle); color: var(--text-primary); border-color: var(--border-strong); }
            .btn-success { background: var(--credit-bg); color: var(--credit); border-color: rgba(21, 128, 61, 0.25); }
            .btn-danger { background: var(--debit-bg); color: var(--debit); border-color: rgba(220, 38, 38, 0.25); }
            .btn-sm { padding: 6px 12px; font-size: 12px; }

            .form-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(220px, 1fr)); gap: 14px; }
            .form-group { display: flex; flex-direction: column; gap: 6px; margin-bottom: 12px; }
            label { font-size: 12.5px; font-weight: 600; color: var(--text-secondary); }
            input, select, textarea {
                width: 100%;
                padding: 10px 13px;
                border-radius: 12px;
                border: 1px solid var(--border-strong);
                background: var(--bg-input);
                color: var(--text-primary);
                font-family: inherit;
                font-size: 14px;
                outline: none;
                transition: border-color 0.15s ease, box-shadow 0.15s ease;
            }
            input:focus, select:focus, textarea:focus {
                border-color: var(--pine);
                box-shadow: 0 0 0 3px var(--lime-soft);
            }
            .filter-bar { display: flex; gap: 10px; align-items: center; flex-wrap: wrap; margin-bottom: 16px; }
            .filter-bar input, .filter-bar select { width: auto; min-width: 185px; }
            .pagination { display: flex; align-items: center; justify-content: space-between; margin-top: 16px; }

            /* Alerts & Slide-In Receipt Toast */
            .alert {
                padding: 13px 16px;
                border-radius: 14px;
                font-size: 14px;
                font-weight: 500;
                display: flex;
                align-items: center;
                justify-content: space-between;
            }
            .alert-success { background: var(--credit-bg); border: 1px solid rgba(21, 128, 61, 0.25); color: var(--credit); }
            .alert-error { background: var(--debit-bg); border: 1px solid rgba(220, 38, 38, 0.25); color: var(--debit); }

            .receipt-toast-stack {
                position: fixed;
                top: 18px;
                right: 18px;
                z-index: 80;
                display: flex;
                flex-direction: column;
                gap: 10px;
                max-width: 360px;
                pointer-events: none;
            }
            .receipt-toast {
                pointer-events: auto;
                background: var(--bg-surface);
                border: 1px solid var(--border-strong);
                border-radius: 16px;
                padding: 14px 16px;
                box-shadow: var(--shadow-float);
                animation: slideInRight 0.28s cubic-bezier(0.16, 1, 0.3, 1);
                overflow: hidden;
                position: relative;
            }
            .receipt-toast-bar {
                position: absolute;
                left: 0;
                bottom: 0;
                height: 3px;
                width: 100%;
                background: #9FE870;
                animation: toastDrain 4.5s linear forwards;
            }
            .receipt-toast.error .receipt-toast-bar { background: var(--debit); }
            @keyframes slideInRight { from { opacity: 0; transform: translateX(24px); } to { opacity: 1; transform: translateX(0); } }
            @keyframes toastDrain { from { width: 100%; } to { width: 0%; } }

            /* Modal */
            .modal-backdrop {
                display: none;
                position: fixed;
                inset: 0;
                background: rgba(11, 18, 14, 0.58);
                backdrop-filter: blur(4px);
                z-index: 60;
                align-items: center;
                justify-content: center;
                padding: 20px;
            }
            .modal-backdrop.open { display: flex; }
            .modal-card {
                background: var(--bg-surface);
                border: 1px solid var(--border);
                border-radius: 22px;
                padding: 24px;
                width: 100%;
                max-width: 460px;
                box-shadow: var(--shadow-float);
            }

            /* Asymmetric Floating Bento Login Showcase */
            .login-canvas {
                min-height: 100vh;
                padding: 28px 20px;
                display: flex;
                flex-direction: column;
                align-items: center;
                justify-content: center;
                background:
                    radial-gradient(circle at 18% 18%, rgba(159, 232, 112, 0.22), transparent 42%),
                    radial-gradient(circle at 84% 78%, rgba(22, 51, 0, 0.08), transparent 45%),
                    var(--bg-canvas);
            }
            .login-topbar {
                width: 100%;
                max-width: 1080px;
                display: flex;
                align-items: center;
                justify-content: space-between;
                margin-bottom: 22px;
            }
            .login-bento {
                width: 100%;
                max-width: 1080px;
                display: grid;
                grid-template-columns: 1.05fr 0.95fr;
                gap: 20px;
                align-items: stretch;
            }
            @media (max-width: 900px) { .login-bento { grid-template-columns: 1fr; } }
            .login-card {
                background: var(--bg-surface);
                border: 1px solid var(--border);
                border-radius: 24px;
                padding: 34px;
                box-shadow: var(--shadow-float);
                display: flex;
                flex-direction: column;
                justify-content: center;
            }
            .showcase-stack {
                display: flex;
                flex-direction: column;
                gap: 16px;
                justify-content: space-between;
            }
            .mini-bento-pair {
                display: grid;
                grid-template-columns: 1fr 1fr;
                gap: 14px;
            }
            .pw-wrap { position: relative; }
            .pw-eye-btn {
                position: absolute;
                right: 10px;
                top: 50%;
                transform: translateY(-50%);
                border: none;
                background: transparent;
                color: var(--text-muted);
                cursor: pointer;
                padding: 4px;
                display: flex;
                align-items: center;
            }
            .pw-eye-btn:hover { color: var(--text-primary); }
            .demo-chips { display: flex; flex-wrap: wrap; gap: 8px; margin-top: 10px; }
            .demo-chip {
                display: inline-flex;
                align-items: center;
                gap: 6px;
                padding: 7px 13px;
                border-radius: 999px;
                background: var(--bg-subtle);
                border: 1px solid var(--border-strong);
                color: var(--text-primary);
                font-family: inherit;
                font-size: 12.5px;
                font-weight: 600;
                cursor: pointer;
                transition: all 0.15s ease;
            }
            .demo-chip:hover { background: var(--lime-soft); border-color: #163300; }
            .spinner {
                display: none;
                width: 14px;
                height: 14px;
                border: 2px solid rgba(255,255,255,0.4);
                border-top-color: currentColor;
                border-radius: 50%;
                animation: spin 0.7s linear infinite;
            }
            .btn-loading .spinner { display: inline-block; }
            @keyframes spin { to { transform: rotate(360deg); } }
            """;

    public static String loginPage(String error) {
        String errorHtml = (error != null && !error.isBlank())
                ? "<div class=\"alert alert-error\" style=\"margin-bottom:16px;\" data-testid=\"login-error\">" + esc(error) + "</div>"
                : "";
        return render("""
                <!DOCTYPE html>
                <html lang="en">
                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                    {{FONT_HEAD}}
                    <title>Sign In | NeoBank</title>
                    <style>{{CSS}}</style>
                </head>
                <body>
                <div class="login-canvas">
                    <div class="login-topbar">
                        <div style="display:flex;align-items:center;gap:10px;">
                            <div class="brand-mark">NB</div>
                            <div>
                                <div class="brand-title">NeoBank</div>
                                <div class="brand-sub">Core Treasury &amp; Retail Suite</div>
                            </div>
                        </div>
                        <button type="button" class="theme-toggle" id="themeToggleBtn" data-testid="theme-toggle-btn" onclick="toggleTheme()">
                            <span id="themeIcon">◐</span> <span id="themeLabel">Dark</span>
                        </button>
                    </div>

                    <div class="login-bento">
                        <div class="login-card">
                            <div style="margin-bottom:22px;">
                                <span class="badge badge-active" style="margin-bottom:10px;">INR Core Ledger · v2.0</span>
                                <h1 style="font-size:28px;font-weight:800;letter-spacing:-0.6px;margin-bottom:6px;">
                                    Sign in to NeoBank
                                </h1>
                                <p style="color:var(--text-secondary);font-size:14px;">
                                    Real-time treasury operations, row-locked transfers, and loan underwriting.
                                </p>
                            </div>

                            {{ERROR_HTML}}

                            <form method="post" action="/login" autocomplete="off" data-testid="login-form"
                                  onsubmit="document.getElementById('loginSubmitBtn').classList.add('btn-loading')">
                                <div class="form-group">
                                    <label for="email">Work or Personal Email</label>
                                    <input id="email" name="email" type="email" required autocomplete="off"
                                           placeholder="name@neobank.test" data-testid="email-input">
                                </div>
                                <div class="form-group">
                                    <label for="password">Password</label>
                                    <div class="pw-wrap">
                                        <input id="password" name="password" type="password" required autocomplete="off"
                                               placeholder="Enter password" data-testid="password-input" style="padding-right:40px;">
                                        <button type="button" class="pw-eye-btn" aria-label="Show or hide password" onclick="togglePassword()">
                                            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                                <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/>
                                                <circle cx="12" cy="12" r="3"/>
                                            </svg>
                                        </button>
                                    </div>
                                </div>
                                <button type="submit" id="loginSubmitBtn" class="btn btn-primary"
                                        style="width:100%;margin-top:8px;padding:12px 18px;" data-testid="login-submit">
                                    <span class="spinner"></span>
                                    <span>Continue to Workspace</span>
                                </button>
                            </form>

                            <div style="margin-top:22px;padding-top:16px;border-top:1px solid var(--border);">
                                <div style="font-size:12px;font-weight:600;color:var(--text-muted);">Quick-Fill Demo Accounts</div>
                                <div class="demo-chips">
                                    <button type="button" class="demo-chip" data-testid="demo-admin-btn"
                                            onclick="fillCreds('admin@neobank.test','Bank@123')">
                                        ● Admin Demo · Omkar Pendharkar
                                    </button>
                                    <button type="button" class="demo-chip" data-testid="demo-customer-btn"
                                            onclick="fillCreds('atharva.kulkarni@neobank.test','Customer@123')">
                                        ● Customer Demo · Atharva Kulkarni
                                    </button>
                                </div>
                            </div>
                        </div>

                        <div class="showcase-stack">
                            <div class="bento-card" style="padding:24px;">
                                <div class="card-header" style="margin-bottom:14px;">
                                    <span class="card-title">Brushed Metal Virtual Card</span>
                                    <span class="badge badge-info">INR Platinum</span>
                                </div>
                                <div class="metal-card-wrap">
                                    <div class="metal-card" id="showcaseCard">
                                        <div class="metal-card-top">
                                            <svg width="36" height="26" viewBox="0 0 36 26" aria-hidden="true">
                                                <rect x="1" y="1" width="34" height="24" rx="5" fill="#D9C27A" stroke="#9FE870" stroke-width="1"/>
                                                <line x1="12" y1="1" x2="12" y2="25" stroke="#8C7635" stroke-width="1"/>
                                                <line x1="24" y1="1" x2="24" y2="25" stroke="#8C7635" stroke-width="1"/>
                                                <line x1="1" y1="13" x2="35" y2="13" stroke="#8C7635" stroke-width="1"/>
                                            </svg>
                                            <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="#9FE870" stroke-width="2" aria-hidden="true">
                                                <path d="M5 12.55a11 11 0 0 1 0-1.1"/>
                                                <path d="M9 15a7 7 0 0 1 0-6"/>
                                                <path d="M13 17.5a11 11 0 0 1 0-11"/>
                                            </svg>
                                        </div>
                                        <div>
                                            <div class="mono metal-card-number">4532 •••• •••• 1001</div>
                                            <div style="display:flex;justify-content:space-between;align-items:flex-end;">
                                                <div>
                                                    <div style="font-size:10px;opacity:0.7;letter-spacing:0.8px;">CARDHOLDER</div>
                                                    <div style="font-size:14px;font-weight:600;">NEOBANK TREASURY</div>
                                                </div>
                                                <div style="text-align:right;">
                                                    <div style="font-size:10px;opacity:0.7;">VALID THRU</div>
                                                    <div class="mono" style="font-size:13px;">12/29</div>
                                                </div>
                                            </div>
                                        </div>
                                    </div>
                                </div>
                            </div>

                            <div class="mini-bento-pair">
                                <div class="bento-card">
                                    <div class="kpi-label">Settlement Rail</div>
                                    <div style="font-size:20px;font-weight:700;margin-top:6px;">Instant NEFT / IMPS</div>
                                    <div class="kpi-sub">Zero-fee internal ₹ transfers with daily limit controls</div>
                                </div>
                                <div class="bento-card">
                                    <div class="kpi-label">Ledger Integrity</div>
                                    <div style="font-size:20px;font-weight:700;margin-top:6px;">ACID SQL Verified</div>
                                    <div class="kpi-sub">Ordered FOR UPDATE locks &amp; immutable audit logs</div>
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
                    function togglePassword() {
                        var pw = document.getElementById('password');
                        pw.type = pw.type === 'password' ? 'text' : 'password';
                    }
                    """ + THEME_JS + """
                    (function() {
                        var card = document.getElementById('showcaseCard');
                        if (!card) return;
                        card.addEventListener('mousemove', function(e) {
                            var r = card.getBoundingClientRect();
                            var x = (e.clientX - r.left) / r.width - 0.5;
                            var y = (e.clientY - r.top) / r.height - 0.5;
                            card.style.transform = 'rotateY(' + (x * 10) + 'deg) rotateX(' + (-y * 10) + 'deg)';
                        });
                        card.addEventListener('mouseleave', function() {
                            card.style.transform = 'rotateY(0deg) rotateX(0deg)';
                        });
                    })();
                </script>
                </body>
                </html>
                """, Map.of(
                "FONT_HEAD", FONT_HEAD_TAGS,
                "CSS", SHARED_CSS,
                "ERROR_HTML", errorHtml
        ));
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
                    .append("<td class=\"mono amt-right\">").append(money(a.balance())).append("</td>")
                    .append("<td>").append(statusBadge(a.status())).append("</td>")
                    .append("</tr>");
        }
        if (accounts.isEmpty()) {
            acctRows.append("<tr><td colspan=\"5\" style=\"text-align:center;\">No accounts found.</td></tr>");
        }

        // Compute real cashflow metrics & SVG polyline coordinates from actual DB transactions
        String primaryAcct = user.linkedAccountNumber() != null ? user.linkedAccountNumber() : "ACC1001";
        BigDecimal totalCredits = BigDecimal.ZERO;
        BigDecimal totalDebits = BigDecimal.ZERO;
        List<TransactionRecord> chrono = new ArrayList<>(recentTx);
        Collections.reverse(chrono);

        List<BigDecimal> creditSeries = new ArrayList<>();
        List<BigDecimal> debitSeries = new ArrayList<>();
        for (TransactionRecord tx : chrono) {
            boolean isCredit = isIncomingCredit(user, primaryAcct, tx);
            if (isCredit) {
                totalCredits = totalCredits.add(tx.amount());
                creditSeries.add(tx.amount());
                debitSeries.add(BigDecimal.ZERO);
            } else {
                totalDebits = totalDebits.add(tx.amount());
                creditSeries.add(BigDecimal.ZERO);
                debitSeries.add(tx.amount());
            }
        }
        BigDecimal netCashflow = totalCredits.subtract(totalDebits);
        String cashflowSvg = buildCashflowSvg(creditSeries, debitSeries);

        StringBuilder txRows = new StringBuilder();
        int displayLimit = Math.min(8, recentTx.size());
        for (int i = 0; i < displayLimit; i++) {
            TransactionRecord tx = recentTx.get(i);
            boolean isCredit = isIncomingCredit(user, primaryAcct, tx);
            String flowType = isCredit ? "credit" : "debit";
            String arrowBadge = isCredit
                    ? "<span class=\"dir-chip dir-in\">↘ Credit</span>"
                    : "<span class=\"dir-chip dir-out\">↗ Debit</span>";
            String amtCls = isCredit ? "amt-credit" : "amt-debit";
            String sign = isCredit ? "+" : "-";

            txRows.append("<tr class=\"ledger-row\" data-flow=\"").append(flowType).append("\">")
                    .append("<td>").append(arrowBadge).append("</td>")
                    .append("<td><div style=\"font-weight:600;color:var(--text-primary);\">").append(esc(tx.description())).append("</div>")
                    .append("<div style=\"font-size:11.5px;color:var(--text-muted);\">").append(esc(tx.txType())).append("</div></td>")
                    .append("<td class=\"mono\" style=\"font-size:12px;\">").append(esc(tx.txReference())).append("</td>")
                    .append("<td>").append(statusBadge(tx.status())).append("</td>")
                    .append("<td class=\"mono amt-right ").append(amtCls).append("\">").append(sign).append(money(tx.amount())).append("</td>")
                    .append("</tr>");
        }
        if (recentTx.isEmpty()) {
            txRows.append("<tr><td colspan=\"5\" style=\"text-align:center;\">No recent transactions recorded.</td></tr>");
        }

        String acctLabel = user.linkedAccountNumber() != null ? user.linkedAccountNumber() : "TREASURY-HQ";
        String last4 = acctLabel.length() >= 4 ? acctLabel.substring(acctLabel.length() - 4) : "1001";
        String maskedCard = "4532 •••• •••• " + last4;
        String revealedCard = "4532 8910 3412 " + last4;

        String body = render("""
                {{ALERTS}}
                <div style="display:flex;align-items:center;justify-content:space-between;flex-wrap:wrap;gap:12px;">
                    <div>
                        <h1 style="font-size:24px;font-weight:800;letter-spacing:-0.5px;" data-testid="dashboard-heading">{{HEADING}}</h1>
                        <p style="font-size:13.5px;color:var(--text-secondary);">
                            {{SUBTITLE}}
                        </p>
                    </div>
                </div>

                <div class="bento-hero-row">
                    <div class="hero-pine-card">
                        <div>
                            <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;flex-wrap:wrap;">
                                <span class="hero-eyebrow">Available Liquidity (INR)</span>
                                <button type="button" class="acct-copy-pill mono" onclick="copyAcct('{{ACCT_LABEL}}')">
                                    <span>{{ACCT_LABEL}}</span>
                                    <span style="opacity:0.75;">Copy</span>
                                </button>
                            </div>
                            <div class="hero-balance mono" id="heroBalanceValue" data-final="{{TOTAL_LIQ}}" data-target="{{TOTAL_LIQ_NUM}}" data-testid="kpi-total-liquidity">{{TOTAL_LIQ}}</div>
                            <div style="font-size:12.5px;color:rgba(244,247,241,0.75);margin-top:6px;">
                                Across {{TOTAL_ACCTS}} ledger account(s) · Approved Loan Book {{LOAN_BOOK}}
                            </div>
                        </div>
                        <div class="hero-actions">
                            <a href="/transfer" class="pill-lime" data-testid="quick-transfer-link">↗ Transfer</a>
                            <a href="/loans" class="pill-glass" data-testid="quick-loans-link">Loans &amp; EMI</a>
                            <a href="/transactions" class="pill-glass">Statements</a>
                        </div>
                    </div>

                    <div class="bento-card" style="padding:18px;display:flex;flex-direction:column;justify-content:space-between;">
                        <div class="card-header" style="margin-bottom:10px;">
                            <span class="card-title">Virtual Treasury Card</span>
                            <button type="button" class="card-toggle-btn" id="cardMaskBtn" onclick="toggleCardMask()">Reveal</button>
                        </div>
                        <div class="metal-card-wrap">
                            <div class="metal-card" id="dashMetalCard" style="min-height:172px;padding:18px;">
                                <div class="metal-card-top">
                                    <svg width="32" height="22" viewBox="0 0 36 26" aria-hidden="true">
                                        <rect x="1" y="1" width="34" height="24" rx="5" fill="#D9C27A" stroke="#9FE870" stroke-width="1"/>
                                        <line x1="12" y1="1" x2="12" y2="25" stroke="#8C7635" stroke-width="1"/>
                                        <line x1="24" y1="1" x2="24" y2="25" stroke="#8C7635" stroke-width="1"/>
                                        <line x1="1" y1="13" x2="35" y2="13" stroke="#8C7635" stroke-width="1"/>
                                    </svg>
                                    <span style="font-size:11px;font-weight:700;color:#9FE870;letter-spacing:0.8px;">NEOBANK INR</span>
                                </div>
                                <div>
                                    <div class="mono metal-card-number" id="cardNumberDisplay" style="font-size:15px;margin:10px 0 8px;">{{MASKED_CARD}}</div>
                                    <div style="display:flex;justify-content:space-between;font-size:12px;">
                                        <span style="font-weight:600;">{{FULL_NAME_UPPER}}</span>
                                        <span class="mono" style="opacity:0.8;">CVV •••</span>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>

                    <div class="bento-card" style="display:flex;flex-direction:column;justify-content:space-between;">
                        <div class="card-header" style="margin-bottom:8px;">
                            <div>
                                <div class="card-title">Cashflow Analytics</div>
                                <div style="font-size:12px;color:var(--text-muted);">Real ledger credits vs debits</div>
                            </div>
                            <span class="badge {{NET_BADGE_CLS}}">Net {{NET_CASHFLOW}}</span>
                        </div>
                        {{CASHFLOW_SVG}}
                        <div style="display:flex;justify-content:space-between;font-size:12px;color:var(--text-secondary);margin-top:8px;">
                            <span class="amt-credit">↘ Credits: <strong class="mono">{{TOTAL_CREDITS}}</strong></span>
                            <span class="amt-debit">↗ Debits: <strong class="mono">{{TOTAL_DEBITS}}</strong></span>
                        </div>
                    </div>
                </div>

                <div class="kpi-strip">
                    <div class="bento-card">
                        <div class="kpi-label">Active vs Frozen</div>
                        <div class="kpi-value mono" data-testid="kpi-active-accounts">{{ACTIVE_FROZEN}}</div>
                        <div class="kpi-sub">Active / Compliance Frozen</div>
                    </div>
                    <div class="bento-card">
                        <div class="kpi-label">Pending Loans</div>
                        <div class="kpi-value mono" style="color:var(--amber);" data-testid="kpi-pending-loans">{{PENDING_LOANS}}</div>
                        <div class="kpi-sub">Underwriting Queue</div>
                    </div>
                    <div class="bento-card">
                        <div class="kpi-label">Ledger Volume (INR)</div>
                        <div class="kpi-value mono" data-testid="kpi-tx-volume">{{TX_VOL}}</div>
                        <div class="kpi-sub">{{TX_CNT}} recorded ledger entries</div>
                    </div>
                    <div class="bento-card">
                        <div class="kpi-label">Liquidity Mix</div>
                        <canvas id="liquidityCanvas" width="240" height="72" style="width:100%;max-height:72px;margin-top:4px;" data-testid="liquidity-chart"></canvas>
                        <div style="display:flex;justify-content:space-between;font-size:11px;color:var(--text-muted);margin-top:4px;">
                            <span>Sav {{SAVINGS_LIQ}}</span>
                            <span>Cur {{CURRENT_LIQ}}</span>
                            <span>Sal {{SALARY_LIQ}}</span>
                        </div>
                    </div>
                </div>

                <div class="grid-2">
                    <div class="bento-card">
                        <div class="card-header">
                            <span class="card-title">Recent Ledger Activity</span>
                            <div style="display:flex;gap:8px;align-items:center;flex-wrap:wrap;">
                                <div class="pill-tabs">
                                    <button type="button" class="pill-tab active" onclick="filterDashLedger('all', this)">All</button>
                                    <button type="button" class="pill-tab" onclick="filterDashLedger('credit', this)">Credits</button>
                                    <button type="button" class="pill-tab" onclick="filterDashLedger('debit', this)">Debits</button>
                                </div>
                                <a href="/transactions" class="btn btn-secondary btn-sm">Full Ledger</a>
                            </div>
                        </div>
                        <div class="table-wrap" data-testid="recent-activity-list">
                            <table>
                                <thead>
                                    <tr><th>Flow</th><th>Details</th><th>Reference</th><th>Status</th><th style="text-align:right;">Amount (INR)</th></tr>
                                </thead>
                                <tbody>{{TX_ROWS}}</tbody>
                            </table>
                        </div>
                    </div>

                    <div class="bento-card">
                        <div class="card-header">
                            <span class="card-title">Accounts Overview</span>
                            <a href="/accounts" class="btn btn-secondary btn-sm">Manage Accounts</a>
                        </div>
                        <div class="table-wrap">
                            <table data-testid="accounts-overview-table">
                                <thead>
                                    <tr><th>Account #</th><th>Holder</th><th>Type</th><th style="text-align:right;">Balance (INR)</th><th>Status</th></tr>
                                </thead>
                                <tbody>{{ACCT_ROWS}}</tbody>
                            </table>
                        </div>
                    </div>
                </div>

                <script>
                    var cardMasked = true;
                    function toggleCardMask() {
                        cardMasked = !cardMasked;
                        document.getElementById('cardNumberDisplay').textContent = cardMasked ? '{{MASKED_CARD}}' : '{{REVEALED_CARD}}';
                        document.getElementById('cardMaskBtn').textContent = cardMasked ? 'Reveal' : 'Mask';
                    }
                    function copyAcct(acct) {
                        if (navigator.clipboard && navigator.clipboard.writeText) {
                            navigator.clipboard.writeText(acct).catch(function(){});
                        }
                        showReceiptToast('Account number ' + acct + ' copied to clipboard', true);
                    }
                    function filterDashLedger(flow, btn) {
                        document.querySelectorAll('.pill-tab').forEach(function(b) { b.classList.remove('active'); });
                        btn.classList.add('active');
                        document.querySelectorAll('.ledger-row').forEach(function(row) {
                            row.style.display = (flow === 'all' || row.dataset.flow === flow) ? '' : 'none';
                        });
                    }
                    (function() {
                        var balEl = document.getElementById('heroBalanceValue');
                        if (balEl) {
                            var target = parseFloat(balEl.dataset.target || '0');
                            var finalStr = balEl.dataset.final || '₹0.00';
                            if (target > 0) {
                                var startVal = target * 0.78;
                                var t0 = performance.now();
                                var dur = 320;
                                function step(now) {
                                    var p = Math.min(1, (now - t0) / dur);
                                    var eased = 1 - Math.pow(1 - p, 3);
                                    var val = startVal + (target - startVal) * eased;
                                    if (p < 1) {
                                        balEl.textContent = '₹' + val.toLocaleString('en-IN', {minimumFractionDigits:2, maximumFractionDigits:2});
                                        requestAnimationFrame(step);
                                    } else {
                                        balEl.textContent = finalStr;
                                    }
                                }
                                requestAnimationFrame(step);
                            }
                        }
                        var mCard = document.getElementById('dashMetalCard');
                        if (mCard) {
                            mCard.addEventListener('mousemove', function(e) {
                                var r = mCard.getBoundingClientRect();
                                var x = (e.clientX - r.left) / r.width - 0.5;
                                var y = (e.clientY - r.top) / r.height - 0.5;
                                mCard.style.transform = 'rotateY(' + (x * 8) + 'deg) rotateX(' + (-y * 8) + 'deg)';
                            });
                            mCard.addEventListener('mouseleave', function() {
                                mCard.style.transform = 'rotateY(0deg) rotateX(0deg)';
                            });
                        }
                        var c = document.getElementById('liquidityCanvas');
                        if (!c) return;
                        var ctx = c.getContext('2d');
                        var values = [{{SAVINGS_NUM}}, {{CURRENT_NUM}}, {{SALARY_NUM}}];
                        var colors = ['#163300', '#9FE870', '#15803D'];
                        var total = values.reduce(function(a, b) { return a + b; }, 0) || 1;
                        ctx.clearRect(0, 0, c.width, c.height);
                        var x = 0;
                        values.forEach(function(v, i) {
                            var w = Math.max(8, Math.round((v / total) * (c.width - 8)));
                            ctx.fillStyle = colors[i];
                            ctx.fillRect(x, 22, w, 26);
                            x += w + 3;
                        });
                    })();
                </script>
                """, Map.ofEntries(
                Map.entry("ALERTS", alertsBanner(success, error, null, null)),
                Map.entry("HEADING", user.isAdmin() ? "Executive Treasury &amp; Risk Command" : "Personal Wealth &amp; Account Overview"),
                Map.entry("SUBTITLE", "Signed in as " + esc(user.fullName()) + " · " + esc(user.city()) + " Desk"),
                Map.entry("ACCT_LABEL", esc(acctLabel)),
                Map.entry("TOTAL_LIQ", money(stats.totalLiquidity())),
                Map.entry("TOTAL_LIQ_NUM", stats.totalLiquidity().toPlainString()),
                Map.entry("TOTAL_ACCTS", String.valueOf(stats.totalAccounts())),
                Map.entry("LOAN_BOOK", money(stats.totalLoanBook())),
                Map.entry("MASKED_CARD", maskedCard),
                Map.entry("REVEALED_CARD", revealedCard),
                Map.entry("FULL_NAME_UPPER", esc(user.fullName().toUpperCase())),
                Map.entry("CASHFLOW_SVG", cashflowSvg),
                Map.entry("NET_BADGE_CLS", netCashflow.signum() >= 0 ? "badge-active" : "badge-frozen"),
                Map.entry("NET_CASHFLOW", (netCashflow.signum() >= 0 ? "+" : "") + money(netCashflow)),
                Map.entry("TOTAL_CREDITS", money(totalCredits)),
                Map.entry("TOTAL_DEBITS", money(totalDebits)),
                Map.entry("ACTIVE_FROZEN", stats.activeAccounts() + " / " + stats.frozenAccounts()),
                Map.entry("PENDING_LOANS", String.valueOf(stats.pendingLoans())),
                Map.entry("TX_VOL", money(stats.txVolume30d())),
                Map.entry("TX_CNT", String.valueOf(stats.txCount30d())),
                Map.entry("SAVINGS_LIQ", money(stats.savingsLiquidity())),
                Map.entry("CURRENT_LIQ", money(stats.currentLiquidity())),
                Map.entry("SALARY_LIQ", money(stats.salaryLiquidity())),
                Map.entry("SAVINGS_NUM", stats.savingsLiquidity().toPlainString()),
                Map.entry("CURRENT_NUM", stats.currentLiquidity().toPlainString()),
                Map.entry("SALARY_NUM", stats.salaryLiquidity().toPlainString()),
                Map.entry("TX_ROWS", txRows.toString()),
                Map.entry("ACCT_ROWS", acctRows.toString())
        ));
        return layout(user, "Dashboard", "/dashboard", pendingLoansBadge, body, success, error);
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
                    .append("<td class=\"mono\" style=\"font-weight:600;color:var(--text-primary);\">").append(esc(a.accountNumber())).append("</td>")
                    .append("<td><div style=\"color:var(--text-primary);font-weight:600;\">").append(esc(a.customerName())).append("</div>")
                    .append("<div style=\"font-size:12px;color:var(--text-muted);\">").append(esc(a.customerEmail())).append("</div></td>")
                    .append("<td><span class=\"badge badge-info\">").append(esc(a.accountType())).append("</span></td>")
                    .append("<td class=\"mono amt-right\">").append(money(a.balance())).append("</td>")
                    .append("<td class=\"mono amt-right\">").append(money(a.dailyLimit())).append("</td>")
                    .append("<td data-testid=\"account-status-").append(esc(a.accountNumber())).append("\">")
                    .append(statusBadge(a.status()))
                    .append(a.freezeReason() != null && !a.freezeReason().isBlank()
                            ? "<div style=\"font-size:11px;color:var(--debit);margin-top:4px;\">" + esc(a.freezeReason()) + "</div>"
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
                <div class="bento-card">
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
                                    <th>Account #</th><th>Customer</th><th>Type</th>
                                    <th style="text-align:right;">Balance (INR)</th>
                                    <th style="text-align:right;">Daily Limit (INR)</th>
                                    <th>Status</th>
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
                        <h3 style="font-size:18px;font-weight:700;margin-bottom:6px;" id="modalHeading">Confirm Account Status Change</h3>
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
        return layout(user, "Accounts Directory", "/accounts", pendingLoansBadge, body, success, error);
    }

    public static String createAccountPage(User user, int pendingLoansBadge, String success, String error) {
        String body = render("""
                {{ALERTS}}
                <div class="bento-card" style="max-width:820px;">
                    <div class="card-header">
                        <div>
                            <span class="card-title">Customer Onboarding &amp; Account Opening</span>
                            <div style="font-size:12.5px;color:var(--text-muted);">Creates KYC-verified customer profile and INR core account atomically</div>
                        </div>
                        <span class="badge badge-info">ACID Onboarding</span>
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
                                <label>City</label>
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
        return layout(user, "Customer Onboarding", "/create-account", pendingLoansBadge, body, success, error);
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
                    <div class="bento-card">
                        <div class="card-header"><span class="card-title">Saved Beneficiaries</span></div>
                        <div class="table-wrap">
                            <table data-testid="beneficiaries-table">
                                <thead>
                                    <tr><th>Beneficiary</th><th>Account #</th><th>Bank</th><th>IFSC</th><th>Status</th><th>Actions</th></tr>
                                </thead>
                                <tbody>{{ROWS}}</tbody>
                            </table>
                        </div>
                    </div>
                    <div class="bento-card">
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
                                <input type="text" name="nickname" placeholder="Vendor / Family" data-testid="ben-nickname-input">
                            </div>
                            <button type="submit" class="btn btn-primary" style="width:100%;" data-testid="ben-add-submit">Save Beneficiary</button>
                        </form>
                    </div>
                </div>
                """, Map.of("ALERTS", alertsBanner(success, error, null, null), "ROWS", rows.toString()));
        return layout(user, "Beneficiaries", "/beneficiaries", pendingLoansBadge, body, success, error);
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
                    <div class="bento-card">
                        <div class="card-header">
                            <span class="card-title">Instant &amp; Scheduled Fund Transfer</span>
                            <span class="badge badge-active">Zero-Fee INR Rail</span>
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
                    <div class="bento-card">
                        <div class="card-header"><span class="card-title">Pre-Flight Limit &amp; Fee Preview (INR)</span></div>
                        <div data-testid="transfer-limit-preview" style="display:flex;flex-direction:column;gap:14px;">
                            <div style="display:flex;justify-content:space-between;padding-bottom:10px;border-bottom:1px solid var(--border);">
                                <span style="color:var(--text-secondary);">Available Balance</span>
                                <span class="mono" style="font-weight:700;" id="previewBalance">--</span>
                            </div>
                            <div style="display:flex;justify-content:space-between;padding-bottom:10px;border-bottom:1px solid var(--border);">
                                <span style="color:var(--text-secondary);">Daily Transfer Cap</span>
                                <span class="mono" style="font-weight:700;" id="previewLimit">--</span>
                            </div>
                            <div style="display:flex;justify-content:space-between;padding-bottom:10px;border-bottom:1px solid var(--border);">
                                <span style="color:var(--text-secondary);">Live Transfer Amount</span>
                                <span class="mono" style="font-weight:700;color:var(--credit);" id="previewLiveAmt">₹0.00</span>
                            </div>
                            <div style="display:flex;justify-content:space-between;padding-bottom:10px;border-bottom:1px solid var(--border);">
                                <span style="color:var(--text-secondary);">Platform Wire Fee</span>
                                <span class="mono" style="color:var(--credit);font-weight:700;">₹0.00 (INR)</span>
                            </div>
                            <div style="display:flex;justify-content:space-between;align-items:center;">
                                <span style="color:var(--text-secondary);">Settlement Rail</span>
                                <span class="badge badge-active">Atomic Row-Locked NEFT/IMPS</span>
                            </div>
                        </div>
                    </div>
                </div>
                <script>
                    function pickBeneficiary() {
                        var val = document.getElementById('benPicker').value;
                        if (val) document.getElementById('toAccountInput').value = val;
                    }
                    function updatePreview() {
                        var sel = document.getElementById('fromAccountSelect');
                        if (!sel || !sel.selectedOptions.length) return;
                        var opt = sel.selectedOptions[0];
                        document.getElementById('previewBalance').textContent = '₹' + Number(opt.dataset.balance || 0).toLocaleString('en-IN', {minimumFractionDigits:2, maximumFractionDigits:2});
                        document.getElementById('previewLimit').textContent = '₹' + Number(opt.dataset.limit || 0).toLocaleString('en-IN', {minimumFractionDigits:2, maximumFractionDigits:2});
                        var amtVal = parseFloat(document.getElementById('amountInput').value);
                        document.getElementById('previewLiveAmt').textContent = isNaN(amtVal) ? '₹0.00' : '₹' + amtVal.toLocaleString('en-IN', {minimumFractionDigits:2, maximumFractionDigits:2});
                    }
                    updatePreview();
                </script>
                """, Map.of(
                "ALERTS", alertsBanner(success, error, "transfer-success", "transfer-error"),
                "FROM_OPTS", fromOptions.toString(),
                "BEN_OPTS", benOptions.toString()
        ));
        return layout(user, "Fund Transfer", "/transfer", pendingLoansBadge, body, success, error);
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
                    .append("<td class=\"mono\" style=\"font-weight:600;color:var(--text-primary);\">").append(esc(l.loanNumber())).append("</td>")
                    .append("<td><span class=\"badge badge-info\">").append(esc(l.loanType())).append("</span></td>")
                    .append("<td class=\"mono\">").append(esc(l.targetAccountNumber())).append("</td>")
                    .append("<td class=\"mono amt-right\">").append(money(l.principalAmount())).append("</td>")
                    .append("<td class=\"mono\">").append(l.annualInterestRate()).append("% / ").append(l.tenureMonths()).append("m</td>")
                    .append("<td class=\"mono amt-right\">").append(money(l.monthlyEmi())).append("</td>")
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
                    <div class="bento-card">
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
                        <div style="margin-top:8px;padding:16px;border-radius:14px;background:#163300;color:#F4F7F1;display:flex;justify-content:space-between;align-items:center;">
                            <span style="font-size:13.5px;opacity:0.85;">Estimated Monthly EMI (INR)</span>
                            <span class="mono" style="font-size:24px;font-weight:700;color:#9FE870;" id="calcResult" data-testid="emi-calc-result">₹800.82</span>
                        </div>
                    </div>

                    <div class="bento-card">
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

                <div class="bento-card">
                    <div class="card-header"><span class="card-title">Loan Origination &amp; Underwriting Queue (INR)</span></div>
                    <div class="table-wrap">
                        <table data-testid="loans-table">
                            <thead>
                                <tr>
                                    <th>Loan #</th><th>Product</th><th>Disbursal Acct</th>
                                    <th style="text-align:right;">Principal (INR)</th>
                                    <th>Rate / Tenure</th><th style="text-align:right;">Monthly EMI (INR)</th><th>Status</th>{{UNDERWRITING_TH}}
                                </tr>
                            </thead>
                            <tbody>{{ROWS}}</tbody>
                        </table>
                    </div>
                </div>
                <script>
                    function recalcEmi() {
                        var p = parseFloat(document.getElementById('calcPrincipal').value) || 0;
                        var annual = parseFloat(document.getElementById('calcRate').value) || 0;
                        var n = parseInt(document.getElementById('calcTenure').value, 10) || 1;
                        var emi = 0;
                        if (annual <= 0) {
                            emi = p / n;
                        } else {
                            var r = annual / 1200;
                            var f = Math.pow(1 + r, n);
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
        return layout(user, "Loans & Underwriting", "/loans", pendingLoansBadge, body, success, error);
    }

    public static String transactionsPage(User user, PagedResult<TransactionRecord> paged, String accountFilter,
                                          String typeFilter, String query, int pendingLoansBadge) {
        String primaryAcct = user.linkedAccountNumber() != null ? user.linkedAccountNumber() : "ACC1001";
        StringBuilder rows = new StringBuilder();
        for (TransactionRecord tx : paged.items()) {
            boolean isCredit = isIncomingCredit(user, primaryAcct, tx);
            String flowType = isCredit ? "credit" : "debit";
            String arrow = isCredit
                    ? "<span class=\"dir-chip dir-in\">↘ Credit</span>"
                    : "<span class=\"dir-chip dir-out\">↗ Debit</span>";

            rows.append("<tr class=\"tx-ledger-row\" data-flow=\"").append(flowType).append("\" data-testid=\"tx-row-").append(esc(tx.txReference())).append("\">")
                    .append("<td class=\"mono\" style=\"font-weight:600;color:var(--text-primary);\">").append(esc(tx.txReference())).append("</td>")
                    .append("<td>").append(arrow).append(" <span class=\"badge badge-info\">").append(esc(tx.txType())).append("</span></td>")
                    .append("<td class=\"mono\">").append(esc(tx.fromAccountNumber() == null ? "-" : tx.fromAccountNumber())).append("</td>")
                    .append("<td class=\"mono\">").append(esc(tx.toAccountNumber() == null ? "-" : tx.toAccountNumber())).append("</td>")
                    .append("<td class=\"mono amt-right ").append(isCredit ? "amt-credit" : "amt-debit").append("\">").append(money(tx.amount())).append("</td>")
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
                <div class="bento-card">
                    <div class="card-header">
                        <span class="card-title">Transaction Ledger &amp; Statements</span>
                        <div style="display:flex;gap:8px;align-items:center;flex-wrap:wrap;">
                            <div class="pill-tabs">
                                <button type="button" class="pill-tab active" onclick="filterTxLedger('all', this)">All</button>
                                <button type="button" class="pill-tab" onclick="filterTxLedger('credit', this)">Credits</button>
                                <button type="button" class="pill-tab" onclick="filterTxLedger('debit', this)">Debits</button>
                            </div>
                            <a href="/transactions/export.csv?{{FILTER_QS}}" class="btn btn-success btn-sm" data-testid="export-csv-btn">
                                Download CSV Statement
                            </a>
                        </div>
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
                                <tr><th>Reference</th><th>Flow &amp; Type</th><th>From</th><th>To</th><th style="text-align:right;">Amount (INR)</th><th>Status</th><th>Description</th><th>Initiated By</th></tr>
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
                <script>
                    function filterTxLedger(flow, btn) {
                        document.querySelectorAll('.pill-tab').forEach(function(b) { b.classList.remove('active'); });
                        btn.classList.add('active');
                        document.querySelectorAll('.tx-ledger-row').forEach(function(row) {
                            row.style.display = (flow === 'all' || row.dataset.flow === flow) ? '' : 'none';
                        });
                    }
                </script>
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
        return layout(user, "Transaction Ledger", "/transactions", pendingLoansBadge, body, null, null);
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
                    .append("<td class=\"mono\" style=\"font-size:12px;\">").append(log.createdAt() == null ? "" : esc(log.createdAt().toString())).append("</td>")
                    .append("</tr>");
        }
        if (paged.items().isEmpty()) {
            rows.append("<tr><td colspan=\"7\" style=\"text-align:center;\">No audit events matched your filter.</td></tr>");
        }

        String body = render("""
                <div class="bento-card">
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
        return layout(user, "Security Audit Logs", "/audit-logs", pendingLoansBadge, body, null, null);
    }

    public static String profilePage(User user, int pendingLoansBadge, String success, String error) {
        String body = render("""
                {{ALERTS}}
                <div class="bento-card" style="max-width:700px;">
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
        return layout(user, "Profile & Security", "/profile", pendingLoansBadge, body, success, error);
    }

    public static String accessDeniedPage(User user, String requiredRole, String attemptedPath, int pendingLoansBadge) {
        String body = render("""
                <div class="bento-card" style="max-width:680px;border-color:rgba(220,38,38,0.4);" data-testid="access-denied-banner">
                    <div style="display:flex;align-items:center;gap:12px;margin-bottom:12px;">
                        <span class="badge badge-frozen">HTTP 403 FORBIDDEN</span>
                        <h2 style="font-size:20px;font-weight:700;color:var(--debit);">Role-Based Access Control (RBAC) Enforcement</h2>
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
        return layout(user, "Access Denied", attemptedPath, pendingLoansBadge, body, null, null);
    }

    private static String layout(User user, String pageTitle, String activePath, int pendingLoansBadge,
                                 String bodyHtml, String flashSuccess, String flashError) {
        String roleClass = user.isAdmin() ? "role-admin" : "role-customer";
        String adminSection = user.isAdmin()
                ? "<div class=\"nav-group-label\">Administration</div>"
                + navLink("/create-account", "New Onboarding", activePath, null, "nav-create-account", iconUserPlus())
                + navLink("/audit-logs", "Audit Logs", activePath, null, "nav-audit-logs", iconShield())
                : "";

        String coreLinks = navLink("/dashboard", "Dashboard", activePath, null, "nav-dashboard", iconGrid())
                + navLink("/accounts", "Accounts", activePath, null, "nav-accounts", iconWallet())
                + navLink("/transfer", "Fund Transfer", activePath, null, "nav-transfer", iconSend())
                + navLink("/beneficiaries", "Beneficiaries", activePath, null, "nav-beneficiaries", iconUsers())
                + navLink("/loans", "Loans & EMI", activePath, pendingLoansBadge > 0 ? String.valueOf(pendingLoansBadge) : null, "nav-loans", iconPercent())
                + navLink("/transactions", "Transactions", activePath, null, "nav-transactions", iconList())
                + adminSection
                + "<div class=\"nav-group-label\">Preferences</div>"
                + navLink("/profile", "Profile & 2FA", activePath, null, "nav-profile", iconSettings());

        String initialToastScript = "";
        if (flashSuccess != null && !flashSuccess.isBlank()) {
            initialToastScript = "showReceiptToast('" + escJs(flashSuccess) + "', true);";
        } else if (flashError != null && !flashError.isBlank()) {
            initialToastScript = "showReceiptToast('" + escJs(flashError) + "', false);";
        }

        return render("""
                <!DOCTYPE html>
                <html lang="en">
                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                    {{FONT_HEAD}}
                    <title>{{PAGE_TITLE}} | NeoBank</title>
                    <style>{{CSS}}</style>
                </head>
                <body>
                <div class="receipt-toast-stack" id="receiptToastStack"></div>
                <div class="app-shell">
                    <aside class="rail" data-testid="sidebar-nav">
                        <div>
                            <div class="brand">
                                <div class="brand-mark">NB</div>
                                <div>
                                    <div class="brand-title">NeoBank</div>
                                    <div class="brand-sub">INR Treasury v2.0</div>
                                </div>
                            </div>
                            <div class="nav-group-label">Core Banking</div>
                            <div class="rail-nav-list">{{NAV_LINKS}}</div>
                        </div>
                        <div class="rail-footer">
                            <div class="rail-user-chip">
                                <div class="avatar-circle">{{INITIALS}}</div>
                                <div style="min-width:0;">
                                    <div style="font-size:13px;font-weight:600;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">{{FULL_NAME}}</div>
                                    <div style="font-size:11px;color:var(--text-muted);">{{ROLE}}</div>
                                </div>
                            </div>
                            <button type="button" class="theme-toggle" id="themeToggleBtn" data-testid="theme-toggle-btn" onclick="toggleTheme()">
                                <span id="themeIcon">◐</span> <span id="themeLabel">Dark</span>
                            </button>
                            <a href="/logout" class="btn btn-secondary btn-sm" style="width:100%;" data-testid="logout-btn">Logout</a>
                        </div>
                    </aside>
                    <div class="main-area">
                        <header class="top-header" data-testid="top-header">
                            <div class="header-title">{{PAGE_TITLE}}</div>
                            <div class="header-right">
                                <span style="font-size:13px;font-weight:500;color:var(--text-secondary);">{{FULL_NAME}}</span>
                                <span class="role-pill {{ROLE_CLASS}}" data-testid="user-role-badge">{{ROLE}}</span>
                            </div>
                        </header>
                        <main class="content">
                            {{BODY}}
                        </main>
                    </div>
                </div>
                <script>
                    function showReceiptToast(msg, ok) {
                        var stack = document.getElementById('receiptToastStack');
                        if (!stack || !msg) return;
                        var el = document.createElement('div');
                        el.className = 'receipt-toast' + (ok ? '' : ' error');
                        el.innerHTML = '<div style="font-size:11px;font-weight:700;text-transform:uppercase;letter-spacing:0.6px;color:var(--text-muted);margin-bottom:3px;">' + (ok ? 'Digital Receipt' : 'Notice') + '</div>'
                            + '<div style="font-size:13px;font-weight:600;color:var(--text-primary);"></div>'
                            + '<div class="receipt-toast-bar"></div>';
                        el.children[1].textContent = msg;
                        stack.appendChild(el);
                        setTimeout(function() { if (el.parentNode) el.parentNode.removeChild(el); }, 4600);
                    }
                    """ + THEME_JS + "\n" + initialToastScript + """
                </script>
                </body>
                </html>
                """, Map.ofEntries(
                Map.entry("FONT_HEAD", FONT_HEAD_TAGS),
                Map.entry("PAGE_TITLE", esc(pageTitle)),
                Map.entry("CSS", SHARED_CSS),
                Map.entry("NAV_LINKS", coreLinks),
                Map.entry("INITIALS", initials(user.fullName())),
                Map.entry("FULL_NAME", esc(user.fullName())),
                Map.entry("ROLE_CLASS", roleClass),
                Map.entry("ROLE", esc(user.role())),
                Map.entry("BODY", bodyHtml)
        ));
    }

    private static final String THEME_JS = """
            function applyThemeLabel() {
                var cur = document.documentElement.getAttribute('data-theme') || 'light';
                var lbl = document.getElementById('themeLabel');
                var ico = document.getElementById('themeIcon');
                if (lbl) lbl.textContent = cur === 'dark' ? 'Light' : 'Dark';
                if (ico) ico.textContent = cur === 'dark' ? '☀' : '◐';
            }
            function toggleTheme() {
                var cur = document.documentElement.getAttribute('data-theme') || 'light';
                var next = cur === 'dark' ? 'light' : 'dark';
                document.documentElement.setAttribute('data-theme', next);
                try { localStorage.setItem('neobank_theme', next); } catch (e) {}
                applyThemeLabel();
            }
            applyThemeLabel();
            """;

    private static String buildCashflowSvg(List<BigDecimal> credits, List<BigDecimal> debits) {
        if (credits.isEmpty()) {
            return """
                    <svg viewBox="0 0 360 115" style="width:100%;height:115px;" data-testid="cashflow-chart" role="img" aria-label="Cashflow Sparkline">
                        <line x1="10" y1="95" x2="350" y2="95" stroke="#9FE870" stroke-width="2" stroke-dasharray="4"/>
                        <text x="180" y="60" text-anchor="middle" fill="#6C7A70" font-size="12">No transactions yet</text>
                    </svg>
                    """;
        }

        double maxVal = 1.0;
        for (int i = 0; i < credits.size(); i++) {
            maxVal = Math.max(maxVal, credits.get(i).doubleValue());
            maxVal = Math.max(maxVal, debits.get(i).doubleValue());
        }

        int n = credits.size();
        StringBuilder creditPts = new StringBuilder();
        StringBuilder debitPts = new StringBuilder();
        StringBuilder areaPts = new StringBuilder("12,102 ");
        for (int i = 0; i < n; i++) {
            double x = n == 1 ? 180.0 : 12.0 + (336.0 * i) / (n - 1);
            double cy = 98.0 - (credits.get(i).doubleValue() / maxVal) * 78.0;
            double dy = 98.0 - (debits.get(i).doubleValue() / maxVal) * 78.0;
            String cxStr = String.format(java.util.Locale.US, "%.1f,%.1f", x, cy);
            String dxStr = String.format(java.util.Locale.US, "%.1f,%.1f", x, dy);
            creditPts.append(cxStr).append(" ");
            debitPts.append(dxStr).append(" ");
            areaPts.append(cxStr).append(" ");
        }
        areaPts.append("348,102");

        return """
                <svg viewBox="0 0 360 115" style="width:100%;height:115px;" data-testid="cashflow-chart" role="img" aria-label="Cashflow Sparkline">
                    <defs>
                        <linearGradient id="cashArea" x1="0" y1="0" x2="0" y2="1">
                            <stop offset="0%" stop-color="#9FE870" stop-opacity="0.45"/>
                            <stop offset="100%" stop-color="#9FE870" stop-opacity="0.02"/>
                        </linearGradient>
                    </defs>
                    <line x1="12" y1="22" x2="348" y2="22" stroke="var(--border)" stroke-dasharray="3"/>
                    <line x1="12" y1="60" x2="348" y2="60" stroke="var(--border)" stroke-dasharray="3"/>
                    <line x1="12" y1="102" x2="348" y2="102" stroke="var(--border)"/>
                    <polygon points=\"""" + areaPts + """
                    " fill="url(#cashArea)"/>
                    <polyline fill="none" stroke="#15803D" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round" points=\"""" + creditPts + """
                    "/>
                    <polyline fill="none" stroke="#DC2626" stroke-width="2" stroke-dasharray="4,3" stroke-linecap="round" points=\"""" + debitPts + """
                    "/>
                </svg>
                """;
    }

    private static boolean isIncomingCredit(User user, String primaryAcct, TransactionRecord tx) {
        String type = tx.txType() == null ? "" : tx.txType().toUpperCase();
        if ("DEPOSIT".equals(type) || "LOAN_DISBURSAL".equals(type)) {
            return true;
        }
        if ("WITHDRAWAL".equals(type)) {
            return false;
        }
        if (!user.isAdmin()) {
            return primaryAcct.equalsIgnoreCase(tx.toAccountNumber());
        }
        return tx.fromAccountNumber() == null;
    }

    private static String render(String template, Map<String, String> vars) {
        String out = template;
        for (Map.Entry<String, String> e : vars.entrySet()) {
            out = out.replace("{{" + e.getKey() + "}}", e.getValue() == null ? "" : e.getValue());
        }
        return out;
    }

    private static String navLink(String href, String label, String activePath, String badge, String testId, String iconSvg) {
        String activeCls = href.equals(activePath) ? " active" : "";
        String badgeHtml = badge == null ? "" : "<span class=\"nav-badge\">" + esc(badge) + "</span>";
        return "<a href=\"" + href + "\" class=\"nav-link" + activeCls + "\" data-testid=\"" + testId + "\">"
                + "<span class=\"nav-left\">" + iconSvg + "<span>" + label + "</span></span>" + badgeHtml + "</a>";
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

    private static String initials(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            return "NB";
        }
        String[] parts = fullName.trim().split("\\s+");
        if (parts.length == 1) {
            return esc(parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase());
        }
        return esc((parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase());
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

    private static String iconGrid() {
        return "<svg class=\"nav-icon\" viewBox=\"0 0 24 24\" fill=\"none\" stroke=\"currentColor\" stroke-width=\"2\"><rect x=\"3\" y=\"3\" width=\"7\" height=\"7\" rx=\"1.5\"/><rect x=\"14\" y=\"3\" width=\"7\" height=\"7\" rx=\"1.5\"/><rect x=\"3\" y=\"14\" width=\"7\" height=\"7\" rx=\"1.5\"/><rect x=\"14\" y=\"14\" width=\"7\" height=\"7\" rx=\"1.5\"/></svg>";
    }

    private static String iconWallet() {
        return "<svg class=\"nav-icon\" viewBox=\"0 0 24 24\" fill=\"none\" stroke=\"currentColor\" stroke-width=\"2\"><rect x=\"2\" y=\"5\" width=\"20\" height=\"14\" rx=\"2\"/><path d=\"M16 12h4\"/></svg>";
    }

    private static String iconSend() {
        return "<svg class=\"nav-icon\" viewBox=\"0 0 24 24\" fill=\"none\" stroke=\"currentColor\" stroke-width=\"2\"><path d=\"M22 2L11 13\"/><path d=\"M22 2l-7 20-4-9-9-4 20-7z\"/></svg>";
    }

    private static String iconUsers() {
        return "<svg class=\"nav-icon\" viewBox=\"0 0 24 24\" fill=\"none\" stroke=\"currentColor\" stroke-width=\"2\"><path d=\"M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2\"/><circle cx=\"9\" cy=\"7\" r=\"4\"/><path d=\"M23 21v-2a4 4 0 0 0-3-3.87\"/></svg>";
    }

    private static String iconPercent() {
        return "<svg class=\"nav-icon\" viewBox=\"0 0 24 24\" fill=\"none\" stroke=\"currentColor\" stroke-width=\"2\"><line x1=\"19\" y1=\"5\" x2=\"5\" y2=\"19\"/><circle cx=\"6.5\" cy=\"6.5\" r=\"2.5\"/><circle cx=\"17.5\" cy=\"17.5\" r=\"2.5\"/></svg>";
    }

    private static String iconList() {
        return "<svg class=\"nav-icon\" viewBox=\"0 0 24 24\" fill=\"none\" stroke=\"currentColor\" stroke-width=\"2\"><line x1=\"8\" y1=\"6\" x2=\"21\" y2=\"6\"/><line x1=\"8\" y1=\"12\" x2=\"21\" y2=\"12\"/><line x1=\"8\" y1=\"18\" x2=\"21\" y2=\"18\"/><circle cx=\"3\" cy=\"6\" r=\"1\"/><circle cx=\"3\" cy=\"12\" r=\"1\"/><circle cx=\"3\" cy=\"18\" r=\"1\"/></svg>";
    }

    private static String iconUserPlus() {
        return "<svg class=\"nav-icon\" viewBox=\"0 0 24 24\" fill=\"none\" stroke=\"currentColor\" stroke-width=\"2\"><path d=\"M16 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2\"/><circle cx=\"8.5\" cy=\"7\" r=\"4\"/><line x1=\"20\" y1=\"8\" x2=\"20\" y2=\"14\"/><line x1=\"23\" y1=\"11\" x2=\"17\" y2=\"11\"/></svg>";
    }

    private static String iconShield() {
        return "<svg class=\"nav-icon\" viewBox=\"0 0 24 24\" fill=\"none\" stroke=\"currentColor\" stroke-width=\"2\"><path d=\"M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z\"/></svg>";
    }

    private static String iconSettings() {
        return "<svg class=\"nav-icon\" viewBox=\"0 0 24 24\" fill=\"none\" stroke=\"currentColor\" stroke-width=\"2\"><circle cx=\"12\" cy=\"12\" r=\"3\"/><path d=\"M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 1 1-2.83 2.83l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 0 1-4 0v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 1 1-2.83-2.83l.06-.06a1.65 1.65 0 0 0 .33-1.82 1.65 1.65 0 0 0-1.51-1H3a2 2 0 0 1 0-4h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 1 1 2.83-2.83l.06.06a1.65 1.65 0 0 0 1.82.33H9a1.65 1.65 0 0 0 1-1.51V3a2 2 0 0 1 4 0v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 1 1 2.83 2.83l-.06.06a1.65 1.65 0 0 0-.33 1.82V9a1.65 1.65 0 0 0 1.51 1H21a2 2 0 0 1 0 4h-.09a1.65 1.65 0 0 0-1.51 1z\"/></svg>";
    }
}
