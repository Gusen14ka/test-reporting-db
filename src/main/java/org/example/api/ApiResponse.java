package org.example.api;

import io.restassured.common.mapper.TypeRef;
import io.restassured.response.Response;
import lombok.Getter;


public final class ApiResponse<T> {
    private final Response raw;
    private final TypeRef<T> type;
    @Getter
    private final String name;

    ApiResponse(Response raw, TypeRef<T> type, String name) {
        this.raw = raw;
        this.type = type;
        this.name = name;
    }

    public int statusCode() {
        return raw.statusCode();
    }

    public String mimeType() {
        String contentType = raw.getHeader("Content-Type");
        return contentType == null ? null
                : contentType.split(";")[0].trim();
    }

    public String rawBody() {
        return raw.asString();
    }

    public T body() {
        return raw.as(type);
    }
}
