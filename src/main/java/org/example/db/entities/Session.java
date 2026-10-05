package org.example.db.entities;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class Session {
    private Long id;
    private String sessionKey;
    private LocalDateTime createdTime;
    private Long buildNumber;

    public Session(String sessionKey, Long buildNumber) {
        this.sessionKey = sessionKey;
        this.buildNumber = buildNumber;
    }
}