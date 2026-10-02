package org.example.models.request;

public record PostRequest(
        Integer userId,
        String title,
        String body
) {
}
