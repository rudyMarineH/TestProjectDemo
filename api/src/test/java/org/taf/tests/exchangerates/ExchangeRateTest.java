package org.taf.tests.exchangerates;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.taf.base.BaseTest;
import org.taf.util.TestDataLoader;

import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import static org.hamcrest.Matchers.*;

@DisplayName("Exchange Rates")
@Tag("exchange-rates")
class ExchangeRateTest extends BaseTest {

    static Stream<String> validCurrencies() {
        JsonNode node = TestDataLoader.loadFixture("exchange-rates").get("validCurrencies");
        return StreamSupport.stream(node.spliterator(), false).map(JsonNode::asText);
    }

    static Stream<String> invalidCurrencies() {
        JsonNode node = TestDataLoader.loadFixture("exchange-rates").get("invalidCurrencies");
        return StreamSupport.stream(node.spliterator(), false).map(JsonNode::asText);
    }

    @ParameterizedTest(name = "GET /exchange-rates?base={0} returns 200")
    @MethodSource("validCurrencies")
    @DisplayName("Valid currency base returns rates")
    void shouldReturnRatesForValidCurrency(String currency) {
        exchangeRateClient.getRates(currency)
                .then().statusCode(200)
                .body("rates", notNullValue());
    }

    @Test
    @DisplayName("Exchange rates endpoint is public (no auth required)")
    void shouldReturnRatesWithoutAuth() {
        exchangeRateClient.getRates("USD")
                .then().statusCode(200);
    }

    @ParameterizedTest(name = "GET /exchange-rates?base={0} returns 400")
    @MethodSource("invalidCurrencies")
    @DisplayName("Invalid currency base returns 400")
    void shouldRejectInvalidCurrency(String currency) {
        exchangeRateClient.getRates(currency)
                .then().statusCode(400);
    }

    @Test
    @DisplayName("Missing base parameter returns 400 or defaults to USD")
    void shouldHandleMissingBaseParam() {
        exchangeRateClient.getRates()
                .then().statusCode(anyOf(equalTo(200), equalTo(400)));
    }
}
