package org.taf.client;

import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.taf.model.AccountRequest;

import java.util.Map;

public class AccountClient extends BaseClient {

    public AccountClient(String baseUrl, RequestSpecification spec) {
        super(baseUrl, spec);
    }

    public Response list(String token) {
        return request(token).when().get("/accounts");
    }

    public Response getById(String token, String id) {
        return request(token).when().get("/accounts/{id}", id);
    }

    public Response getBalance(String token, String id) {
        return request(token).when().get("/accounts/{id}/balance", id);
    }

    public Response create(String token, String type) {
        return createWith(token, AccountRequest.builder()
                .type(type)
                .build());
    }

    public Response createWith(String token, Object body) {
        return request(token)
                .body(body)
                .when().post("/accounts");
    }

    public Response getTransactions(String token, String accountId) {
        return request(token).when().get("/accounts/{id}/transactions", accountId);
    }

    public Response getTransactions(String token, String accountId, Map<String, ?> params) {
        RequestSpecification req = request(token);
        params.forEach(req::queryParam);
        return req.when().get("/accounts/{id}/transactions", accountId);
    }
}
