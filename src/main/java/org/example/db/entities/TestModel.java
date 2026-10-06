package org.example.db.entities;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.db.annotations.Column;
import org.example.db.annotations.Id;
import org.example.db.annotations.Table;

import java.time.LocalDateTime;


@Data
@NoArgsConstructor
@Table(name = "test")
public class TestModel implements Entity<Long> {
    @Id
    @Column
    private Long id;

    @Column
    private String name;

    @Column(name = "status_id")
    private Integer statusId;

    @Column(name = "method_name")
    private String methodName;

    @Column(name = "project_id")
    private Long projectId;

    @Column(name = "session_id")
    private Long sessionId;

    @Column(name = "start_time")
    private LocalDateTime startTime;

    @Column(name = "end_time")
    private LocalDateTime endTime;

    @Column
    private String env;

    @Column
    private String browser;

    @Column(name = "author_id")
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
