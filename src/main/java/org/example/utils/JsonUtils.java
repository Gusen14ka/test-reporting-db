package org.example.utils;

import lombok.Getter;
import org.example.logger.Log;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;


public final class JsonUtils {
    private static final String LOG_NAME = "JsonUtils";

    @Getter
    private static final ObjectMapper objectMapper = new ObjectMapper();

    private JsonUtils() {
    }

    public static <T> T readFromFile(String path, Class<T> clazz) {
        Log.write(LOG_NAME, "Reading %s".formatted(path));
        try {
            return objectMapper.readValue(
                    ResourceUtils.getResourcePath(path).toFile(),
                    clazz
            );
        } catch (JacksonException exception) {
            throw new IllegalStateException(
                    "Failed to deserialize JSON file: %s".formatted(path),
                    exception
            );
        }
    }
}
