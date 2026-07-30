package org.taf.tests.loans;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.taf.base.BaseTest;
import org.taf.util.TestDataLoader;

import java.util.stream.Stream;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@DisplayName("Loans - Repayment")
@Tag("loans")
class LoanRepaymentTest extends BaseTest {

    private String token;
    private String loanId;
    private JsonNode users;

    @BeforeEach
    void loginAsCustomer() {
        users = TestDataLoader.loadFixture("users");
        token = loginAs("customer");
        loanId = users.at("/customer/loans/existing/id").asText();
    }

    static Stream<org.junit.jupiter.params.provider.Arguments> invalidAmounts() {
        return Stream.of(
                arguments(Named.of("zero",     0.0)),
                arguments(Named.of("negative", -100.0))
        );
    }

    @ParameterizedTest(name = "amount={0} → 400")
    @MethodSource("invalidAmounts")
    @DisplayName("Invalid repayment amount returns 400")
    void shouldRejectInvalidRepaymentAmount(double amount) {
        loanClient.repay(token, loanId, "acc-001", amount).then().statusCode(400);
    }

    @Test
    @DisplayName("Repay loan with valid amount returns 200")
    void shouldRepayLoan() {
        JsonNode loans = TestDataLoader.loadFixture("loans");
        JsonNode repayment = loans.get("repayment");
        loanClient.repay(token, loanId,
                        repayment.get("accountId").asText(),
                        repayment.get("amount").asDouble())
                .then().statusCode(200);
    }

    @Test
    @DisplayName("Repayment on nonexistent loan returns 404")
    void shouldRejectRepaymentOnNonexistentLoan() {
        loanClient.repay(token, "loan-999", "acc-001", 100.00)
                .then().statusCode(404);
    }

    @Test
    @DisplayName("POST /loans/:id/repay without token returns 401")
    void shouldRejectRepaymentWithoutAuth() {
        loanClient.repay(null, loanId, "acc-001", 100.00)
                .then().statusCode(401);
    }
}
