package org.taf.tests.auth;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.taf.base.BaseTest;
import org.taf.util.TestDataLoader;

import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.params.provider.Arguments.arguments;

@DisplayName("Auth - Login - Negative Cases")
@Tag("auth")
class AuthLoginNegativeTest extends BaseTest {

    static Stream<Arguments> loginCases() {
        String email = TestDataLoader.loadFixture("users").at("/customer/email").asText();
        return Stream.of(
                arguments(Named.of("wrong password",    Map.of("email", email, "password", "WrongPassword!")),            401),
                arguments(Named.of("nonexistent email", Map.of("email", "nobody@example.com", "password", "SomePass1!")), 401),
                arguments(Named.of("empty body",        "{}"),                                                             400),
                arguments(Named.of("missing password",  Map.of("email", email)),                                           400),
                arguments(Named.of("missing email",     Map.of("password", "SomePass1!")),                                 400)
        );
    }

    @ParameterizedTest(name = "{0} → {1}")
    @MethodSource("loginCases")
    @DisplayName("Invalid login payload is rejected")
    void shouldRejectInvalidLogin(Object body, int expectedStatus) {
        authClient.loginWith(body).then().statusCode(expectedStatus);
    }
}
