package org.example.data.schemas;

public record CommonConfigSchema(
        String baseUrl,
        int randomStringLength,
        int logBodyLimit,
        DataBaseSchema db,
        ReportSchema report,
        String browser,
        int mockTestLimitDuration
) {
}
