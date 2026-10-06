package org.example.data;

import lombok.Getter;
import org.example.data.schemas.DataProcessingTestSchema;
import org.example.data.schemas.GetPostTestSchema;
import org.example.utils.JsonUtils;


public final class TestDataManager {
    private static final String TEST_DATA_TEMPLATE = "test-data%s";
    private static final String GET_POST_TEST_PATH = String.format(TEST_DATA_TEMPLATE, "/getPostTest.json");
    private static final String DATA_PROCESSING_TEST_PATH = String.format(TEST_DATA_TEMPLATE, "/dataProcessingTest.json");

    @Getter
    private static final TestDataManager instance = new TestDataManager();

    @Getter(lazy = true)
    private final GetPostTestSchema getPostTestSchema =
            JsonUtils.readFromFile(GET_POST_TEST_PATH, GetPostTestSchema.class);

    @Getter(lazy = true)
    private final DataProcessingTestSchema dataProcessingTestSchema =
            JsonUtils.readFromFile(DATA_PROCESSING_TEST_PATH, DataProcessingTestSchema.class);

    private TestDataManager() {
    }
}
