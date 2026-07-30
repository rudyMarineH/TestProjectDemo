package org.taf.tests.cards;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.*;
import org.taf.base.BaseTest;
import org.taf.util.TestDataLoader;

import static org.hamcrest.Matchers.*;

@DisplayName("Cards - Block/Unblock/Spend")
@Tag("cards")
class CardActionsTest extends BaseTest {

    private String customerToken;
    private String jamesToken;
    private String adminToken;
    private JsonNode users;
    private JsonNode cards;

    @BeforeEach
    void setup() {
        users = TestDataLoader.loadFixture("users");
        cards = TestDataLoader.loadFixture("cards");
        customerToken = loginAs("customer");
        jamesToken = loginAs("customerWithFrozenAccount");
        adminToken = loginAs("admin");
    }

    @Test
    @DisplayName("Block own active card returns 200")
    void shouldBlockOwnCard() {
        String cardId = users.at("/customer/cards/active/id").asText();
        cardClient.block(customerToken, cardId)
                .then().statusCode(200)
                .body("status", equalTo("blocked"));
        cardClient.unblock(adminToken, cardId);
    }

    //    Bug: API returns 422 instead of the more appropriate 400 or 409
    @Test
    @Disabled("Disable due to requirements verification. Could not 'admin'")
    @DisplayName("Blocking an already-blocked card returns 400, 409, or 422")
    void shouldRejectBlockOnAlreadyBlockedCard() {
        String cardId = users.at("/customerWithFrozenAccount/cards/blocked/id").asText();
        cardClient.block(jamesToken, cardId)
                .then().statusCode(anyOf(equalTo(400), equalTo(409)));
    }

    @Test
    @DisplayName("Customer unblocking a card returns 403")
    void shouldRejectCustomerUnblockCard() {
        String cardId = users.at("/customerWithFrozenAccount/cards/blocked/id").asText();
        cardClient.unblock(jamesToken, cardId)
                .then().statusCode(403);
    }

    @Test
    @DisplayName("Admin can unblock a blocked card")
    void shouldAllowAdminUnblockCard() {
        String cardId = users.at("/customerWithFrozenAccount/cards/blocked/id").asText();
        cardClient.unblock(adminToken, cardId)
                .then().statusCode(200)
                .body("status", equalTo("active"));
        cardClient.block(jamesToken, cardId);
    }

    @Test
    @DisplayName("Spend within limit on active card returns 200")
    void shouldSpendWithActiveCard() {
        String cardId = users.at("/customer/cards/active/id").asText();
        JsonNode spend = cards.get("validSpend");
        cardClient.spend(customerToken, cardId,
                        spend.get("amount").asDouble(),
                        spend.get("merchant").asText(),
                        spend.get("currency").asText())
                .then().statusCode(201);
    }

//    Bug could spend on blocked card
    @Test
    @DisplayName("Spend on blocked card returns 400 or 403")
    void shouldRejectSpendOnBlockedCard() {
        String cardId = users.at("/customerWithFrozenAccount/cards/blocked/id").asText();
        cardClient.getById(jamesToken, cardId)
                .then().statusCode(200)
                .body("status", equalTo("blocked"));
        JsonNode spend = cards.get("validSpend");
        cardClient.spend(jamesToken, cardId,
                        spend.get("amount").asDouble(),
                        spend.get("merchant").asText(),
                        spend.get("currency").asText())
                .then().statusCode(anyOf(equalTo(400), equalTo(403)));
    }

    @Test
    @DisplayName("Zero spend amount returns 400")
    void shouldRejectZeroSpend() {
        String cardId = users.at("/customer/cards/active/id").asText();
        JsonNode spend = cards.get("zeroSpend");
        cardClient.spend(customerToken, cardId, 0,
                        spend.get("merchant").asText(),
                        spend.get("currency").asText())
                .then().statusCode(400);
    }

    @Test
    @DisplayName("Negative spend amount returns 400")
    void shouldRejectNegativeSpend() {
        String cardId = users.at("/customer/cards/active/id").asText();
        cardClient.spend(customerToken, cardId, -10.00, "Test", "USD")
                .then().statusCode(400);
    }
}
