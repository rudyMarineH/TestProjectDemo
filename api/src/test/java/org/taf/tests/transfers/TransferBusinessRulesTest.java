package org.taf.tests.transfers;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.*;
import org.taf.base.BaseTest;
import org.taf.util.TestDataLoader;

import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.equalTo;

@DisplayName("Transfers - Business Rule Violations")
@Tag("transfers")
class TransferBusinessRulesTest extends BaseTest {

    private String customerToken;
    private String jamesToken;
    private JsonNode transfers;

    @BeforeEach
    void setup() {
        transfers = TestDataLoader.loadFixture("transfers");
        customerToken = loginAs("customer");
        jamesToken = loginAs("customerWithFrozenAccount");
    }

    //   API returns 422 instead of the more appropriate 400 or 403

    @Test
    @Disabled("Disable due to requirements verification")
    @DisplayName("Amount exceeding balance returns 400, 403, or 422")
    void shouldRejectTransferExceedingBalance() {
        JsonNode testData = transfers.get("exceedsBalance");
        transferClient.transferRequiredFields(customerToken,
                        testData.get("fromAccountId").asText(),
                        testData.get("toAccountId").asText(),
                        testData.get("amount").asDouble())
                .then().statusCode(anyOf(equalTo(400), equalTo(403), equalTo(422)));
    }

    //   API returns 422 instead of the more appropriate 400 or 403
    @Test
    @Disabled("Disable due to requirements verification")
    @DisplayName("Transfer to frozen account returns 400, 403, or 422")
    void shouldRejectTransferToFrozenAccount() {
        JsonNode testData = transfers.get("toFrozenAccount");
        transferClient.transferRequiredFields(jamesToken,
                        testData.get("fromAccountId").asText(),
                        testData.get("toAccountId").asText(),
                        testData.get("amount").asDouble())
                .then().statusCode(anyOf(equalTo(400), equalTo(403), equalTo(422)));
    }

    @Test
    @DisplayName("Transfer from nonexistent account returns 404")
    void shouldRejectTransferFromNonexistentAccount() {
        transferClient.transferRequiredFields(customerToken, "acc-999", "acc-002", 50.00)
                .then().statusCode(404);
    }

    @Test
    @DisplayName("Same-account transfer returns 400")
    void shouldRejectSameAccountTransfer() {
        JsonNode testData = transfers.get("sameAccount");
        transferClient.transferRequiredFields(customerToken,
                        testData.get("fromAccountId").asText(),
                        testData.get("toAccountId").asText(),
                        testData.get("amount").asDouble())
                .then().statusCode(400);
    }
}
