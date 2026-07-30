package org.taf.tests;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.taf.base.BaseWebTest;
import org.taf.pages.DashboardPage;
import org.taf.pages.OpenAccountPage;
import org.taf.util.TestDataLoader;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("E2E - Open Account (KYC gate)")
@Tag("e2e")
@Tag("accounts")
class OpenAccountE2ETest extends BaseWebTest {

    // BUG 2: Verified KYC customer gets 403; pending customer gets 201 — logic is inverted in the API.

    @ParameterizedTest(name = "verified customer opens {0} account → should succeed")
    @ValueSource(strings = {"checking", "savings"})
    @DisplayName("Verified KYC customer can open an account [Bug 2: KYC logic is inverted in API]")
    void verifiedCustomerShouldOpenAccount(String type) {
        JsonNode user = TestDataLoader.loadFixture("users").get("customer");
        loginPage().loginAs(user.get("email").asText(), user.get("password").asText());

        new DashboardPage(page).goToAccounts();
        OpenAccountPage openAccountPage = new OpenAccountPage(page);
        openAccountPage.openAccount(type);

        assertTrue(openAccountPage.isSuccessVisible(),
                "Verified KYC customer should open a " + type + " account — Bug 2: KYC gate is inverted");
        assertFalse(openAccountPage.isErrorVisible(),
                "No error should appear for a verified KYC customer");
    }

    @ParameterizedTest(name = "pending KYC customer opens {0} account → should be blocked")
    @ValueSource(strings = {"checking", "savings"})
    @DisplayName("Pending KYC customer is blocked from opening an account [Bug 2: KYC logic is inverted in API]")
    void pendingCustomerShouldBeBlockedFromOpeningAccount(String type) {
        JsonNode user = TestDataLoader.loadFixture("users").get("pendingKycUser");
        loginPage().loginAs(user.get("email").asText(), user.get("password").asText());

        new DashboardPage(page).goToAccounts();
        OpenAccountPage openAccountPage = new OpenAccountPage(page);
        openAccountPage.openAccount(type);

        assertTrue(openAccountPage.isErrorVisible(),
                "Pending KYC customer should be rejected — Bug 2: KYC gate is inverted");
        assertFalse(openAccountPage.isSuccessVisible(),
                "No success message should appear for a pending KYC customer");
    }
}
