# Order App — Testing and Continuous Integration Report

## Project team

| Student | Name | University ID |
|---|---|---|
| Student 1 | معد فرحات (Maed Farhat) | 202110222 |
| Student 2 | ملهم عبد الوهاب (Molham Abdulwahab) | To be provided later |

## Selected testing levels

This project implements the following testing levels:

- **Unit Testing:** JUnit 5 and Mockito tests for the `OrderService` business logic.
- **UI Testing:** Java Playwright tests for the order form.
- **Continuous Integration:** GitHub Actions automatically runs the unit and UI tests through the workflow at `.github/workflows/ci.yml`.

API Testing was not selected for this project.

## Defects found and fixed

1. **Quantity validation:** the original condition rejected negative quantities but accepted zero. It was changed from `quantity < 0` to `quantity <= 0`. The unit test `testQuantityIsZero` covers this boundary.
2. **Discount boundary:** the original condition applied a 10% discount when the subtotal was exactly 100. It was changed from `subtotal >= 100` to `subtotal > 100`. The tests `testSubtotalExactlyOneHundredHasNoDiscount` and `testSubtotalAboveOneHundredHasTenPercentDiscount` cover both cases.

## Unit test design

| # | Scenario | Expected result |
|---|---|---|
| 1 | Successful payment | `PAID` and total 108 |
| 2 | Declined payment | `FAILED` |
| 3 | Customer ID is null | `IllegalArgumentException`; no gateway interaction |
| 4 | Customer ID is empty | `IllegalArgumentException`; no gateway interaction |
| 5 | Customer ID contains only spaces | `IllegalArgumentException`; no gateway interaction |
| 6 | Quantity is zero | `IllegalArgumentException`; no gateway interaction |
| 7 | Quantity is negative | `IllegalArgumentException`; no gateway interaction |
| 8 | Unit price is zero | `IllegalArgumentException`; no gateway interaction |
| 9 | Unit price is negative | `IllegalArgumentException`; no gateway interaction |
| 10 | Subtotal is exactly 100 | No discount; total remains 100 |
| 11 | Subtotal is above 100 | 10% discount is applied |

## UI test design

| # | Scenario | Expected result |
|---|---|---|
| 1 | Submit a valid order | Confirmation contains `PAID` and total 108 |
| 2 | Submit an order with quantity zero | The validation error message is displayed |

## Why Mockito is used

The `PaymentGateway` is mocked so the unit tests do not contact a real payment provider. This keeps the tests isolated, repeatable, and safe. Mockito `verify()` checks that the gateway receives the expected amount, while `verifyNoInteractions()` checks that invalid input is rejected before any payment attempt.

## Continuous Integration workflow

The GitHub Actions workflow is stored in `.github/workflows/ci.yml`. It is configured to run when code is pushed to `main` or `master`, when a pull request targets either branch, or when the workflow is started manually.

The workflow checks out the repository, configures Java 25, runs the backend unit tests, packages and starts the application, waits for the application to respond, installs Playwright Chromium and its Linux dependencies, and then runs the UI tests. If a workflow step fails, it attempts to upload the backend log as an artifact.

## Execution evidence

The presence of test files and a CI workflow does not by itself prove that the tests have passed. Record the actual local test results or attach a successful GitHub Actions run screenshot after executing the workflow. Do not report passing results until the commands or workflow have completed successfully.
