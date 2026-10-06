package org.example.db.mapping;

import org.example.logger.Log;
import org.example.utils.ResourceUtils;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;


public final class SqlLoader {
    private static final String LOG_NAME = "SqlLoader";
    private static final String SQL_ROOT = "sql%s";
    private static final Map<String, String> CACHE = new HashMap<>();

    private SqlLoader() {
    }

    public static String load(String path) {
        return CACHE.computeIfAbsent(path, SqlLoader::read);
    }

    private static String read(String path) {
        Log.write(LOG_NAME, "Reading %s".formatted(SQL_ROOT.formatted(path)));
        try {
            return Files.readString(ResourceUtils.getResourcePath(SQL_ROOT.formatted(path))).strip();
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read SQL file: " + path, e);
        }
    }
}
