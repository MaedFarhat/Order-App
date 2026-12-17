# Order App — Unit Testing, UI Testing, and GitHub Actions CI

This solution implements the two selected testing levels:

- **Unit Testing:** JUnit 5 and Mockito tests for `OrderService`.
- **UI Testing:** Java Playwright tests for the order form.
- **Continuous Integration:** GitHub Actions runs the unit tests and UI tests automatically on pushes and pull requests targeting `main` or `master`.

API Testing is not included.

## Requirements

- JDK 25
- Maven
- Git and a GitHub account

The project team members and their university IDs are listed in `REPORT-STUDENT.md`. The student-ID placeholder for the second student should be completed when that ID is available. Student IDs are not needed inside the test source code.

## Run Unit Tests

From the project root:

```bash
mvn -B -f backend/pom.xml clean test
```

These tests mock `PaymentGateway`; they do not perform real payments and do not require the application to be running.

## Run UI Tests Locally

1. Start the backend in a terminal:

```bash
mvn -B -f backend/pom.xml spring-boot:run
```

2. In another terminal, install Chromium for Playwright:

```bash
mvn -q -f e2e/pom.xml exec:java -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.args="install chromium"
```

3. Run the UI tests:

```bash
mvn -B -f e2e/pom.xml clean test
```

The backend must remain running at `http://localhost:8080` while the UI tests execute.

## GitHub Actions

The workflow is located at `.github/workflows/ci.yml`.

It runs automatically for:

- Pushes to `main` or `master`.
- Pull requests targeting `main` or `master`.
- Manual runs using the GitHub Actions **Run workflow** option.

The workflow sets up Java 25 and Maven caching, runs the backend unit tests, packages and starts the Spring Boot application, waits for the home page to respond, installs Playwright Chromium with its Linux dependencies, and runs the Java Playwright UI tests. If a workflow step fails, the backend log is uploaded as an artifact when available.

## Business-Rule Defects Fixed

- Quantity zero was accepted because the original condition used `quantity < 0`; it now rejects zero using `quantity <= 0`.
- A discount was incorrectly applied when the subtotal was exactly 100 because the original condition used `subtotal >= 100`; it now applies only when `subtotal > 100`.

## Test Coverage

### Unit Tests

The `OrderServiceTest` class covers successful checkout, declined payment, missing/blank customer ID, zero and negative quantity, zero and negative unit price, and the discount boundary at 100 and just above 100. Mockito `verify()` checks the charged amount, and `verifyNoInteractions()` confirms the gateway is not called for invalid input.

### UI Tests

The `OrderAppUITest` class contains exactly two UI tests:

1. A valid order displays `PAID` and the expected total of `108`.
2. A zero quantity displays the validation error message.

The UI tests use accessible Playwright locators and do not use fixed timeout waits.
