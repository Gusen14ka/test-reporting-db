package org.example.data.schemas;

public record CommonConfigSchema(
        String baseUrl,
        int randomStringLength,
        int logBodyLimit,
        String dbUrl,
        String dbUserKey,
        String dbPasswordKey
) {
}
