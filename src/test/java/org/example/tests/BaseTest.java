package org.example.tests;

import org.example.db.DbConnection;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;


public abstract class BaseTest {
    @BeforeMethod(alwaysRun = true)
    protected void beforeMethod() {
    }

    @AfterSuite(alwaysRun = true)
    public void afterSuit() {
        DbConnection.close();
    }
}
