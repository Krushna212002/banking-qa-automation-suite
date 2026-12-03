# NeoBank Core Banking Portal & Enterprise QA Automation Suite

[![NeoBank QA Automation CI](https://github.com/Krushna212002/banking-qa-automation-suite/actions/workflows/ci.yml/badge.svg)](https://github.com/Krushna212002/banking-qa-automation-suite/actions/workflows/ci.yml)

An enterprise-grade **NeoBank Core Banking Web Portal** and **End-to-End QA Automation Suite** built from scratch with **Java 21**, **MySQL 8**, **Selenium 4.25.0**, **TestNG 7.10.2**, **Allure 2.29.0**, **Jackson 2.17.2**, and **Log4j2 2.23.1**.

Live Allure Report: **https://Krushna212002.github.io/banking-qa-automation-suite/**

---

## Architecture Overview

| Layer | Key Components | Responsibilities |
| :--- | :--- | :--- |
| **Database & Schema** | `DatabaseConnectionFactory`, `DatabaseInitializer` | MySQL 8 normalized schema (`users`, `customers`, `accounts`, `transactions`, `beneficiaries`, `loans`, `audit_logs`) with deterministic enterprise seed data. |
| **Core Banking Backend** | `BankingService`, `BankingModels`, `PasswordUtil` | Atomic JDBC transactions (`setAutoCommit(false)`, deadlock-free ordered `SELECT ... FOR UPDATE`, `commit`/`rollback`), EMI calculation, CSV export, RBAC enforcement. |
| **Embedded Web Portal** | `BankingPortalServer`, `HtmlTemplates` | Java 21 virtual-thread `HttpServer` on port `8085`, `NEO_SESSION` cookie auth, HTTP `403` RBAC protection, 2026 Bento Grid + Floating Rail UI (`Outfit` &amp; `IBM Plex Mono`), Warm Porcelain Light / Obsidian Dark theme toggle, interactive 3D metallic card, real-transaction SVG cashflow analytics, and slide-in digital receipt toasts. |
| **QA Automation Framework** | `DriverFactory`, Fluent Page Objects, `DatabaseHelper`, `GeminiTestDataGenerator`, `RetryAnalyzer`, `TestListener` | `ThreadLocal<WebDriver>` Chrome/Edge support, explicit `WebDriverWait` only (`0` `Thread.sleep` calls), MySQL `INNER JOIN`/`GROUP BY` verification with Allure SQL attachments, Gemini `gemini-3.8-flash` BVA test generation with deterministic fallback. |

---

## Dual-Role Demo Credentials

| Role | Persona &amp; City | Email | Password | Linked Account | Access Scope |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Bank Admin** | `Omkar Pendharkar` (Nashik, `+91-8263859253`) | `admin@neobank.test` | `Bank@123` | All Accounts (INR) | Full treasury access, customer onboarding, Freeze/Unfreeze modal, loan underwriting, `/audit-logs` |
| **Retail Customer** | `Atharva Kulkarni` (Pune) | `atharva.kulkarni@neobank.test` | `Customer@123` | `ACC1001` | Personal dashboard (₹ / INR), transfers, beneficiaries, loan applications, CSV statement export, `/profile` (blocked with HTTP `403` on Admin routes) |

---

## Portal Modules (9 Complete Routes)

1. `/login` — Asymmetric Floating Bento Showcase authentication with 3D-tilt brushed-metal virtual card, password visibility toggle, and one-click `Admin Demo` / `Customer Demo` quick-fill chips.
2. `/dashboard` — Bento Grid executive/personal command center featuring a Deep Forest Pine primary balance tile with one-click copy, interactive Mask/Reveal metallic virtual card, real-transaction SVG Cashflow Sparkline, liquidity mix telemetry, and filterable ledger (`All` / `Credits` / `Debits`).
3. `/accounts` — Server-side search (`?q=`), status filter (`ALL`/`ACTIVE`/`FROZEN`), pagination, and Admin **Freeze / Unfreeze** confirmation modal (`[data-testid="confirm-status-modal"]`).
4. `/create-account` — Customer onboarding & account opening (`SAVINGS` / `CURRENT` / `SALARY`) with duplicate-email and negative-deposit validation.
5. `/beneficiaries` — Add, verify, and delete saved payees with Indian bank IFSC codes linked directly to fund transfers.
6. `/transfer` — Quick beneficiary picker, live INR (`₹`) limit/fee preview, and instant or scheduled atomic fund transfers.
7. `/loans` — Live JavaScript reducing-balance **EMI Calculator (INR)**, loan application form (`PERSONAL` / `HOME` / `AUTO`), and Admin approval/rejection underwriting table.
8. `/transactions` — Multi-filter INR transaction ledger and **CSV Statement Download** (`/transactions/export.csv` -> `neobank-statement.csv` with `Amount (INR)`).
9. `/audit-logs` (Admin only) & `/profile` (All users) — Immutable security audit trail and profile/2FA toggle preferences.

---

## Automated Test Suites

| Test Class | Scope |
| :--- | :--- |
| `LoginSecurityTest` | Admin demo-fill login, chart visibility, Customer login/logout session invalidation, invalid password rejection |
| `AccountCreationTest` | Customer onboarding, MySQL `INNER JOIN` & `GROUP BY` checks, duplicate email & negative deposit rejection |
| `FundTransferE2ETest` | Atomic transfer debit/credit verification in MySQL `accounts` & `transactions` |
| `NegativeBoundaryTransferTest` | Gemini AI (`gemini-3.8-flash`) + deterministic BVA negative transfer suite (zero, negative, >2 decimals, self-transfer, frozen target, daily limit, insufficient balance) |
| `RoleBasedAccessControlTest` | Customer HTTP `403` block on `/audit-logs` + Admin Freeze/Unfreeze modal verified in `accounts` & `audit_logs` |
| `LoanApprovalE2ETest` | Customer loan application -> Admin approval -> MySQL `loans.status='APPROVED'`, account balance credit & `LOAN_DISBURSAL` row |
| `BeneficiaryAndStatementTest` | Add beneficiary -> Transfer (INR) -> Filter ledger -> Download `target/downloads/neobank-statement.csv` -> Exact row-by-row match against MySQL |

---

## Local Setup & Run Commands

### 1. Set Required Environment Variables
```powershell
$env:DB_PASSWORD="your_mysql_root_password"
# Optional: enable Gemini AI boundary-value payload generation
$env:GEMINI_API_KEY="your_gemini_api_key"
```

### 2. Launch the Standalone Banking Portal (Interactive Mode)
```powershell
mvn compile exec:java
```
Open `http://localhost:8085` in your browser. Press `Ctrl+C` to stop cleanly.

### 3. Run the QA Automation Suite
```powershell
# Full regression suite (parallel=classes, thread-count=2)
mvn test -Dheadless=true -DsuiteXmlFile=testng.xml

# Smoke suite only
mvn test -Dheadless=true -DsuiteXmlFile=smoke-suite.xml

# Headed Edge run
mvn test -Dheadless=false -Dbrowser=edge -DsuiteXmlFile=testng.xml
```

### 4. Generate Allure Report Locally
```powershell
allure serve target/allure-results
```
