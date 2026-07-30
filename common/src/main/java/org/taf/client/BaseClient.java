package org.taf.client;

import io.restassured.specification.RequestSpecification;

import static io.restassured.RestAssured.given;

abstract class BaseClient {

    private final String baseUrl;
    private final RequestSpecification spec;

    protected BaseClient(String baseUrl, RequestSpecification spec) {
        this.baseUrl = baseUrl;
        this.spec = spec;
    }

    protected RequestSpecification request() {
        return given().spec(spec).baseUri(baseUrl);
    }

    protected RequestSpecification request(String token) {
        RequestSpecification req = given().spec(spec).baseUri(baseUrl);
        if (token != null) {
            req = req.header("Authorization", "Bearer " + token);
        }
        return req;
    }
}
