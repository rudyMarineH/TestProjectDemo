package org.taf.client;

import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.taf.model.TransferRequest;

public class TransferClient extends BaseClient {

    public TransferClient(String baseUrl, RequestSpecification spec) {
        super(baseUrl, spec);
    }

    public Response transferRequiredFields(String token, String fromAccountId, String toAccountId, double amount) {
        return transferWith(token, TransferRequest.builder()
                .fromAccountId(fromAccountId)
                .toAccountId(toAccountId)
                .amount(amount)
                .build());
    }

    public Response transferWithOptional(String token, String fromAccountId, String toAccountId, double amount, String description) {
        return transferWith(token, TransferRequest.builder()
                .fromAccountId(fromAccountId)
                .toAccountId(toAccountId)
                .amount(amount)
                .description(description)
                .build());
    }

    public Response transferWith(String token, Object body) {
        return request(token)
                .body(body)
                .when().post("/transfers");
    }
}
