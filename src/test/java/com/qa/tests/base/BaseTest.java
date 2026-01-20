package com.qa.tests.base;

import com.qa.config.ConfigReader;
import com.qa.utils.DriverFactory;
import io.qameta.allure.Allure;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.*;

import java.io.ByteArrayInputStream;

public abstract class BaseTest {

    protected WebDriver driver;
    protected ConfigReader config;

    @BeforeSuite(alwaysRun = true)
    public void beforeSuite() {
        config = ConfigReader.getInstance();
        System.out.println("======== Test Suite Started ========");
        System.out.println("Browser: " + config.getBrowser());
    }

    @BeforeMethod(alwaysRun = true)
    @Parameters({"browser"})
    public void setUp(@Optional("") String browser) {
        // Ensure config is initialized (fixes issue when tests run in separate <test> blocks)
        if (config == null) {
            config = ConfigReader.getInstance();
        }
        
        if (browser != null && !browser.isEmpty()) {
            DriverFactory.initDriver(browser);
        } else {
            DriverFactory.initDriver();
        }
        driver = DriverFactory.getDriver();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE) {
            System.out.println("Test FAILED: " + result.getName());
            captureScreenshot(result.getName() + "_failure");
        } else if (result.getStatus() == ITestResult.SUCCESS) {
            System.out.println("Test PASSED: " + result.getName());
        } else if (result.getStatus() == ITestResult.SKIP) {
            System.out.println("Test SKIPPED: " + result.getName());
        }

        DriverFactory.quitDriver();
    }

    @AfterSuite(alwaysRun = true)
    public void afterSuite() {
        System.out.println("======== Test Suite Completed ========");
    }

    protected void captureScreenshot(String screenshotName) {
        try {
            if (driver != null) {
                byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
                Allure.addAttachment(screenshotName, new ByteArrayInputStream(screenshot));
            }
        } catch (Exception e) {
            System.out.println("Failed to capture screenshot: " + e.getMessage());
        }
    }

    protected WebDriver getDriver() {
        return driver;
    }

    protected String getWebBaseUrl() {
        return config.getWebBaseUrl();
    }

    protected String getApiBaseUrl() {
        return config.getApiBaseUrl();
    }
}