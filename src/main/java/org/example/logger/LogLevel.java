package org.example.logger;

import org.slf4j.Logger;

import java.util.function.BiConsumer;


public enum LogLevel {
    DEBUG(Logger::debug),
    INFO(Logger::info),
    WARN(Logger::warn),
    ERROR(Logger::error);

    private final BiConsumer<Logger, String> consumer;

    LogLevel(BiConsumer<Logger, String> log) {
        this.consumer = log;
    }

    public void write(Logger logger, String message) {
        consumer.accept(logger, message);
    }
}
