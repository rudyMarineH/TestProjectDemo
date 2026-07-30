package org.taf.tests.transfers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.taf.base.BaseTest;
import org.taf.util.TestDataLoader;

import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.params.provider.Arguments.arguments;

@DisplayName("Transfers - Validation Errors")
@Tag("transfers")
class TransferValidationTest extends BaseTest {

    private String customerToken;

    @BeforeEach
    void setup() {
        customerToken = loginAs("customer");
    }

    static Stream<org.junit.jupiter.params.provider.Arguments> invalidBodyCases() {
        var testData = TestDataLoader.loadFixture("transfers");
        return Stream.of(
                arguments(Named.of("zero amount",
                        Map.of("fromAccountId", testData.at("/zeroAmount/fromAccountId").asText(),
                               "toAccountId",   testData.at("/zeroAmount/toAccountId").asText(),
                               "amount", 0))),
                arguments(Named.of("negative amount",
                        Map.of("fromAccountId", testData.at("/negativeAmount/fromAccountId").asText(),
                               "toAccountId",   testData.at("/negativeAmount/toAccountId").asText(),
                               "amount", testData.at("/negativeAmount/amount").asDouble()))),
                arguments(Named.of("missing fromAccountId",
                        Map.of("toAccountId", "acc-002", "amount", 50.00))),
                arguments(Named.of("missing toAccountId",
                        Map.of("fromAccountId", "acc-001", "amount", 50.00)))
        );
    }

    @ParameterizedTest(name = "{0} → 400")
    @MethodSource("invalidBodyCases")
    @DisplayName("Invalid transfer body returns 400")
    void shouldRejectInvalidTransfer(Object body) {
        transferClient.transferWith(customerToken, body).then().statusCode(400);
    }

    @Test
    @DisplayName("POST /transfers without token returns 401")
    void shouldRejectTransferWithoutAuth() {
        transferClient.transferRequiredFields(null, "acc-001", "acc-002", 50.00)
                .then().statusCode(401);
    }
}
