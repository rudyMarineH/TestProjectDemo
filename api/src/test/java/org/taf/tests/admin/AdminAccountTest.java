package org.taf.tests.admin;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.taf.base.BaseTest;
import org.taf.util.TestDataLoader;

@DisplayName("Admin - Account Freeze/Unfreeze")
@Tag("admin")
class AdminAccountTest extends BaseTest {

    private String adminToken;
    private String customerToken;
    private JsonNode users;

    @BeforeEach
    void setup() {
        users = TestDataLoader.loadFixture("users");
        adminToken = loginAs("admin");
        customerToken = loginAs("customer");
    }

    @Test
    @DisplayName("Admin can freeze an active account")
    void shouldFreezeAccountAsAdmin() {
        String accountId = users.at("/customer/accounts/savings/id").asText();
        adminClient.freezeAccount(adminToken, accountId)
                .then().statusCode(200);
        adminClient.unfreezeAccount(adminToken, accountId);
    }

    @Test
    @DisplayName("Admin can unfreeze a frozen account")
    void shouldUnfreezeAccountAsAdmin() {
        String accountId = users.at("/customerWithFrozenAccount/accounts/savings/id").asText();
        adminClient.unfreezeAccount(adminToken, accountId)
                .then().statusCode(200);
        adminClient.freezeAccount(adminToken, accountId);
    }

    @Test
    @DisplayName("Customer freezing an account returns 403")
    void shouldRejectCustomerFreezingAccount() {
        String accountId = users.at("/customer/accounts/checking/id").asText();
        adminClient.freezeAccount(customerToken, accountId)
                .then().statusCode(403);
    }

    @Test
    @DisplayName("Customer unfreezing an account returns 403")
    void shouldRejectCustomerUnfreezingAccount() {
        String accountId = users.at("/customerWithFrozenAccount/accounts/savings/id").asText();
        adminClient.unfreezeAccount(customerToken, accountId)
                .then().statusCode(403);
    }

    @Test
    @DisplayName("Freezing nonexistent account returns 404")
    void shouldReturn404ForNonexistentAccountFreeze() {
        adminClient.freezeAccount(adminToken, "acc-999")
                .then().statusCode(404);
    }
}
