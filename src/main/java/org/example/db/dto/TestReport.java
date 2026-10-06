package org.example.db.dto;

import lombok.NonNull;
import org.example.db.entities.TestStatus;

import java.time.LocalDateTime;


public record TestReport(
        @NonNull
        String name,
        TestStatus status,
        @NonNull
        String methodName,
        LocalDateTime startTime,
        LocalDateTime endTime
) {
}
