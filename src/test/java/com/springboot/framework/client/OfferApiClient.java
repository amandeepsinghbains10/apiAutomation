package com.springboot.framework.client;

import com.springboot.framework.model.ApiResponsePayload;
import com.springboot.framework.model.ApplyOfferRequestPayload;
import com.springboot.framework.model.ApplyOfferResponsePayload;
import com.springboot.framework.model.OfferRequestPayload;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

public class OfferApiClient {

    private final RequestSpecification appSpec;

    public OfferApiClient(RequestSpecification appSpec) {
        this.appSpec = appSpec;
    }

    public ApiResponsePayload createOffer(OfferRequestPayload offerRequestPayload) {
        Response response = RestAssured.given()
                .spec(appSpec)
                .body(offerRequestPayload)
                .when()
                .post("/api/v1/offer");
        ensureSuccess(response, "create offer");
        return response.as(ApiResponsePayload.class);
    }

    public ApplyOfferResponsePayload applyOffer(ApplyOfferRequestPayload applyOfferRequestPayload) {
        Response response = RestAssured.given()
                .spec(appSpec)
                .body(applyOfferRequestPayload)
                .when()
                .post("/api/v1/cart/apply_offer");
        ensureSuccess(response, "apply offer");
        return response.as(ApplyOfferResponsePayload.class);
    }

    private void ensureSuccess(Response response, String action) {
        int statusCode = response.statusCode();
        if (statusCode < 200 || statusCode >= 300) {
            throw new IllegalStateException("Failed to " + action + ". Status: " + statusCode
                    + ", response: " + response.asString());
        }
    }
}
