package org.example.utils;

import java.time.Instant;
import java.time.LocalDateTime;


public final class TimeUtils {
    private TimeUtils() {
    }

    public static LocalDateTime getFromMillis(long millis) {
        return Instant.ofEpochMilli(millis).atZone(java.time.ZoneId.systemDefault()).toLocalDateTime();
    }
}
