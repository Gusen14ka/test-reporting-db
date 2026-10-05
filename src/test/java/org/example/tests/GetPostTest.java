package org.example.tests;

import org.example.api.ApiResponse;
import org.example.clients.PostsApi;
import org.example.clients.UsersApi;
import org.example.constants.MediaTypes;
import org.example.data.ConfigManager;
import org.example.data.TestDataManager;
import org.example.data.schemas.GetPostTestSchema;
import org.example.listeners.TestListener;
import org.example.logger.Log;
import org.example.models.request.PostRequest;
import org.example.models.response.PostResponse;
import org.example.models.response.UserResponse;
import org.example.utils.RandomUtils;
import org.testng.Assert;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.net.HttpURLConnection;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;


@Listeners(TestListener.class)
public class GetPostTest extends BaseTest {
    private static final String LOG_NAME = "Get Post Test";

    @Test
    public void testGetPost() {
        Log.write(LOG_NAME, "Starting test");
        Log.write(LOG_NAME, "Step 1: Get all posts");
        String baseUrl = ConfigManager.getInstance().getCustomConfigSchema().baseUrl();
        PostsApi postsApi = new PostsApi(baseUrl);
        ApiResponse<List<PostResponse>> postsResponse = postsApi.getAll();
        Assert.assertEquals(postsResponse.statusCode(),
                HttpURLConnection.HTTP_OK,
                "Response to %s has unexpected status code".formatted(postsResponse.getName())
        );
        Assert.assertEquals(postsResponse.mimeType(),
                MediaTypes.JSON,
                "Response to %s is not in JSON format".formatted(postsResponse.getName())
        );

        List<PostResponse> posts = postsResponse.body();
        Assert.assertFalse(posts.isEmpty(),
                "%s returned no posts".formatted(postsResponse.getName())
        );
        Assert.assertEquals(
                posts,
                posts.stream()
                        .sorted(Comparator.comparingInt(PostResponse::id))
                        .toList(),
                "Posts from %s are not sorted by id in ascending order".formatted(postsResponse.getName())
        );

        Log.write(LOG_NAME, "Step 2: Get post by id");
        GetPostTestSchema testData = TestDataManager.getInstance()
                .getGetPostTestSchema();
        ApiResponse<PostResponse> postByIdResponse = postsApi.getById(testData.idForPositiveGet());
        Assert.assertEquals(
                postByIdResponse.statusCode(),
                HttpURLConnection.HTTP_OK,
                "Response to %s has unexpected status code".formatted(postByIdResponse.getName())
        );

        PostResponse postById = postByIdResponse.body();
        SoftAssert softAssert = new SoftAssert();
        softAssert.assertEquals(
                postById.userId(),
                testData.userIdForPositiveGet(),
                "Post from %s belongs to a different user".formatted(postByIdResponse.getName())
        );
        softAssert.assertEquals(
                postById.id(),
                testData.idForPositiveGet(),
                "%s returned a different post than requested".formatted(postByIdResponse.getName())
        );
        softAssert.assertFalse(
                postById.title() == null || postById.title().isBlank(),
                "Post from %s has no title".formatted(postByIdResponse.getName())
        );
        softAssert.assertFalse(
                postById.body() == null || postById.body().isBlank(),
                "Post from %s has no text".formatted(postByIdResponse.getName())
        );
        softAssert.assertAll();

        Log.write(LOG_NAME, "Step 3: Get non-existing post");
        ApiResponse<PostResponse> postByIdNegativeResponse = postsApi.getById(testData.idForNegativeGet());
        Assert.assertEquals(
                postByIdNegativeResponse.statusCode(),
                HttpURLConnection.HTTP_NOT_FOUND,
                "Response to %s for a non-existing post has unexpected status code".formatted(postByIdNegativeResponse.getName())
        );
        Assert.assertEquals(postByIdNegativeResponse.rawBody().strip(), "{}",
                "Response to %s for a non-existing post is not empty".formatted(postByIdNegativeResponse.getName())
        );

        Log.write(LOG_NAME, "Step 4: Create a new post");
        String title = RandomUtils.generateString();
        String body = RandomUtils.generateString();
        PostRequest request = new PostRequest(
                testData.userIdForPost(),
                title,
                body
        );
        ApiResponse<PostResponse> postCreateResponse = postsApi.create(request);
        Assert.assertEquals(
                postCreateResponse.statusCode(),
                HttpURLConnection.HTTP_CREATED,
                "Response to %s has unexpected status code".formatted(postCreateResponse.getName())
        );

        PostResponse postCreate = postCreateResponse.body();
        softAssert.assertEquals(
                postCreate.userId(),
                request.userId(),
                "Post created via %s belongs to a different user than sent".formatted(postCreateResponse.getName())
        );
        softAssert.assertEquals(
                postCreate.title(),
                request.title(),
                "Post created via %s has a different title than sent".formatted(postCreateResponse.getName())
        );
        softAssert.assertEquals(
                postCreate.body(),
                request.body(),
                "Post created via %s has a different text than sent".formatted(postCreateResponse.getName())
        );
        softAssert.assertNotNull(
                postCreate.id(),
                "Post created via %s has no id".formatted(postCreateResponse.getName())
        );
        softAssert.assertAll();

        Log.write(LOG_NAME, "Step 5: Get all users");
        UsersApi usersApi = new UsersApi(baseUrl);
        ApiResponse<List<UserResponse>> usersResponse = usersApi.getAll();
        Assert.assertEquals(
                usersResponse.statusCode(),
                HttpURLConnection.HTTP_OK,
                "Response to %s has unexpected status code".formatted(usersResponse.getName())
        );
        Assert.assertEquals(
                usersResponse.mimeType(),
                MediaTypes.JSON,
                "Response to %s is not in JSON format".formatted(usersResponse.getName())
        );

        UserResponse userReference = testData.userResponse();
        List<UserResponse> users = usersResponse.body();
        users = users.stream()
                .filter(u -> Objects.equals(u.id(), userReference.id()))
                .toList();
        Assert.assertEquals(users.size(), 1,
                "User with id %d is missing or duplicated in %s".formatted(userReference.id(), usersResponse.getName())
        );
        UserResponse user = users.getFirst();
        Assert.assertEquals(
                user,
                userReference,
                "User data from %s does not match expected".formatted(usersResponse.getName())
        );

        Log.write(LOG_NAME, "Step 6: Get user by id");
        ApiResponse<UserResponse> userByIdResponse = usersApi.getById(userReference.id());
        Assert.assertEquals(
                userByIdResponse.statusCode(),
                HttpURLConnection.HTTP_OK,
                "Response to %s has unexpected status code".formatted(userByIdResponse.getName())
        );

        UserResponse userById = userByIdResponse.body();
        Assert.assertEquals(
                userById,
                userReference,
                "User data from %s does not match expected".formatted(userByIdResponse.getName())
        );
    }
}
