package com.qa.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ConfigReader {

    private static final Logger log = LogManager.getLogger(ConfigReader.class);
    private static ConfigReader instance;
    private final Properties properties;
    private final String environment;

    private ConfigReader() {
        properties = new Properties();
        environment = System.getProperty("env", "staging");
        loadProperties();
    }

    public static synchronized ConfigReader getInstance() {
        if (instance == null) {
            instance = new ConfigReader();
        }
        return instance;
    }

    public static synchronized void reset() {
        instance = null;
    }

    private void loadProperties() {
        // Load base config first
        loadPropertiesFile("config.properties");
        
        // Override with environment-specific config
        String envConfigFile = "config-" + environment + ".properties";
        loadPropertiesFile(envConfigFile);
        
        log.info("Loaded configuration for environment: {}", environment);
    }

    private void loadPropertiesFile(String filename) {
        String path = "src/test/resources/" + filename;
        try (FileInputStream fis = new FileInputStream(path)) {
            properties.load(fis);
            log.debug("Loaded config file: {}", filename);
        } catch (IOException e) {
            log.debug("Config file not found or could not be loaded: {}", filename);
        }
    }

    public String getEnvironment() {
        return environment;
    }

    public String getProperty(String key) {
        String systemProp = System.getProperty(key);
        return systemProp != null ? systemProp : properties.getProperty(key);
    }

    public String getProperty(String key, String defaultValue) {
        String value = getProperty(key);
        return value != null ? value : defaultValue;
    }

    public int getIntProperty(String key, int defaultValue) {
        String value = getProperty(key);
        return value != null ? Integer.parseInt(value) : defaultValue;
    }

    public boolean getBooleanProperty(String key, boolean defaultValue) {
        String value = getProperty(key);
        return value != null ? Boolean.parseBoolean(value) : defaultValue;
    }

    // Convenience methods
    public String getWebBaseUrl() {
        return getProperty("web.base.url");
    }

    public String getApiBaseUrl() {
        return getProperty("api.base.url");
    }

    public String getApiKey() {
        return getProperty("api.key");
    }

    public String getBrowser() {
        return getProperty("browser", "chrome");
    }

    public boolean isHeadless() {
        return getBooleanProperty("headless", false);
    }

    public int getImplicitWait() {
        return getIntProperty("implicit.wait", 10);
    }

    public int getExplicitWait() {
        return getIntProperty("explicit.wait", 20);
    }

    public int getPageLoadTimeout() {
        return getIntProperty("page.load.timeout", 30);
    }

    public String getTestUserEmail() {
        return getProperty("test.user.email");
    }

    public String getTestUserPassword() {
        return getProperty("test.user.password");
    }

    public String getApiTestEmail() {
        return getProperty("api.test.email");
    }

    public String getApiTestPassword() {
        return getProperty("api.test.password");
    }

    public String getApiRegisterPassword() {
        return getProperty("api.register.password");
    }

    public String getApiInvalidEmail() {
        return getProperty("api.invalid.email");
    }

    public String getApiInvalidPassword() {
        return getProperty("api.invalid.password");
    }

    public String getApiIncompleteEmail() {
        return getProperty("api.incomplete.email");
    }

    public int getApiTestUserId() {
        return getIntProperty("api.test.user.id", 2);
    }

    public int getApiNonExistentUserId() {
        return getIntProperty("api.test.nonexistent.user.id", 9999);
    }

    public String getApiTestUserName() {
        return getProperty("api.test.user.name");
    }

    public String getApiTestUserJob() {
        return getProperty("api.test.user.job");
    }

    public String getApiTestUserUpdatedName() {
        return getProperty("api.test.user.updated.name");
    }

    public String getApiTestUserUpdatedJob() {
        return getProperty("api.test.user.updated.job");
    }

    public String getApiTestUserPatchJob() {
        return getProperty("api.test.user.patch.job");
    }

    // Mobile configuration
    public String getAppiumServerUrl() {
        return getProperty("appium.server.url", "http://127.0.0.1:4723");
    }

    // Android
    public String getAndroidDeviceName() {
        return getProperty("android.device.name", "Pixel_4_API_30");
    }

    public String getAndroidPlatformVersion() {
        return getProperty("android.platform.version", "11.0");
    }

    public String getAndroidAppPath() {
        return getProperty("android.app.path", "");
    }

    public String getAndroidAppPackage() {
        return getProperty("android.app.package", "");
    }

    public String getAndroidAppActivity() {
        return getProperty("android.app.activity", "");
    }

    // iOS
    public String getIOSDeviceName() {
        return getProperty("ios.device.name", "iPhone 13");
    }

    public String getIOSPlatformVersion() {
        return getProperty("ios.platform.version", "15.0");
    }

    public String getIOSAppPath() {
        return getProperty("ios.app.path", "");
    }

    public String getIOSBundleId() {
        return getProperty("ios.bundle.id", "");
    }

    // Mobile test credentials
    public String getMobileTestUsername() {
        return getProperty("mobile.test.username");
    }

    public String getMobileTestPassword() {
        return getProperty("mobile.test.password");
    }

    public String getMobileInvalidUsername() {
        return getProperty("mobile.invalid.username");
    }

    public String getMobileInvalidPassword() {
        return getProperty("mobile.invalid.password");
    }

    // BrowserStack
    public boolean useBrowserStack() {
        return getBooleanProperty("browserstack.enabled", false);
    }

    public String getBrowserStackUsername() {
        return getProperty("browserstack.username", "");
    }

    public String getBrowserStackAccessKey() {
        return getProperty("browserstack.accesskey", "");
    }

    public String getBrowserStackProjectName() {
        return getProperty("browserstack.project", "QA Framework");
    }

    public String getBrowserStackBuildName() {
        return getProperty("browserstack.build", "Build 1.0");
    }

    public String getBrowserStackAndroidDevice() {
        return getProperty("browserstack.android.device", "Google Pixel 6");
    }

    public String getBrowserStackAndroidVersion() {
        return getProperty("browserstack.android.version", "12.0");
    }

    public String getBrowserStackAndroidApp() {
        return getProperty("browserstack.android.app", "");
    }

    public String getBrowserStackIOSDevice() {
        return getProperty("browserstack.ios.device", "iPhone 14");
    }

    public String getBrowserStackIOSVersion() {
        return getProperty("browserstack.ios.version", "16");
    }

    public String getBrowserStackIOSApp() {
        return getProperty("browserstack.ios.app", "");
    }
}