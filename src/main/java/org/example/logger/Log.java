package org.example.logger;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public final class Log {
    private static final Logger logger = LoggerFactory.getLogger("MyAutomationFramework");

    private Log() {
    }

    public static void write(LogLevel level, String name, String message) {
        level.write(logger, "[%s] [%s]".formatted(name, message));
    }

    public static void write(String name, String message) {
        write(LogLevel.INFO, name, message);
    }
}
