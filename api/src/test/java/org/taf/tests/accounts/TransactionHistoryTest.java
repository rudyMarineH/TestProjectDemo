package org.taf.tests.accounts;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.taf.base.BaseTest;
import org.taf.util.TestDataLoader;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Accounts - Transaction History")
@Tag("accounts")
@Tag("transactions")
class TransactionHistoryTest extends BaseTest {

    private String token;
    private String accountId;

    @BeforeEach
    void loginAsCustomer() {
        JsonNode users = TestDataLoader.loadFixture("users");
        token = loginAs("customer");
        accountId = users.at("/customer/accounts/checking/id").asText();
    }

    @Test
    @DisplayName("GET /accounts/:id/transactions returns list")
    void shouldListTransactionsForAccount() {
        accountClient.getTransactions(token, accountId)
                .then().statusCode(200)
                .body("data", instanceOf(List.class));
    }

    @ParameterizedTest(name = "type={0} → all returned items match")
    @ValueSource(strings = {"credit", "debit"})
    @DisplayName("Filter by type returns only matching transactions")
    void shouldFilterByType(String type) {
        accountClient.getTransactions(token, accountId, Map.of("type", type))
                .then().statusCode(200)
                .body("data.type", everyItem(equalTo(type)));
    }

    @ParameterizedTest(name = "category={0} → all returned items match")
    @ValueSource(strings = {"income", "transfer", "card_payment", "loan_repayment", "housing"})
    @DisplayName("Filter by category returns only matching transactions")
    void shouldFilterByCategory(String category) {
        accountClient.getTransactions(token, accountId, Map.of("category", category))
                .then().statusCode(200)
                .body("data.category", everyItem(equalTo(category)));
    }

    static Stream<Arguments> dateRangeCases() {
        return Stream.of(
                Arguments.of("2024-01-01", "2024-12-31"),
                Arguments.of("2026-01-01", "2026-12-31"),
                Arguments.of("2024-03-01", "2024-03-31")
        );
    }

    @ParameterizedTest(name = "from={0} to={1}")
    @MethodSource("dateRangeCases")
    @DisplayName("Filter by date range returns only transactions within bounds")
    void shouldFilterByDateRange(String from, String to) {
        List<String> dates = accountClient.getTransactions(token, accountId, Map.of("from", from, "to", to))
                .then().statusCode(200)
                .extract().jsonPath().getList("data.createdAt");

        if (dates != null) {
            dates.forEach(date ->
                assertTrue(date.compareTo(from) >= 0 && date.compareTo(to + "T") <= 0,
                        "Date " + date + " is outside [" + from + ", " + to + "]"));
        }
    }

    @ParameterizedTest(name = "sort={0} → results in expected order")
    @ValueSource(strings = {"date_asc", "date_desc"})
    @DisplayName("Sort by date returns results in correct order")
    void shouldSortByDate(String sort) {
        List<String> dates = accountClient.getTransactions(token, accountId, Map.of("sort", sort))
                .then().statusCode(200)
                .extract().jsonPath().getList("data.createdAt");

        if (dates != null && dates.size() > 1) {
            String first = dates.get(0);
            String last  = dates.get(dates.size() - 1);
            if (sort.endsWith("asc")) {
                assertTrue(first.compareTo(last) <= 0, "Expected ascending order");
            } else {
                assertTrue(first.compareTo(last) >= 0, "Expected descending order");
            }
        }
    }

    @ParameterizedTest(name = "limit={0} → at most {0} items returned")
    @ValueSource(ints = {1, 2, 5})
    @DisplayName("Pagination limit is respected")
    void shouldRespectPageLimit(int limit) {
        accountClient.getTransactions(token, accountId, Map.of("page", 1, "limit", limit))
                .then().statusCode(200)
                .body("data.size()", lessThanOrEqualTo(limit));
    }

    @Test
    @DisplayName("Transactions for nonexistent account returns 404")
    void shouldReturn404ForNonexistentAccountTransactions() {
        accountClient.getTransactions(token, "acc-999")
                .then().statusCode(404);
    }
}
