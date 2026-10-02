package org.example.utils;

import org.example.logger.Log;

import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;


public final class ResourceUtils {
    private static final String LOG_NAME = "ResourceUtils";

    private ResourceUtils() {
    }

    public static Path getResourcePath(String resourcePath) {
        Log.write(LOG_NAME, "Getting resource path: %s".formatted(resourcePath));

        URL resource = Thread.currentThread().getContextClassLoader().getResource(resourcePath);

        if (resource == null) {
            throw new IllegalArgumentException(
                    "Resource not found: %s".formatted(resourcePath));
        }

        try {
            Path path = Path.of(resource.toURI());

            if (!Files.isRegularFile(path)) {
                throw new IllegalArgumentException(
                        "Resource is not a file: %s".formatted(resourcePath));
            }

            return path;
        } catch (URISyntaxException exception) {
            throw new IllegalArgumentException(
                    "Invalid resource path: %s".formatted(resourcePath), exception);
        }
    }
}
