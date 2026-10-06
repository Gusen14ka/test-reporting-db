package org.example.db.entities;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.data.ConfigManager;
import org.example.db.annotations.Column;
import org.example.db.annotations.Id;
import org.example.db.annotations.Table;
import org.example.logger.Log;
import org.example.logger.LogLevel;
import org.example.utils.EnvUtils;

import java.time.LocalDateTime;
import java.util.UUID;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "session")
public class Session implements Entity<Long> {
    private static final String LOG_NAME = "Session";

    @Id
    @Column
    private Long id;

    @Column(name = "session_key")
    private String sessionKey;

    @Column(name = "created_time", insertable = false)
    private LocalDateTime createdTime;

    @Column(name = "build_number")
    private Long buildNumber;

    public Session(String sessionKey, Long buildNumber) {
        this.sessionKey = sessionKey;
        this.buildNumber = buildNumber;
    }

    public static Session newRunSession() {
        long buildNumber = System.currentTimeMillis();
        String key = ConfigManager.getInstance().getCustomConfigSchema().report().buildNumberKey();
        if (key != null && !key.isBlank()) {
            try {
                buildNumber = EnvUtils.getEnv(key).map(Long::parseLong).orElseGet(System::currentTimeMillis);
            } catch (NumberFormatException exception) {
                buildNumber = System.currentTimeMillis();
                Log.write(LogLevel.ERROR, LOG_NAME,
                        "Failed to get build number from env variable '%s': %s"
                                .formatted(key, exception.getMessage())
                );
            }
        }
        return new Session(
                UUID.randomUUID().toString(),
                buildNumber
        );
    }
}
