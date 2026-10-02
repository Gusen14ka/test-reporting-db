package org.example.models.response;

public record PostResponse(
        Integer userId,
        Integer id,
        String title,
        String body
) {
}
