package org.taf.tests;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.taf.base.BaseWebTest;
import org.taf.pages.DashboardPage;
import org.taf.pages.TransferPage;
import org.taf.util.TestDataLoader;

import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("E2E - Transfer")
@Tag("e2e")
@Tag("transfers")
class TransferE2ETest extends BaseWebTest {

    private JsonNode user;

    @BeforeEach
    void login() {
        user = TestDataLoader.loadFixture("users").get("customer");
        loginPage().loginAs(user.get("email").asText(), user.get("password").asText());
    }

    @Test
    @DisplayName("Transfer between own accounts shows success confirmation")
    void shouldCompleteTransferBetweenOwnAccounts() {
        new DashboardPage(page).goToTransfers();
        TransferPage transferPage = new TransferPage(page);
        transferPage.transfer(
                user.at("/accounts/checking/id").asText(),  // acc-001 — from-account select
                user.at("/accounts/savings/id").asText(),   // acc-002 — to-account input
                "50"
        );
        assertTrue(transferPage.isSuccessVisible(), "Transfer success confirmation should be displayed");
    }
}
