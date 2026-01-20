package com.qa.utils;

import com.qa.config.ConfigReader;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.MutableCapabilities;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

public class MobileDriverFactory {

    private static final Logger log = LogManager.getLogger(MobileDriverFactory.class);
    private static final ThreadLocal<AppiumDriver> driverThreadLocal = new ThreadLocal<>();

    public static AppiumDriver initializeDriver(String platform) {
        ConfigReader config = ConfigReader.getInstance();
        
        if (config.useBrowserStack()) {
            return createBrowserStackDriver(platform, config);
        }
        return createLocalDriver(platform, config);
    }

    private static AppiumDriver createLocalDriver(String platform, ConfigReader config) {
        AppiumDriver driver;

        try {
            URL appiumServerUrl = new URL(config.getAppiumServerUrl());

            if ("android".equalsIgnoreCase(platform)) {
                driver = createAndroidDriver(appiumServerUrl, config);
            } else if ("ios".equalsIgnoreCase(platform)) {
                driver = createIOSDriver(appiumServerUrl, config);
            } else {
                throw new IllegalArgumentException("Unsupported platform: " + platform);
            }

            driver.manage().timeouts().implicitlyWait(
                    Duration.ofSeconds(config.getImplicitWait()));

            driverThreadLocal.set(driver);
            log.info("Local mobile driver initialized for platform: {}", platform);

            return driver;

        } catch (MalformedURLException e) {
            log.error("Invalid Appium server URL", e);
            throw new RuntimeException("Failed to create Appium driver", e);
        }
    }

    private static AppiumDriver createBrowserStackDriver(String platform, ConfigReader config) {
        try {
            String browserStackUrl = String.format(
                    "https://%s:%s@hub-cloud.browserstack.com/wd/hub",
                    config.getBrowserStackUsername(),
                    config.getBrowserStackAccessKey());

            MutableCapabilities capabilities = new MutableCapabilities();
            
            Map<String, Object> bstackOptions = new HashMap<>();
            bstackOptions.put("projectName", config.getBrowserStackProjectName());
            bstackOptions.put("buildName", config.getBrowserStackBuildName());
            bstackOptions.put("sessionName", platform + " Test");
            bstackOptions.put("debug", "true");
            bstackOptions.put("networkLogs", "true");

            if ("android".equalsIgnoreCase(platform)) {
                capabilities.setCapability("platformName", "android");
                capabilities.setCapability("appium:deviceName", config.getBrowserStackAndroidDevice());
                capabilities.setCapability("appium:platformVersion", config.getBrowserStackAndroidVersion());
                capabilities.setCapability("appium:app", config.getBrowserStackAndroidApp());
                capabilities.setCapability("appium:automationName", "UiAutomator2");
            } else if ("ios".equalsIgnoreCase(platform)) {
                capabilities.setCapability("platformName", "ios");
                capabilities.setCapability("appium:deviceName", config.getBrowserStackIOSDevice());
                capabilities.setCapability("appium:platformVersion", config.getBrowserStackIOSVersion());
                capabilities.setCapability("appium:app", config.getBrowserStackIOSApp());
                capabilities.setCapability("appium:automationName", "XCUITest");
            }

            capabilities.setCapability("bstack:options", bstackOptions);

            URL url = new URL(browserStackUrl);
            AppiumDriver driver;
            
            if ("android".equalsIgnoreCase(platform)) {
                driver = new AndroidDriver(url, capabilities);
            } else {
                driver = new IOSDriver(url, capabilities);
            }

            driver.manage().timeouts().implicitlyWait(
                    Duration.ofSeconds(config.getImplicitWait()));

            driverThreadLocal.set(driver);
            log.info("BrowserStack driver initialized for platform: {}", platform);

            return driver;

        } catch (MalformedURLException e) {
            log.error("Invalid BrowserStack URL", e);
            throw new RuntimeException("Failed to create BrowserStack driver", e);
        }
    }

    private static AndroidDriver createAndroidDriver(URL serverUrl, ConfigReader config) {
        UiAutomator2Options options = new UiAutomator2Options();

        options.setPlatformName("Android");
        options.setDeviceName(config.getAndroidDeviceName());
        options.setPlatformVersion(config.getAndroidPlatformVersion());
        options.setAutomationName("UiAutomator2");

        // App configuration
        String appPath = config.getAndroidAppPath();
        if (appPath != null && !appPath.isEmpty()) {
            options.setApp(appPath);
        }

        String appPackage = config.getAndroidAppPackage();
        String appActivity = config.getAndroidAppActivity();
        if (appPackage != null && !appPackage.isEmpty()) {
            options.setAppPackage(appPackage);
            options.setAppActivity(appActivity);
        }

        options.setNoReset(false);
        options.setFullReset(false);

        log.info("Creating Android driver with device: {}", config.getAndroidDeviceName());
        return new AndroidDriver(serverUrl, options);
    }

    private static IOSDriver createIOSDriver(URL serverUrl, ConfigReader config) {
        XCUITestOptions options = new XCUITestOptions();

        options.setPlatformName("iOS");
        options.setDeviceName(config.getIOSDeviceName());
        options.setPlatformVersion(config.getIOSPlatformVersion());
        options.setAutomationName("XCUITest");

        // App configuration
        String appPath = config.getIOSAppPath();
        if (appPath != null && !appPath.isEmpty()) {
            options.setApp(appPath);
        }

        String bundleId = config.getIOSBundleId();
        if (bundleId != null && !bundleId.isEmpty()) {
            options.setBundleId(bundleId);
        }

        options.setNoReset(false);
        options.setFullReset(false);

        log.info("Creating iOS driver with device: {}", config.getIOSDeviceName());
        return new IOSDriver(serverUrl, options);
    }

    public static AppiumDriver getDriver() {
        return driverThreadLocal.get();
    }

    public static void quitDriver() {
        AppiumDriver driver = driverThreadLocal.get();
        if (driver != null) {
            driver.quit();
            driverThreadLocal.remove();
            log.info("Mobile driver quit successfully");
        }
    }
}
