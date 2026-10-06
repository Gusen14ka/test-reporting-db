package org.example.tests;

import org.example.db.DbConnection;
import org.example.listeners.TestListener;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;


@Listeners(TestListener.class)
public abstract class BaseTest {
    @BeforeMethod(alwaysRun = true)
    protected void beforeMethod() {
    }

    @AfterSuite(alwaysRun = true)
    public void afterSuite() {
        DbConnection.close();
    }
}
