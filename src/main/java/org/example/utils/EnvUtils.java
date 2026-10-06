package org.example.utils;

import org.example.logger.Log;
import org.example.logger.LogLevel;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Optional;


public final class EnvUtils {
    private static final String LOG_NAME = "EnvUtils";
    private static final String HOST_NAME_KEY_WIN = "COMPUTERNAME";
    private static final String HOST_NAME_KEY_LINUX = "HOSTNAME";

    private EnvUtils() {
    }

    public static String getHostName() {
        return Optional.ofNullable(System.getenv(HOST_NAME_KEY_WIN))
                .or(() -> Optional.ofNullable(System.getenv(HOST_NAME_KEY_LINUX)))
                .or(() -> {
                    try {
                        return Optional.ofNullable(InetAddress.getLocalHost().getHostName());
                    } catch (UnknownHostException exception) {
                        Log.write(LogLevel.ERROR, LOG_NAME,
                                "Failed to get host name: %s".formatted(exception.getMessage()));
                        return Optional.empty();
                    }
                })
                .orElse("unknown-host");
    }

    public static Optional<String> getEnv(String env) {
        return Optional.ofNullable(System.getenv(env));
    }
}
