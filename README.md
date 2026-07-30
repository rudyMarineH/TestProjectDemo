# QA TAF

A multi-module Java test automation framework covering REST API, GraphQL, and browser UI testing.

## Prerequisites

- Java 24+
- Maven 3.6+
- Spring Boot 4.1.0
- Chromium / Firefox (installed automatically by Playwright)

## What was done

- Multi-module project to have clean architecture separation beetween web and test. Also added common mudule that store common reusable functionality
- Implemented test data management strategies using reusable json files(I will extend it by DTO if I have more time)
- Also used parametrised test for better readability, maintainability and quicker test generation 
- Add data clean up and reset data mechanism "cleanUpCardState" method in CardE2ETest[CardE2ETest.java](web/src/test/java/org/taf/tests/CardE2ETest.java) and restoreKycStatus in [AdminCustomerTest.java](api/src/test/java/org/taf/tests/admin/AdminCustomerTest.java)
- Add [ScreenshotOnFailureExtension.java](web/src/test/java/org/taf/base/ScreenshotOnFailureExtension.java) screenshots on failure but without reporting I don't attach it
- I leave in DisplayName info what bug founded "[Bug 1: ..." in real project I will avoid it

## Running Tests

> The application must be running locally before executing any tests (default: API on `http://localhost:3001`, UI on
> `http://localhost:3000`).

**Run all tests:**

```bash
mvn clean test
```

**Run API tests only:**

```bash
mvn clean test -pl api
```

**Run Web (E2E) tests only:**

```bash
mvn clean test -pl web
```

Web tests run in headless Chromium via Playwright. On first run, install the browser once:

```bash
mvn exec:java -e -pl web -D exec.mainClass=com.microsoft.playwright.CLI -D exec.args="install chromium"
```

---

## Bug Reports

---

### [API] Bug 1 — Sort direction inverted

| Field        | Value                             |
|--------------|-----------------------------------|
| **Env**      | TEST (locally built using Docker) |
| **Severity** | HIGH                              |
| **Priority** | HIGH                              |

**Description:** The `?sort` query parameter returns results in the opposite order — `date_desc` returns ascending,
`date_asc` returns descending.

**Steps to reproduce:**

1. Create 2 or more transactions with user `sarah.miller@example.com`.
2. Perform `GET /accounts/acc-001/transactions?sort=date_desc` (or `date_asc`).

**Expected:** Transactions returned in the requested sort order.

**Actual:**

- `sort=date_asc` → results returned in **descending** order.
- `sort=date_desc` → results returned in **ascending** order.

**Verifying test:**
`API: shouldSortByDate, WEB: verifiedCustomerShouldOpenAccount, pendingCustomerShouldBeBlockedFromOpeningAccount`

---

### [API] Bug 2 — `kycStatus` logic inverted for `POST /accounts`

| Field        | Value                             |
|--------------|-----------------------------------|
| **Env**      | TEST (locally built using Docker) |
| **Severity** | CRITICAL                          |
| **Priority** | VERY HIGH                         |

**Description:** Account creation is allowed for users with `kycStatus == "pending"` and forbidden for users with
`kycStatus == "verified"` — the logic is inverted.

**Steps to reproduce:**

Case 1 — verified user blocked:

1. Authenticate as a user with `kycStatus == "verified"`.
2. Send `POST /accounts`.

**Expected:** Account created successfully.  
**Actual:** Request returns `403 Forbidden`.

Case 2 — pending user allowed:

1. Authenticate as a user with `kycStatus == "pending"`.
2. Send `POST /accounts`.

**Expected:** Request returns `403 Forbidden`.  
**Actual:** Account created successfully.

**Verifying test:**
`APi: shouldOpenAccount, Web : pendingCustomerShouldBeBlockedFromOpeningAccount, verifiedCustomerShouldOpenAccount`

---

### [API] Bug 3 — Spend allowed on blocked card

| Field        | Value                             |
|--------------|-----------------------------------|
| **Env**      | TEST (locally built using Docker) |
| **Severity** | CRITICAL                          |
| **Priority** | VERY HIGH                         |

**Description:** Spending on a card with `status == "blocked"` is not rejected — the transaction is processed
successfully instead of returning `400` or `403`.

**Steps to reproduce:**

1. Authenticate as a user who has a card with `status == "blocked"` (e.g. `customerWithFrozenAccount`).
2. Confirm the card status via `GET /cards/{cardId}` — verify `"status": "blocked"`.
3. Send a spend request for that card with valid amount, merchant, and currency.

**Expected:** Request rejected with `400 Bad Request` or `403 Forbidden`.

**Actual:** Spend is processed successfully (`201 Created`).

**Verifying test:** `shouldRejectSpendOnBlockedCard`

---

> **Note:** 2 tests for requests expecting status `422` are currently disabled pending confirmation that this is the
> intended behavior.

---

### [WEB] Bug 4 — No pagination controls on transaction list

| Field        | Value                             |
|--------------|-----------------------------------|
| **Env**      | TEST (locally built using Docker) |
| **Severity** | HIGH                              |
| **Priority** | HIGH                              |

**Description:** The transaction list has no pagination controls. When the number of transactions exceeds the page limit, older records are pushed to subsequent pages that are completely unreachable in the UI.

**Steps to reproduce:**

1. Log in as a user with more transactions than the page limit (e.g. `sarah.miller@example.com`).
2. Navigate to the transaction list for account `acc-001`.
3. Select sort order `Oldest first`.

**Expected:** Pagination controls (next/previous or load more) allow the user to navigate all transactions.

**Actual:** Only the first page of results is shown with no way to navigate further — older records are inaccessible.

> `Covered manually`

---

## What I Would Do With More Time

- **Test data cleanup** — Implement proper teardown after each test. Currently only `AdminCustomerTest` restores state
  (via `originalKycStatus`); all other tests leave data behind.

- **User DTO** — Replace `JsonNode` + JSON path string access with a typed `UserDto` class that deserializes the fixture
  JSON, making test data access safer and easier to read.

- **Reporting** — Integrate Allure for structured test reports with steps, attachments, and history tracking.

- **CI/CD** — Add GitHub Actions workflow to run the test suite on pull requests and publish Allure results.

- **Tag-based test execution** — Enabling targeted suite runs (e.g. `smoke`, `e2e`) via `-Dgroups=smoke`.

- **Broader coverage** — Extend tests to cover more endpoints and edge cases across the API surface.

---

## AI Usage

AI assistance was used in the following areas during development:

- **DTO generation** — Generated boilerplate DTO classes from JSON fixture structure to speed up initial scaffolding.
- **POM structure fixes** — Helped diagnose and resolve dependency and module configuration issues when setting up the multi-module Maven project.
- **`@DisplayName` improvements** — Reviewed and refined test display names for clarity and consistency.
- **Git commit messages** — Use to create clean commit messages