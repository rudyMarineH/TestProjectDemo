package org.taf.tests.accounts;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.taf.base.BaseTest;

import java.util.stream.Stream;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@DisplayName("Accounts - Open Account")
@Tag("accounts")
class AccountCreationTest extends BaseTest {

    private String token;

    @BeforeEach
    void setup() {
        token = loginAs("customer");
    }

    static Stream<Arguments> kycUserAndAccountType() {
        return Stream.of(
                arguments(Named.of("verified", "customer"), "checking"),
                arguments(Named.of("verified", "customer"), "savings"),
                arguments(Named.of("pending", "pendingKycUser"), "checking"),
                arguments(Named.of("pending", "pendingKycUser"), "savings")
        );
    }

    //    Bug: verified user gets 403; pending user gets 201 (logic is inverted in API)
    @ParameterizedTest(name = "{0} customer opens {1} account → 201")
    @MethodSource("kycUserAndAccountType")
    @DisplayName("POST /accounts with valid type returns 201")
    void shouldOpenAccount(String userKey, String type) {
        accountClient.create(loginAs(userKey), type)
                .then().statusCode(201)
                .body("id", notNullValue())
                .body("type", equalTo(type));
    }

    @Test
    @DisplayName("Invalid account type returns 400")
    void shouldRejectInvalidAccountType() {
        accountClient.create(token, "investment")
                .then().statusCode(400);
    }

    @Test
    @DisplayName("Empty body returns 400")
    void shouldRejectEmptyBody() {
        accountClient.createWith(token, "{}")
                .then().statusCode(400);
    }

    @Test
    @DisplayName("POST /accounts without token returns 401")
    void shouldRejectUnauthenticatedAccountCreation() {
        accountClient.create(null, "checking")
                .then().statusCode(401);
    }
}
