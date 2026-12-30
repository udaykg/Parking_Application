package com.practice.automation.support;

import com.practice.automation.api.client.GarageApiClient;
import com.practice.automation.config.TestConfig;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/**
 * Supplies API clients, fixtures, and automatic data cleanup to API-based tests.
 */
public abstract class ApiTestSupport {

    protected GarageApiClient apiClient;
    protected GarageFixture fixture;
    private TestDataRegistry testData;

    /** Creates fresh API support objects before each test method. */
    @BeforeMethod(alwaysRun = true)
    protected void setUpApiSupport() {
        apiClient = new GarageApiClient(TestConfig.apiBaseUrl());
        testData = new TestDataRegistry(apiClient);
        fixture = new GarageFixture(apiClient, testData);
    }

    /** Removes resources registered by the completed test method. */
    @AfterMethod(alwaysRun = true)
    protected void cleanUpTestData() {
        if (testData != null) {
            testData.cleanUp();
        }
    }
}
