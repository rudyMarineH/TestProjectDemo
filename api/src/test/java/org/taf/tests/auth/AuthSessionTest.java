package org.taf.tests.auth;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.taf.base.BaseTest;
import org.taf.util.TestDataLoader;

import java.util.stream.Stream;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@DisplayName("Auth - Session Management")
@Tag("auth")
class AuthSessionTest extends BaseTest {

    static Stream<Arguments> invalidTokens() {
        return Stream.of(
                arguments(Named.of("no token",      (String) null)),
                arguments(Named.of("invalid token", "invalid.token.value"))
        );
    }

    @ParameterizedTest(name = "{0} → 401")
    @MethodSource("invalidTokens")
    @DisplayName("GET /auth/me with invalid credentials returns 401")
    void shouldRejectMeWithInvalidToken(String token) {
        authClient.me(token).then().statusCode(401);
    }

    @Test
    @DisplayName("GET /auth/me with valid token returns current user")
    void shouldReturnCurrentUserWithValidToken() {
        JsonNode user = TestDataLoader.loadFixture("users").get("customer");
        String token = loginAs("customer");
        authClient.me(token)
                .then().statusCode(200)
                .body("email", equalTo(user.get("email").asText()));
    }

    @Test
    @DisplayName("POST /auth/logout with valid token returns 200")
    void shouldLogoutSuccessfully() {
        String token = freshLoginAs("customer");
        authClient.logout(token).then().statusCode(200);
    }

    @Test
    @DisplayName("POST /auth/logout without token returns 401")
    void shouldRejectLogoutWithoutToken() {
        authClient.logout(null).then().statusCode(401);
    }

    @Test
    @DisplayName("Token is invalidated after logout")
    void shouldRejectRequestsAfterLogout() {
        String token = freshLoginAs("customer");
        authClient.logout(token).then().statusCode(200);
        authClient.me(token).then().statusCode(401);
    }
}
