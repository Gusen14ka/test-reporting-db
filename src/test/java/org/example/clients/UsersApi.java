package org.example.clients;

import io.restassured.common.mapper.TypeRef;
import org.example.api.ApiClient;
import org.example.api.ApiResponse;
import org.example.constants.MediaTypes;
import org.example.models.response.UserResponse;

import java.util.List;


public final class UsersApi extends ApiClient {

    private static final String USERS = "/users";
    private static final String USER_BY_ID = USERS + "/{id}";

    public UsersApi(String baseUrl) {
        super(baseUrl, MediaTypes.JSON, MediaTypes.JSON);
    }

    public ApiResponse<List<UserResponse>> getAll() {
        return get(new TypeRef<>() {
        }, USERS);
    }

    public ApiResponse<UserResponse> getById(int id) {
        return get(new TypeRef<>() {
        }, USER_BY_ID, id);
    }
}
