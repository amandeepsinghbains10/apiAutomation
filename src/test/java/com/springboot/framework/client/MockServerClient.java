package com.springboot.framework.client;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class MockServerClient {

    private final RequestSpecification mockSpec;

    public MockServerClient(RequestSpecification mockSpec) {
        this.mockSpec = mockSpec;
    }

    public void clearUserSegmentMocks() {
        Map<String, Object> clearRequest = new LinkedHashMap<>();
        clearRequest.put("path", "/api/v1/user_segment");

        Response response = RestAssured.given()
                .spec(mockSpec)
                .body(clearRequest)
                .when()
                .put("/mockserver/clear");

        ensureSuccess(response, "clear user segment mocks");
    }

    public void mockUserSegment(int userId, String segment) {
        Map<String, Object> requestMatcher = new LinkedHashMap<>();
        requestMatcher.put("method", "GET");
        requestMatcher.put("path", "/api/v1/user_segment");
        requestMatcher.put("queryStringParameters",
                Collections.singletonMap("user_id", Collections.singletonList(String.valueOf(userId))));

        Map<String, Object> contentTypeHeader = new LinkedHashMap<>();
        contentTypeHeader.put("name", "Content-Type");
        contentTypeHeader.put("values", Collections.singletonList("application/json"));

        Map<String, Object> responseBody = new LinkedHashMap<>();
        responseBody.put("statusCode", 200);
        responseBody.put("headers", Collections.singletonList(contentTypeHeader));
        responseBody.put("body", String.format("{\"segment\":\"%s\"}", segment));

        Map<String, Object> expectation = new LinkedHashMap<>();
        expectation.put("httpRequest", requestMatcher);
        expectation.put("httpResponse", responseBody);

        Response response = RestAssured.given()
                .spec(mockSpec)
                .body(expectation)
                .when()
                .put("/mockserver/expectation");

        ensureSuccess(response, "create mock expectation");
    }

    private void ensureSuccess(Response response, String action) {
        int statusCode = response.statusCode();
        if (statusCode < 200 || statusCode >= 300) {
            throw new IllegalStateException("Failed to " + action + ". Status: " + statusCode
                    + ", response: " + response.asString());
        }
    }
}
