package org.example.clients;

import io.restassured.common.mapper.TypeRef;
import org.example.api.ApiClient;
import org.example.api.ApiResponse;
import org.example.constants.MediaTypes;
import org.example.models.request.PostRequest;
import org.example.models.response.PostResponse;

import java.util.List;


public final class PostsApi extends ApiClient {

    private static final String POSTS = "/posts";
    private static final String POST_BY_ID = "/posts/{id}";

    public PostsApi(String baseUrl) {
        super(baseUrl, MediaTypes.JSON, MediaTypes.JSON);
    }

    public ApiResponse<List<PostResponse>> getAll() {
        return get(new TypeRef<>() {
        }, POSTS);
    }

    public ApiResponse<PostResponse> getById(int id) {
        return get(new TypeRef<>() {
        }, POST_BY_ID, id);
    }

    public ApiResponse<PostResponse> create(PostRequest post) {
        return post(new TypeRef<>() {
        }, POSTS, post);
    }
}
