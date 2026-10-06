package org.example.tests;

import org.example.data.TestDataManager;
import org.example.db.dao.TestDao;
import org.example.db.entities.TestModel;
import org.example.db.helpers.RunContext;
import org.example.logger.Log;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.util.ArrayList;
import java.util.List;


public class DataProcessingTest extends BaseTest {
    private static final String LOG_NAME = "Data Processing Test";
    private final List<TestModel> copiesTestModels = new ArrayList<>();

    @BeforeMethod
    public void copyTestsWithRepeatedDigits() {
        Log.write(LOG_NAME, "Preconditions are running");
        Log.write(LOG_NAME, "1. Find tests with repeated digits in Id in Db");
        TestDao testDao = new TestDao();
        List<TestModel> testsOrigin = testDao
                .findWithRepeatedDigitsInId(TestDataManager.getInstance()
                        .getDataProcessingTestSchema()
                        .testDataLimit()
                );
        Assert.assertFalse(testsOrigin.isEmpty(),
                "There are no tests with repeated digits in Id");

        Log.write(LOG_NAME, "2. Copy found tests and change their attributes");
        var context = RunContext.getInstance();
        for (TestModel testModel : testsOrigin) {
            var copy = new TestModel(testModel);
            copy.setProjectId(context.getProject().getId());
            copy.setAuthorId(context.getAuthor().getId());
            copiesTestModels.add(copy);
        }
        testDao.insertAll(copiesTestModels);

        SoftAssert softAssert = new SoftAssert();
        for (var test : copiesTestModels) {
            var testFromDb = testDao.findById(test.getId()).orElse(null);
            softAssert.assertEquals(
                    test,
                    testFromDb,
                    "Test (id=%d) was not inserted correctly".formatted(test.getId())
            );
        }
        softAssert.assertAll();
    }

    @Test
    public void testDataProcessing() {
        Log.write(LOG_NAME, "Test is running");
        Log.write(LOG_NAME, "1. Imitate found test running");
        SoftAssert softAssert = new SoftAssert();
        TestDao testDao = new TestDao();
        for (var test : copiesTestModels) {
            Log.write(LOG_NAME, "Running test with id %d".formatted(test.getId()));
            var result = MockTestRunner.run();
            test.setStatusId(result.status().getId());
            test.setStartTime(result.startTime());
            test.setEndTime(result.endTime());

            softAssert.assertEquals(
                    testDao.update(test),
                    1,
                    "Test (id=%d) was not updated".formatted(test.getId())
            );
            softAssert.assertEquals(
                    testDao.findById(test.getId()).orElse(null),
                    test,
                    "Test (id=%d) has unexpected data".formatted(test.getId())
            );
        }
        softAssert.assertAll();
    }

    @AfterMethod(alwaysRun = true)
    public void deleteCopies() {
        Log.write(LOG_NAME, "Postconditions are running");
        Log.write(LOG_NAME, "1. Delete modified tests from previous steps");
        if (copiesTestModels.isEmpty()) {
            return;
        }

        List<Long> ids = copiesTestModels.stream().map(TestModel::getId).toList();
        var testDao = new TestDao();
        int deleted = testDao.deleteByIds(ids);
        Assert.assertEquals(
                deleted,
                ids.size(),
                "Not all copies were deleted"
        );
        Assert.assertTrue(testDao.findByIds(ids).isEmpty(),
                "Copies still exist"
        );
        copiesTestModels.clear();
    }
}
