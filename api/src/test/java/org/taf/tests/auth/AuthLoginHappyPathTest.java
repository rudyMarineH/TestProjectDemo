package org.taf.tests.auth;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.taf.base.BaseTest;
import org.taf.util.TestDataLoader;

import static org.hamcrest.Matchers.*;

@DisplayName("Auth - Login - Happy Path")
@Tag("auth")
class AuthLoginHappyPathTest extends BaseTest {

    @Test
    @DisplayName("Login with valid customer credentials returns token and customer object")
    void shouldLoginWithValidCustomerCredentials() {
        JsonNode user = TestDataLoader.loadFixture("users").get("customer");
        authClient.login(user.get("email").asText(), user.get("password").asText())
                .then().statusCode(200)
                .body("token",               notNullValue())
                .body("customer.id",         notNullValue())
                .body("customer.email",      equalTo(user.get("email").asText()))
                .body("customer.name",       equalTo(user.get("name").asText()))
                .body("customer.role",       equalTo(user.get("role").asText()))
                .body("customer.kycStatus",  equalTo(user.get("kycStatus").asText()));
    }

    @Test
    @DisplayName("Login with admin credentials returns token and admin object")
    void shouldLoginWithAdminCredentials() {
        JsonNode admin = TestDataLoader.loadFixture("users").get("admin");
        authClient.login(admin.get("email").asText(), admin.get("password").asText())
                .then().statusCode(200)
                .body("token",               notNullValue())
                .body("customer.id",         notNullValue())
                .body("customer.email",      equalTo(admin.get("email").asText()))
                .body("customer.name",       equalTo(admin.get("name").asText()))
                .body("customer.role",       equalTo(admin.get("role").asText()))
                .body("customer.kycStatus",  equalTo(admin.get("kycStatus").asText()));
    }
}
