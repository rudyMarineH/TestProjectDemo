package org.taf.tests.loans;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.taf.base.BaseTest;
import org.taf.util.TestDataLoader;

import static org.hamcrest.Matchers.*;

@DisplayName("Loans - List & Get")
@Tag("loans")
class LoanListTest extends BaseTest {

    private String token;
    private JsonNode users;

    @BeforeEach
    void loginAsCustomer() {
        users = TestDataLoader.loadFixture("users");
        token = loginAs("customer");
    }

    @Test
    @DisplayName("GET /loans returns own loans")
    void shouldListOwnLoans() {
        String loanId = users.at("/customer/loans/existing/id").asText();
        loanClient.list(token)
                .then().statusCode(200)
                .body("data.id", hasItem(loanId));
    }

    @Test
    @DisplayName("GET /loans/:id returns loan details")
    void shouldGetLoanById() {
        String loanId = users.at("/customer/loans/existing/id").asText();
        int principal = users.at("/customer/loans/existing/principal").asInt();
        loanClient.getById(token, loanId)
                .then().statusCode(200)
                .body("id", equalTo(loanId))
                .body("principalAmount", equalTo(principal));
    }

    @Test
    @DisplayName("GET /loans/nonexistent returns 404")
    void shouldReturn404ForNonexistentLoan() {
        loanClient.getById(token, "loan-999")
                .then().statusCode(404);
    }

    @Test
    @DisplayName("GET /loans without token returns 401")
    void shouldRejectUnauthenticatedLoanList() {
        loanClient.list(null)
                .then().statusCode(401);
    }
}
