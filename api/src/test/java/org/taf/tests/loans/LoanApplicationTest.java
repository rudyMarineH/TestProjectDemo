package org.taf.tests.loans;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.BeforeEach;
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
import java.util.stream.StreamSupport;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@DisplayName("Loans - Application")
@Tag("loans")
class LoanApplicationTest extends BaseTest {

    private String token;

    @BeforeEach
    void loginAsCustomer() {
        token = loginAs("customer");
    }

    static Stream<Integer> validTerms() {
        JsonNode node = TestDataLoader.loadFixture("loans").get("validTerms");
        return StreamSupport.stream(node.spliterator(), false).map(JsonNode::asInt);
    }

    static Stream<Integer> invalidTerms() {
        JsonNode node = TestDataLoader.loadFixture("loans").get("invalidTerms");
        return StreamSupport.stream(node.spliterator(), false).map(JsonNode::asInt);
    }

    static Stream<Arguments> invalidAmounts() {
        int overMax = TestDataLoader.loadFixture("loans").get("overMaxAmount").asInt();
        return Stream.of(
                arguments(Named.of("zero",         0)),
                arguments(Named.of("negative",     -1000)),
                arguments(Named.of("exceeds max",  overMax))
        );
    }

    @ParameterizedTest(name = "termMonths={0} → 201")
    @MethodSource("validTerms")
    @DisplayName("Valid loan terms are accepted")
    void shouldApplyForLoanWithValidTerms(int termMonths) {
        loanClient.apply(token, 5000, termMonths)
                .then().statusCode(201)
                .body("id", notNullValue());
    }

    @ParameterizedTest(name = "termMonths={0} → 400")
    @MethodSource("invalidTerms")
    @DisplayName("Invalid loan terms are rejected")
    void shouldRejectInvalidTerm(int termMonths) {
        loanClient.apply(token, 5000, termMonths)
                .then().statusCode(400);
    }

    @ParameterizedTest(name = "amount={0} → 400")
    @MethodSource("invalidAmounts")
    @DisplayName("Invalid loan amount returns 400")
    void shouldRejectInvalidAmount(int amount) {
        loanClient.apply(token, amount, 24)
                .then().statusCode(400);
    }

    @Test
    @DisplayName("POST /loans without token returns 401")
    void shouldRejectLoanWithoutAuth() {
        loanClient.apply(null, 5000, 24)
                .then().statusCode(401);
    }
}
