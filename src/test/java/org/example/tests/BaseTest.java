package org.example.tests;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;


public abstract class BaseTest {
    @BeforeMethod(alwaysRun = true)
    protected void beforeMethod() {
    }

    @AfterMethod(alwaysRun = true)
    public void afterTest() {
    }
}
