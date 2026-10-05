package org.example.listeners;

import org.example.db.dto.TestReport;
import org.example.db.entities.TestStatus;
import org.example.db.helpers.DbTestReporter;
import org.example.exceptions.DbException;
import org.example.logger.Log;
import org.example.logger.LogLevel;
import org.example.utils.TimeUtils;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.util.Optional;


public class TestListener implements ITestListener {
    private final static String LOG_NAME = "TestListener";
    @Override
    public void onTestSuccess(ITestResult result) {
        pushToDatabase(result, TestStatus.PASSED);
    }

    @Override
    public void onTestFailure(ITestResult result) {
        pushToDatabase(result, TestStatus.FAILED);
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        pushToDatabase(result, TestStatus.SKIPPED);
    }

    private void pushToDatabase(ITestResult result, TestStatus status) {
        String testName = Optional.ofNullable(result.getTestName())
                .orElse(result.getName());
        String methodName = result.getMethod().getQualifiedName();
        var startTime = TimeUtils.getFromMillis(result.getStartMillis());
        var endTime = TimeUtils.getFromMillis(result.getEndMillis());

        try {
            DbTestReporter.getInstance().report(new TestReport(
                    testName,
                    status,
                    methodName,
                    startTime,
                    endTime
            ));
        } catch (DbException exception) {
            Log.write(LogLevel.ERROR, LOG_NAME,
                    "Failed to report test result to database: %s"
                            .formatted(exception.getMessage())
            );

        }
    }
}
