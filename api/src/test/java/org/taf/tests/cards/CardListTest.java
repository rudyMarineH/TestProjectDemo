package org.taf.tests.cards;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.taf.base.BaseTest;
import org.taf.util.TestDataLoader;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;

@DisplayName("Cards - List & Get")
@Tag("cards")
class CardListTest extends BaseTest {

    private String token;
    private JsonNode users;

    @BeforeEach
    void loginAsCustomer() {
        users = TestDataLoader.loadFixture("users");
        token = loginAs("customer");
    }

    @Test
    @DisplayName("GET /cards returns own cards")
    void shouldListOwnCards() {
        String cardId = users.at("/customer/cards/active/id").asText();
        cardClient.list(token)
                .then().statusCode(200)
                .body("data.id", hasItem(cardId));
    }

    @Test
    @DisplayName("GET /cards/:id returns card details")
    void shouldGetCardById() {
        String cardId = users.at("/customer/cards/active/id").asText();
        cardClient.getById(token, cardId)
                .then().statusCode(200)
                .body("id", equalTo(cardId))
                .body("status", equalTo("active"));
    }

    @Test
    @DisplayName("Accessing another user's card returns 403")
    void shouldNotAccessOtherUsersCard() {
        String otherId = users.at("/customerWithFrozenAccount/cards/blocked/id").asText();
        cardClient.getById(token, otherId)
                .then().statusCode(equalTo(403));
    }

    @Test
    @DisplayName("GET /cards/nonexistent returns 404")
    void shouldReturn404ForNonexistentCard() {
        cardClient.getById(token, "card-999")
                .then().statusCode(404);
    }

    @Test
    @DisplayName("GET /cards without token returns 401")
    void shouldRejectUnauthenticatedCardList() {
        cardClient.list(null)
                .then().statusCode(401);
    }
}
