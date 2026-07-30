package org.taf.client;

import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.taf.model.LoginRequest;

public class AuthClient extends BaseClient {

    public AuthClient(String baseUrl, RequestSpecification spec) {
        super(baseUrl, spec);
    }

    public Response login(String email, String password) {
        return loginWith(LoginRequest.builder()
                .email(email)
                .password(password)
                .build());
    }

    public Response loginWith(Object body) {
        return request()
                .body(body)
                .when().post("/auth/login");
    }

    public Response me(String token) {
        return request(token).when().get("/auth/me");
    }

    public Response logout(String token) {
        return request(token).when().post("/auth/logout");
    }
}
