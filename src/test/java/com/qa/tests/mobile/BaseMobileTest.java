package com.qa.tests.mobile;

import com.qa.config.ConfigReader;
import com.qa.utils.MobileDriverFactory;
import io.appium.java_client.AppiumDriver;
import io.qameta.allure.Allure;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.testng.ITestResult;
import org.testng.annotations.*;

import java.io.ByteArrayInputStream;
import java.lang.reflect.Method;

public class BaseMobileTest {

    protected static final Logger log = LogManager.getLogger(BaseMobileTest.class);
    protected AppiumDriver driver;
    protected ConfigReader config;

    @Parameters({"platform"})
    @BeforeClass
    public void setUpClass(@Optional("android") String platform) {
        config = ConfigReader.getInstance();
        log.info("Setting up mobile test class for platform: {}", platform);
    }

    @Parameters({"platform"})
    @BeforeMethod
    public void setUp(@Optional("android") String platform, Method method) {
        log.info("Starting mobile test: {} on platform: {}", method.getName(), platform);
        driver = MobileDriverFactory.initializeDriver(platform);
    }

    @AfterMethod
    public void tearDown(ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE) {
            takeScreenshot(result.getName());
            log.error("Mobile test failed: {}", result.getName());
            log.error("Failure reason: {}", result.getThrowable().getMessage());
        }

        MobileDriverFactory.quitDriver();
        log.info("Finished mobile test: {} - Status: {}",
                result.getName(),
                result.getStatus() == ITestResult.SUCCESS ? "PASSED" : "FAILED");
    }

    protected void takeScreenshot(String testName) {
        try {
            byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Allure.addAttachment(testName + "_screenshot", "image/png",
                    new ByteArrayInputStream(screenshot), ".png");
            log.info("Screenshot captured for test: {}", testName);
        } catch (Exception e) {
            log.error("Failed to capture screenshot", e);
        }
    }
}
