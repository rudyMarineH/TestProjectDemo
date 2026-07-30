package org.taf.tests;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.taf.base.BaseWebTest;
import org.taf.pages.DashboardPage;
import org.taf.pages.LoginPage;
import org.taf.util.TestDataLoader;

import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("E2E - Login Flow")
@Tag("e2e")
@Tag("login")
class LoginE2ETest extends BaseWebTest {

    @Test
    @DisplayName("Successful login shows dashboard with account balances")
    void shouldLoginSuccessfullyAndSeeDashboard() {
        JsonNode user = TestDataLoader.loadFixture("users").get("customer");
        loginPage().loginAs(user.get("email").asText(), user.get("password").asText());
        assertTrue(new DashboardPage(page).hasAccountInfo(),
                "Dashboard should display accounts or balance information");
    }

    @Test
    @DisplayName("Invalid credentials shows error message")
    void shouldShowErrorForInvalidCredentials() {
        JsonNode user = TestDataLoader.loadFixture("users").get("customer");
        LoginPage login = loginPage();
        login.fillCredentials(user.get("email").asText(), "WrongPassword!");
        login.submit();
        assertTrue(login.isErrorDisplayed(), "Error message should be displayed for invalid credentials");
    }

    @Test
    @DisplayName("Logout redirects to login page")
    void shouldLogoutSuccessfully() {
        JsonNode user = TestDataLoader.loadFixture("users").get("customer");
        loginPage().loginAs(user.get("email").asText(), user.get("password").asText());
        new DashboardPage(page).clickLogout();
        page.waitForURL(url -> url.contains("login") || url.equals(baseUrl + "/") || url.equals(baseUrl));
        assertTrue(new LoginPage(page).isVisible(), "Should be back on login page after logout");
    }
}
