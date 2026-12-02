# Banking QA Automation Suite (`com.banking.qa`)

[![Java 21](https://img.shields.io/badge/Java-21-orange?logo=openjdk)](https://openjdk.org/projects/jdk/21/)
[![Selenium 4.25+](https://img.shields.io/badge/Selenium-4.25+-43B02A?logo=selenium)](https://www.selenium.dev/)
[![TestNG 7.10+](https://img.shields.io/badge/TestNG-7.10+-red)](https://testng.org/)
[![MySQL 8](https://img.shields.io/badge/MySQL-8.0-4479A1?logo=mysql&logoColor=white)](https://www.mysql.com/)
[![Allure Report](https://img.shields.io/badge/Allure-2.29+-FF5722)](https://allurereport.org/)
[![Gemini AI](https://img.shields.io/badge/Gemini_AI-BVA_Test_Data-4285F4?logo=google)](https://ai.google.dev/)

An enterprise-grade, deterministic **Java 21 + Maven + Selenium 4 + TestNG + MySQL 8 + Allure + Gemini AI** full-stack QA automation framework engineered around an embedded, transaction-safe NeoBank web application.

> **Live Allure Report (GitHub Pages):** https://Krushna212002.github.io/banking-qa-automation-suite/

---

## Architecture Diagram

```mermaid
flowchart TB
    subgraph CI["CI/CD & Build"]
        GHA["GitHub Actions (MySQL 8 + Java 21 + Chrome)"]
        MVN["Maven Surefire (testng.xml / smoke-suite.xml)"]
    end

    subgraph Tests["Test Layer (TestNG + Allure)"]
        LST["LoginSecurityTest"]
        ACT["AccountCreationTest"]
        FTE["FundTransferE2ETest"]
        NBT["NegativeBoundaryTransferTest"]
    end

    subgraph Framework["Automation Framework (com.banking.qa)"]
        BASE["BaseTest + DriverFactory (ThreadLocal WebDriver)"]
        POM["Fluent Page Objects (BasePage -> Login / Dashboard / CreateAccount / Transfer / Transactions)"]
        UTIL["ConfigReader + DatabaseHelper + TestListener + RetryAnalyzer"]
        AI["GeminiTestDataGenerator (Java 21 HttpClient + Jackson + Cache + Fallback)"]
    end

    subgraph SUT["Embedded NeoBank Application (com.banking.qa.app)"]
        HTTP["BankingPortalServer (HttpServer :8085 + Session Cookie Auth)"]
        SVC["BankingService (Atomic JDBC Transactions + Row Locking)"]
        DB[("MySQL 8 (banking_qa: users, customers, accounts, transactions)")]
    end

    GHA --> MVN --> Tests
    Tests --> BASE & POM & UTIL & AI
    POM -->|Selenium 4 WebDriver| HTTP
    UTIL -->|PreparedStatement Verification| DB
    HTTP --> SVC --> DB
```

---

## Key Design Patterns & Engineering Highlights

| Pattern / Practice | Implementation |
| :--- | :--- |
| **Fluent Page Object Model** | `BasePage` + `LoginPage`, `DashboardPage`, `CreateAccountPage`, `TransferPage`, `TransactionsPage` with `data-testid` / CSS / XPath locators and fluent page transitions. |
| **Zero `Thread.sleep` Synchronization** | Deterministic `WebDriverWait` and `FluentWait` wrappers annotated with Allure `@Step`. |
| **Thread-Safe Parallel Execution** | `DriverFactory` uses `ThreadLocal<WebDriver>` supporting Chrome & Edge (`-Dbrowser=chrome\|edge`, `-Dheadless=true\|false`) under `parallel="classes" thread-count="2"`. |
| **Atomic Database SUT & Verification** | `BankingService` uses `setAutoCommit(false)` + ordered `SELECT ... FOR UPDATE` row locking; `DatabaseHelper` verifies persistence via `SELECT ... WHERE`, `INNER JOIN`, `GROUP BY`, and row counts, attaching SQL evidence to Allure. |
| **Config Priority Hierarchy** | `ConfigReader` resolves `System Property > Environment Variable > config.properties` with zero hardcoded credentials. |
| **Flake Resilience & Diagnostics** | `RetryAnalyzer` (`maxRetryCount=1`) + `RetryAnnotationTransformer` (`IAnnotationTransformer`), plus `TestListener` (`ITestListener`) capturing full-page screenshots, URLs, and Log4j2 logs on failure. |
| **AI-Assisted BVA Data Generation** | `GeminiTestDataGenerator` calls Gemini REST API via Java 21 `HttpClient` + Jackson (`GEMINI_API_KEY`, configurable `gemini.model`), validates schema strictly, caches per suite run, and falls back deterministically when offline or rate-limited. |

---

## Embedded Application Seed Data (`banking_qa`)

On `@BeforeSuite`, `DatabaseInitializer.resetAndSeedData()` recreates/truncates tables (`users`, `customers`, `accounts`, `transactions`) and seeds deterministic records:
- **Portal Login:** `admin@neobank.test` / `Bank@123`
- **Accounts:**
  - `ACC1001` — `ACTIVE`, Balance `50000.00`, Daily Limit `25000.00`
  - `ACC1002` — `ACTIVE`, Balance `15000.00`, Daily Limit `25000.00`
  - `ACC1003` — `FROZEN`, Balance `25000.00`, Daily Limit `10000.00`
  - `ACC2001` — `ACTIVE`, Balance `50000.00` (isolated E2E transfer sender)
  - `ACC2002` — `ACTIVE`, Balance `15000.00` (isolated E2E transfer receiver)

---

## Prerequisites (Windows 11 / Local Development)

- **Java 21** (JDK 21+)
- **Apache Maven 3.9+**
- **MySQL 8.0** running on `localhost:3306`
- **Chrome** or **Microsoft Edge** (driver binaries resolved automatically via Selenium Manager)

Set environment variables in PowerShell before running:

```powershell
$env:DB_PASSWORD = "your_mysql_root_password"
# Optional: enable live Gemini BVA payload generation
$env:GEMINI_API_KEY = "your_gemini_api_key"
$env:GEMINI_MODEL = "gemini-3.8-flash"
```

---

## Local & CI Execution Commands

### 1. Run Full Regression Suite (`testng.xml`)
```powershell
mvn clean test
```

### 2. Run Fast Smoke Suite (`smoke-suite.xml`)
> **PowerShell Note:** Quote `-D` flags containing dots or hyphens (e.g. `"-DsuiteXmlFile=smoke-suite.xml"`).
```powershell
mvn clean test "-DsuiteXmlFile=smoke-suite.xml"
```

### 3. Filter by TestNG Groups / Browser / Headless Mode
```powershell
# Run smoke group on headless Chrome
mvn clean test "-Dgroups=smoke" "-Dbrowser=chrome" "-Dheadless=true"

# Run negative & BVA suite on Microsoft Edge
mvn clean test "-Dgroups=negative" "-Dbrowser=edge" "-Dheadless=false"
```

### 4. Generate & View Interactive Allure Report Locally
```powershell
allure serve target/allure-results
```

---

## GitHub Actions CI/CD

Workflow file: [`.github/workflows/ci.yml`](.github/workflows/ci.yml)

1. Configure repository secret `GEMINI_API_KEY` (optional; deterministic fallback engages automatically if unset).
2. Enable **GitHub Pages** (`Deploy from a branch` -> `gh-pages` / `(root)`) in repository **Settings -> Pages**.
3. Trigger automatically on push/PR to `main`, or manually via **Actions -> Banking QA Automation CI -> Run workflow** (`regression` or `smoke`).
