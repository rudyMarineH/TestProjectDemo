package org.taf.client;

import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.taf.model.KycStatus;
import org.taf.model.KycUpdateRequest;

public class AdminClient extends BaseClient {

    public AdminClient(String baseUrl, RequestSpecification spec) {
        super(baseUrl, spec);
    }

    public Response listCustomers(String token) {
        return request(token).when().get("/admin/customers");
    }

    public Response updateKyc(String token, String customerId, KycStatus kycStatus) {
        return updateKycWith(token, customerId, KycUpdateRequest.builder()
                .kycStatus(kycStatus.name().toLowerCase())
                .build());
    }

    public Response updateKycWith(String token, String customerId, Object body) {
        return request(token)
                .pathParam("id", customerId)
                .body(body)
                .when().patch("/admin/customers/{id}/kyc");
    }

    public Response freezeAccount(String token, String accountId) {
        return request(token).when().post("/admin/accounts/{id}/freeze", accountId);
    }

    public Response unfreezeAccount(String token, String accountId) {
        return request(token).when().post("/admin/accounts/{id}/unfreeze", accountId);
    }
}
