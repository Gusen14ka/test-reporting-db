package org.example.data;

import lombok.Getter;
import org.example.data.schemas.CommonConfigSchema;
import org.example.utils.JsonUtils;


@Getter
public final class ConfigManager {
    private static final String FILE_NAME = "config.json";

    @Getter
    private static final ConfigManager instance = new ConfigManager();

    private final CommonConfigSchema customConfigSchema =
            JsonUtils.readFromFile(FILE_NAME, CommonConfigSchema.class);

    private ConfigManager() {
    }
}
