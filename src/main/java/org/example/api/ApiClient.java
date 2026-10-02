package org.example.api;

import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.common.mapper.TypeRef;
import io.restassured.config.ObjectMapperConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.specification.RequestSpecification;
import org.example.filters.ApiLoggingFilter;
import org.example.utils.JsonUtils;


public abstract class ApiClient {
    private final RequestSpecification requestSpec;

    protected ApiClient(String baseUrl, String mediaTypeResponse, String mediaTypeRequest) {
        this.requestSpec = new RequestSpecBuilder()
                .setBaseUri(baseUrl)
                .setAccept(mediaTypeResponse)
                .setContentType(mediaTypeRequest)
                .setConfig(RestAssuredConfig.config().objectMapperConfig(
                        ObjectMapperConfig.objectMapperConfig()
                                .jackson3ObjectMapperFactory(
                                        (type, charset) -> JsonUtils.getObjectMapper()
                                )
                ))
                .addFilter(new ApiLoggingFilter())
                .build();
    }

    protected <T> ApiResponse<T> get(TypeRef<T> type, String path, Object... params) {
        return new ApiResponse<>(RestAssured.given(requestSpec)
                .get(path, params), type, "GET " + path);
    }

    protected <T> ApiResponse<T> post(TypeRef<T> type, String path, Object body, Object... params) {
        return new ApiResponse<>(RestAssured.given(requestSpec)
                .body(body).post(path, params), type, "POST " + path);
    }
}
