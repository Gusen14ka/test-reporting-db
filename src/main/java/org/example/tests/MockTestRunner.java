package org.example.tests;

import org.example.data.ConfigManager;
import org.example.db.entities.TestStatus;
import org.example.utils.RandomUtils;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;


public final class MockTestRunner {
    private MockTestRunner() {
    }

    public static MockRunResult run() {
        TestStatus status = TestStatus.values()
                [RandomUtils.getRandomInt(0,TestStatus.values().length - 1)];
        LocalDateTime start = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        LocalDateTime end = start.plusSeconds(
                RandomUtils.getRandomInt(1,
                        ConfigManager.getInstance()
                                .getCustomConfigSchema()
                                .mockTestLimitDuration())
        );
        return new MockRunResult(status, start, end);
    }

    public record MockRunResult(
            TestStatus status,
            LocalDateTime startTime,
            LocalDateTime endTime
    ) {
    }
}
