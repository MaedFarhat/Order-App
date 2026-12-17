
# Student testing implementation (JUnit + Mockito + UI Testing)

This version intentionally implements **Unit Testing (JUnit 5 + Mockito)** and
**UI Testing (Java Playwright)** only. API Testing and GitHub Actions have not
been implemented, as requested.

## Before running

- Install JDK 25 and Maven.
- Replace `REPLACE_WITH_YOUR_STUDENT_ID` in:
  - `backend/src/test/java/com/example/order/OrderServiceTest.java`
  - `e2e/src/test/java/ui/OrderAppUITest.java`

## 1. Run Unit Tests

Open a terminal in `backend/`:

```bash
mvn clean test
```

The tests use a Mockito mock for `PaymentGateway`; they do not perform real
payments and do not require the web application to be running.

## 2. Start the application for UI tests

In a separate terminal, from `backend/`:

```bash
mvn spring-boot:run
```

Keep this terminal running. The application is available at:

`http://localhost:8080`

## 3. Install the Playwright Chromium browser

Open a new terminal in `e2e/`:

```bash
mvn -q -DskipTests dependency:resolve
mvn -q exec:java -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.args="install chromium"
```

If the second command is not supported by your Maven setup, use the Playwright
CLI installation instructions from the official Java documentation.

## 4. Run UI Tests

With the backend still running, open a terminal in `e2e/`:

```bash
mvn clean test
```

The two UI tests are:
1. Valid order: the result contains `PAID` and total `108`.
2. Invalid quantity (zero): the page displays the rejection message.

## Implemented business-rule corrections

The original project contained two defects:
- Quantity zero was accepted because the condition used `quantity < 0`.
  It now uses `quantity <= 0`.
- The discount was applied at subtotal exactly 100 because the condition used
  `subtotal >= 100`. It now uses `subtotal > 100`.

The tests should be run against the corrected code.

## Scope

No GitHub Actions workflow was created. The original Node/TypeScript Playwright
starter files are retained, but the UI tests for this solution are Java
Playwright tests, matching the instructor's supplied Java Playwright example.
