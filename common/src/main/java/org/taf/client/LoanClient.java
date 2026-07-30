package org.taf.client;

import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.taf.model.LoanApplicationRequest;
import org.taf.model.LoanRepaymentRequest;

public class LoanClient extends BaseClient {

    public LoanClient(String baseUrl, RequestSpecification spec) {
        super(baseUrl, spec);
    }

    public Response list(String token) {
        return request(token).when().get("/loans");
    }

    public Response getById(String token, String id) {
        return request(token).when().get("/loans/{id}", id);
    }

    public Response apply(String token, int amount, int termMonths) {
        return request(token)
                .body(LoanApplicationRequest.builder()
                        .amount(amount)
                        .termMonths(termMonths)
                        .build())
                .when().post("/loans");
    }

    public Response repay(String token, String loanId, String accountId, double amount) {
        return request(token)
                .body(LoanRepaymentRequest.builder()
                        .accountId(accountId)
                        .amount(amount)
                        .build())
                .when().post("/loans/{id}/repay", loanId);
    }
}
