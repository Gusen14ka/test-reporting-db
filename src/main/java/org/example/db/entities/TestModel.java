package org.example.db.entities;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;


@Data
@NoArgsConstructor
public class TestModel implements Entity<Long> {
    private Long id;
    private String name;
    private Integer statusId;
    private String methodName;
    private Long projectId;
    private Long sessionId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String env;
    private String browser;
    private Long authorId;

    public TestModel(String name,
                     Integer statusId,
                     String methodName,
                     Long projectId,
                     Long sessionId,
                     LocalDateTime startTime,
                     LocalDateTime endTime,
                     String env,
                     String browser,
                     Long authorId) {
        this.name = name;
        this.statusId = statusId;
        this.methodName = methodName;
        this.projectId = projectId;
        this.sessionId = sessionId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.env = env;
        this.browser = browser;
        this.authorId = authorId;
    }

    public TestModel(TestModel other) {
        this.name = other.name;
        this.statusId = other.statusId;
        this.methodName = other.methodName;
        this.projectId = other.projectId;
        this.sessionId = other.sessionId;
        this.startTime = other.startTime;
        this.endTime = other.endTime;
        this.env = other.env;
        this.browser = other.browser;
        this.authorId = other.authorId;
    }
}
