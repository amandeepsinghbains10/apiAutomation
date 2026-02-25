package com.springboot.framework.spec;

import com.springboot.framework.config.TestProperties;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

public final class ApiSpecFactory {

    private ApiSpecFactory() {
    }

    public static RequestSpecification appSpec() {
        return new RequestSpecBuilder()
                .setBaseUri(TestProperties.getRequired("app.base.url"))
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .build();
    }

    public static RequestSpecification mockSpec() {
        return new RequestSpecBuilder()
                .setBaseUri(TestProperties.getRequired("mock.base.url"))
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .build();
    }
}
