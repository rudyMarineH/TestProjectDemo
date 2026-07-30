package org.taf.tests.admin;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.taf.base.BaseTest;
import org.taf.model.KycStatus;

import java.util.Map;
import java.util.stream.Stream;

import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@DisplayName("Admin - Customer Management")
@Tag("admin")
class AdminCustomerTest extends BaseTest {

    private String adminToken;
    private String customerToken;

    private String customerId;
    private KycStatus originalKycStatus;

    @BeforeEach
    void setup() {
        adminToken = loginAs("admin");
        customerToken = loginAs("customer");
        var customer = adminClient.listCustomers(adminToken)
                .then().extract().jsonPath();
        customerId = customer.getString("data[0].id");
        originalKycStatus = KycStatus.valueOf(customer.getString("data[0].kycStatus").toUpperCase());
    }

    @AfterEach
    void restoreKycStatus() {
        adminClient.updateKyc(adminToken, customerId, originalKycStatus);
    }

    @Test
    @DisplayName("Admin can list all customers")
    void shouldListAllCustomersAsAdmin() {
        adminClient.listCustomers(adminToken)
                .then().statusCode(200)
                .body("$", not(empty()));
    }

    @Test
    @DisplayName("Customer accessing admin endpoint returns 403")
    void shouldRejectCustomerAccessToAdminEndpoint() {
        adminClient.listCustomers(customerToken)
                .then().statusCode(403);
    }

    @Test
    @DisplayName("GET /admin/customers without token returns 401")
    void shouldRejectUnauthenticatedAdminAccess() {
        adminClient.listCustomers(null)
                .then().statusCode(401);
    }

    @ParameterizedTest(name = "set KYC to {0}")
    @EnumSource(KycStatus.class)
    @DisplayName("Admin can set any valid KYC status")
    void shouldUpdateKycStatus(KycStatus status) {
        adminClient.updateKyc(adminToken, customerId, status)
                .then().statusCode(200);
    }

    @Test
    @DisplayName("Customer updating KYC returns 403")
    void shouldRejectCustomerUpdatingKyc() {
        adminClient.updateKyc(customerToken, "some-id", KycStatus.VERIFIED)
                .then().statusCode(403);
    }

    static Stream<Arguments> invalidKycBodies() {
        return Stream.of(
                arguments(Named.of("unknown status", Map.of("kycStatus", "approved"))),
                arguments(Named.of("empty status", Map.of("kycStatus", ""))),
                arguments(Named.of("missing field", Map.of()))
        );
    }

    @ParameterizedTest(name = "{0} → 400")
    @MethodSource("invalidKycBodies")
    @DisplayName("Invalid KYC payload returns 400")
    void shouldRejectInvalidKycStatus(Object body) {
        adminClient.updateKycWith(adminToken, customerId, body)
                .then().statusCode(400);
    }
}
