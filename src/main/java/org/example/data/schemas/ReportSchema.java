package org.example.data.schemas;

public record ReportSchema(
        String projectName,
        String authorName,
        String login,
        String email,
        String env,
        String buildNumberKey
) {
}
