package org.taf.client;

import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.taf.model.CardSpendRequest;

public class CardClient extends BaseClient {

    public CardClient(String baseUrl, RequestSpecification spec) {
        super(baseUrl, spec);
    }

    public Response list(String token) {
        return request(token).when().get("/cards");
    }

    public Response getById(String token, String id) {
        return request(token).when().get("/cards/{id}", id);
    }

    public Response block(String token, String id) {
        return request(token).when().post("/cards/{id}/block", id);
    }

    public Response unblock(String token, String id) {
        return request(token).when().post("/cards/{id}/unblock", id);
    }

    public Response spend(String token, String id, double amount, String merchant, String currency) {
        return request(token)
                .body(CardSpendRequest.builder()
                        .amount(amount)
                        .merchant(merchant)
                        .currency(currency)
                        .build())
                .when().post("/cards/{id}/spend", id);
    }
}
