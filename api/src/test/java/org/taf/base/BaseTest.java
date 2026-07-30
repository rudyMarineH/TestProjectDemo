package org.taf.base;

import com.fasterxml.jackson.databind.JsonNode;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.taf.client.AccountClient;
import org.taf.client.AdminClient;
import org.taf.client.AuthClient;
import org.taf.client.CardClient;
import org.taf.client.ExchangeRateClient;
import org.taf.client.LoanClient;
import org.taf.client.TransferClient;
import org.taf.config.ApiConfig;
import org.taf.util.TestDataLoader;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static io.restassured.RestAssured.given;

@SpringBootTest(classes = ApiConfig.class)
public abstract class BaseTest {

    @Value("${api.base-url}")
    protected String baseUrl;

    protected RequestSpecification spec;

    protected AuthClient authClient;
    protected AccountClient accountClient;
    protected TransferClient transferClient;
    protected CardClient cardClient;
    protected LoanClient loanClient;
    protected AdminClient adminClient;
    protected ExchangeRateClient exchangeRateClient;

    private static final Map<String, String> tokenCache = new ConcurrentHashMap<>();

    @BeforeEach
    void setUp() {
        spec = given()
                .contentType(ContentType.JSON)
                .accept("application/json")
                .filter(new RequestLoggingFilter())
                .filter(new ResponseLoggingFilter());

        authClient        = new AuthClient(baseUrl, spec);
        accountClient     = new AccountClient(baseUrl, spec);
        transferClient    = new TransferClient(baseUrl, spec);
        cardClient        = new CardClient(baseUrl, spec);
        loanClient        = new LoanClient(baseUrl, spec);
        adminClient       = new AdminClient(baseUrl, spec);
        exchangeRateClient = new ExchangeRateClient(baseUrl, spec);
    }

    protected String loginAs(String userKey) {
        return tokenCache.computeIfAbsent(userKey, this::freshLoginAs);
    }

    protected String freshLoginAs(String userKey) {
        JsonNode user = TestDataLoader.loadFixture("users").get(userKey);
        return authClient.login(user.get("email").asText(), user.get("password").asText())
                .then().statusCode(200).extract().path("token");
    }

}
