package org.taf.tests;

import com.fasterxml.jackson.databind.JsonNode;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Value;
import org.taf.base.BaseWebTest;
import org.taf.client.AuthClient;
import org.taf.client.CardClient;
import org.taf.pages.CardsPage;
import org.taf.pages.DashboardPage;
import org.taf.util.TestDataLoader;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("E2E - Cards")
@Tag("e2e")
@Tag("cards")
class CardE2ETest extends BaseWebTest {

    @Value("${api.base-url}")
    private String apiBaseUrl;

    private CardsPage cardsPage;

    @BeforeEach
    void loginAndGoToCards() {
        JsonNode user = TestDataLoader.loadFixture("users").get("customer");
        loginPage().loginAs(user.get("email").asText(), user.get("password").asText());
        new DashboardPage(page).goToCards();
        cardsPage = new CardsPage(page);
        cardsPage.waitForCardsLoaded();
    }

    @AfterEach
    void cleanUpCardState() {
        JsonNode admin = TestDataLoader.loadFixture("users").get("admin");
        RequestSpecification spec = given().contentType(ContentType.JSON).accept("application/json");
        String adminToken = new AuthClient(apiBaseUrl, spec)
                .login(admin.get("email").asText(), admin.get("password").asText())
                .then().statusCode(200).extract().path("token");
        String cardId = TestDataLoader.loadFixture("users").at("/customer/cards/active/id").asText();
        new CardClient(apiBaseUrl, spec).unblock(adminToken, cardId);
    }

    @Test
    @DisplayName("Active card can be blocked — status updates to blocked and spend button disappears")
    void shouldBlockActiveCard() {
        String cardId = TestDataLoader.loadFixture("users").at("/customer/cards/active/id").asText();
        cardsPage.blockCard(cardId);
        cardsPage.waitForBlockedStatus(cardId);
        assertTrue(cardsPage.isCardBlocked(cardId), "Card status should show 'blocked' after blocking");
        assertFalse(cardsPage.isSpendButtonVisible(cardId), "Spend button must disappear after card is blocked");
    }
}
