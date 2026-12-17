# Testing Report — Order App

## Selected testing levels

This implementation uses two testing levels:
- Unit Testing with JUnit 5 and Mockito.
- UI Testing with Java Playwright.

API Testing was not selected. GitHub Actions was not implemented in this
version, as requested for this stage.

## Defects found and fixed

1. Quantity validation: the original condition rejected negative quantities
   but accepted zero. It was changed from `quantity < 0` to `quantity <= 0`.
   The unit test `testQuantityIsZero` covers this boundary.
2. Discount boundary: the original condition applied a 10% discount at
   subtotal 100. It was changed from `subtotal >= 100` to `subtotal > 100`.
   The tests `testSubtotalExactlyOneHundredHasNoDiscount` and
   `testSubtotalAboveOneHundredHasTenPercentDiscount` cover both sides.

## Unit test design

| Test | Scenario | Expected result |
|---|---|---|
| 1 | Successful payment | PAID and total 108 |
| 2 | Declined payment | FAILED |
| 3 | Customer ID null | IllegalArgumentException; no gateway interaction |
| 4 | Customer ID empty | IllegalArgumentException; no gateway interaction |
| 5 | Customer ID whitespace | IllegalArgumentException; no gateway interaction |
| 6 | Quantity zero | IllegalArgumentException; no gateway interaction |
| 7 | Negative quantity | IllegalArgumentException; no gateway interaction |
| 8 | Unit price zero | IllegalArgumentException; no gateway interaction |
| 9 | Negative unit price | IllegalArgumentException; no gateway interaction |
| 10 | Subtotal exactly 100 | Total remains 100 |
| 11 | Subtotal above 100 | 10% discount is applied |

## UI test design

| Test | Scenario | Expected result |
|---|---|---|
| 1 | Submit valid order | Confirmation contains PAID and total 108 |
| 2 | Submit quantity zero | Error message is displayed |

## Why use Mockito?

The `PaymentGateway` is mocked so unit tests do not contact a real payment
provider. This makes the tests isolated, repeatable, and safe. `verify` checks
that the gateway receives the expected amount, while `verifyNoInteractions`
checks that invalid input is rejected before any payment attempt.

## Execution evidence

Record the actual test results and screenshots after running the commands in
`README-STUDENT.md` on a computer with JDK 25, Maven, and Playwright Chromium.
Do not report a passing result until the local commands have completed.
