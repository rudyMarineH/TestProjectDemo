package org.taf.tests.transfers;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.taf.base.BaseTest;
import org.taf.util.TestDataLoader;

import java.util.stream.Stream;

import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@DisplayName("Transfers - Happy Path")
@Tag("transfers")
class TransferHappyPathTest extends BaseTest {

    private String customerToken;
    private JsonNode transfers;

    @BeforeEach
    void setup() {
        transfers = TestDataLoader.loadFixture("transfers");
        customerToken = loginAs("customer");
    }

    static Stream<Arguments> transferCases() {
        return Stream.of(
                arguments(Named.of("own accounts", "ownAccounts")),
                arguments(Named.of("another user's account", "crossUser"))
        );
    }

    @ParameterizedTest(name = "{0} → 200/201")
    @MethodSource("transferCases")
    @DisplayName("Valid transfer succeeds")
    void shouldTransferSuccessfully(String fixtureKey) {
        JsonNode testData = transfers.get(fixtureKey);
        transferClient.transferWithOptional(customerToken,
                        testData.get("fromAccountId").asText(),
                        testData.get("toAccountId").asText(),
                        testData.get("amount").asDouble(),
                        testData.get("description").asText())
                .then().statusCode(anyOf(equalTo(200), equalTo(201)));
    }
}
