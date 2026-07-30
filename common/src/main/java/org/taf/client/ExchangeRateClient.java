package org.taf.client;

import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

public class ExchangeRateClient extends BaseClient {

    public ExchangeRateClient(String baseUrl, RequestSpecification spec) {
        super(baseUrl, spec);
    }

    public Response getRates() {
        return request().when().get("/exchange-rates");
    }

    public Response getRates(String base) {
        return request()
                .queryParam("base", base)
                .when().get("/exchange-rates");
    }
}
