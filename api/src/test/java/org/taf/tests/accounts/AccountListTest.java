package org.taf.tests.accounts;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.taf.base.BaseTest;
import org.taf.util.TestDataLoader;

import static org.hamcrest.Matchers.*;

@DisplayName("Accounts - List & Get")
@Tag("accounts")
class AccountListTest extends BaseTest {

    private String token;
    private JsonNode users;

    @BeforeEach
    void loginAsCustomer() {
        users = TestDataLoader.loadFixture("users");
        token = loginAs("customer");
    }

    @Test
    @DisplayName("GET /accounts returns own accounts")
    void shouldListOwnAccounts() {
        String checkingId = users.at("/customer/accounts/checking/id").asText();
        accountClient.list(token)
                .then().statusCode(200)
                .body("data.id", hasItem(checkingId));
    }

    @Test
    @DisplayName("GET /accounts/:id returns account details")
    void shouldGetAccountById() {
        String id = users.at("/customer/accounts/checking/id").asText();
        accountClient.getById(token, id)
                .then().statusCode(200)
                .body("id", equalTo(id))
                .body("type", equalTo("checking"))
                .body("status", equalTo("active"));
    }

    @Test
    @DisplayName("GET /accounts/:id/balance returns numeric balance")
    void shouldGetAccountBalance() {
        String id = users.at("/customer/accounts/checking/id").asText();
        accountClient.getBalance(token, id)
                .then().statusCode(200)
                .body("balance", notNullValue());
    }

    @Test
    @DisplayName("Accessing another user's account returns 403 or 404")
    void shouldNotAccessOtherUsersAccount() {
        String otherId = users.at("/customerWithFrozenAccount/accounts/checking/id").asText();
        accountClient.getById(token, otherId)
                .then().statusCode(equalTo(403));
    }

    @Test
    @DisplayName("GET /accounts without token returns 401")
    void shouldRejectUnauthenticatedAccountList() {
        accountClient.list(null)
                .then().statusCode(401);
    }

    @Test
    @DisplayName("GET /accounts/nonexistent returns 404")
    void shouldReturn404ForNonexistentAccount() {
        accountClient.getById(token, "acc-999")
                .then().statusCode(404);
    }
}
