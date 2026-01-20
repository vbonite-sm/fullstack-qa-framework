package com.qa.tests.api;

import com.qa.api.ApiClient;
import com.qa.config.ConfigReader;
import io.qameta.allure.Allure;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;

import java.lang.reflect.Method;

public class BaseApiTest {

    protected static final Logger log = LogManager.getLogger(BaseApiTest.class);
    protected ApiClient apiClient;
    protected ConfigReader config;

    @BeforeClass
    public void setUpClass() {
        config = ConfigReader.getInstance();
        log.info("API Base URL: {}", config.getApiBaseUrl());
    }

    @BeforeMethod
    public void setUp(Method method) {
        apiClient = new ApiClient();
        log.info("Starting API test: {}", method.getName());
    }

    @AfterMethod
    public void tearDown(ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE) {
            log.error("API Test failed: {}", result.getName());
            log.error("Failure reason: {}", result.getThrowable().getMessage());
        }
        log.info("Finished API test: {} - Status: {}",
                result.getName(),
                result.getStatus() == ITestResult.SUCCESS ? "PASSED" : "FAILED");
    }

    protected void logResponse(Response response) {
        log.info("Response Status: {}", response.getStatusCode());
        log.info("Response Body: {}", response.getBody().asString());

        Allure.addAttachment("Response Status", String.valueOf(response.getStatusCode()));
        Allure.addAttachment("Response Body", response.getBody().asPrettyString());
    }
}