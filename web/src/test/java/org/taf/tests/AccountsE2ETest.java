package org.taf.tests;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.*;
import org.taf.base.BaseWebTest;
import org.taf.pages.AccountDetailPage;
import org.taf.pages.DashboardPage;
import org.taf.util.TestDataLoader;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("E2E - Accounts")
@Tag("e2e")
@Tag("accounts")
class AccountsE2ETest extends BaseWebTest {

    @BeforeEach
    void login() {
        JsonNode user = TestDataLoader.loadFixture("users").get("customer");
        loginPage().loginAs(user.get("email").asText(), user.get("password").asText());
    }

    @Test
    @DisplayName("Accounts section displays user's accounts after login")
    void shouldDisplayAccountListAfterLogin() {
        DashboardPage dashboard = new DashboardPage(page);
        assertTrue(dashboard.hasAccountInfo(), "Total balance widget should be visible after login");
        assertTrue(dashboard.isAccountTypeVisible("checking"), "Checking account should be visible");
        assertTrue(dashboard.isAccountTypeVisible("savings"), "Savings account should be visible");
    }

    @Test
    @DisplayName("Account balance element is visible for each account")
    void shouldDisplayAccountBalance() {
        DashboardPage dashboard = new DashboardPage(page);
        assertTrue(dashboard.isBalanceVisibleForAccount("acc-001"), "Checking balance should be visible");
        assertTrue(dashboard.isBalanceVisibleForAccount("acc-002"), "Savings balance should be visible");
    }

    // Bug 1: both sort directions are inverted + no pagination UI.
    // date_desc returns oldest first; date_asc returns newest first.
    // Because the UI has no pagination, records pushed to page 2+ are unreachable.
    @Test
    @DisplayName("Transaction sort order [Bug 1: directions inverted, no pagination — oldest records unreachable on date_asc]")
    void shouldSortTransactionsByDate() {
        new DashboardPage(page).goToTransactions("acc-001");
        AccountDetailPage accountDetail = new AccountDetailPage(page);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH);

        // Capture what date_desc returns (due to the bug it shows oldest records first)
        accountDetail.selectSort("date_desc");
        List<String> descDates = accountDetail.getTransactionDates();
        int descCount = descDates.size();
        LocalDate descFirst = LocalDate.parse(descDates.get(0).trim(), fmt);
        LocalDate descLast  = LocalDate.parse(descDates.get(descCount - 1).trim(), fmt);

        // Capture what date_asc returns (due to the bug it shows newest records first)
        accountDetail.selectSort("date_asc");
        List<String> ascDates = accountDetail.getTransactionDates();
        int ascCount = ascDates.size();
        LocalDate ascFirst = LocalDate.parse(ascDates.get(0).trim(), fmt);

        // date_asc ("Oldest first"): its first record must be <= date_desc's first record.
        // Bug 1: asc starts newer than desc — the oldest records are on a page the UI cannot reach.
        assertTrue(!ascFirst.isAfter(descFirst),
                "Bug 1: date_asc starts at " + ascFirst + " which is newer than date_desc starts at " + descFirst
                + " (counts: asc=" + ascCount + " desc=" + descCount + ")");

        // date_desc ("Newest first"): its first record must be >= its last record.
        // Bug 1: returns oldest first, so first < last.
        assertTrue(!descFirst.isBefore(descLast),
                "Bug 1: date_desc returns oldest first — first=" + descFirst + " last=" + descLast
                + " (count=" + descCount + ")");
    }
}
