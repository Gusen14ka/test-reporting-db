package org.example.data.schemas;

import org.example.models.response.UserResponse;


public record GetPostTestSchema(
        Integer idForPositiveGet,
        Integer userIdForPositiveGet,
        Integer idForNegativeGet,
        Integer userIdForPost,
        UserResponse userResponse
) {
}
