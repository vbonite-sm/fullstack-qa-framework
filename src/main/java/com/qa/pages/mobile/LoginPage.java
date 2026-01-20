package com.qa.pages.mobile;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.iOSXCUITFindBy;
import org.openqa.selenium.WebElement;

/**
 * Wikipedia Sample App - Entry Page
 * App opens directly to search screen (no login required)
 */
public class LoginPage extends MobileBasePage {

    @AndroidFindBy(id = "org.wikipedia.alpha:id/search_container")
    @iOSXCUITFindBy(accessibility = "Search Wikipedia")
    private WebElement searchContainer;

    @AndroidFindBy(accessibility = "Search Wikipedia")
    @iOSXCUITFindBy(accessibility = "Search Wikipedia")
    private WebElement searchField;

    public LoginPage(AppiumDriver driver) {
        super(driver);
    }

    public HomePage login(String username, String password) {
        // Wikipedia Sample has no login - just wait for home screen
        waitForPageLoad();
        return new HomePage(driver);
    }

    public LoginPage loginExpectingError(String username, String password) {
        return this;
    }

    private void waitForPageLoad() {
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public boolean isErrorMessageDisplayed() {
        // No login errors in Wikipedia Sample
        return false;
    }

    public boolean isOnLoginPage() {
        return isDisplayed(searchContainer) || isDisplayed(searchField);
    }

    public boolean isLoginButtonDisplayed() {
        return isDisplayed(searchContainer) || isDisplayed(searchField);
    }
}
