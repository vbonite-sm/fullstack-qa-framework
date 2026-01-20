package com.qa.pages.ctflearn;

import com.qa.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class LoginPage extends BasePage {

    private static final String LOGIN_URL = "https://ctflearn.com/user/login";

    @FindBy(id = "identifier")
    private WebElement usernameInput;

    @FindBy(id = "password")
    private WebElement passwordInput;

    @FindBy(css = "button.btn.btn-primary.mt-2")
    private WebElement loginButton;

    @FindBy(css = ".alert-danger, .alert, [class*='error'], [class*='invalid']")
    private WebElement errorMessage;

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage navigateToLoginPage() {
        navigateTo(LOGIN_URL);
        wait.waitForVisibility(usernameInput);
        return this;
    }

    public LoginPage enterUsername(String username) {
        type(usernameInput, username);
        return this;
    }

    public LoginPage enterPassword(String password) {
        type(passwordInput, password);
        return this;
    }

    public void clickLoginButton() {
        click(loginButton);
    }

    public HomePage loginWithCredentials(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLoginButton();
        // Wait for either dashboard or homepage after login
        wait.waitForUrlNotContains("/login");
        return new HomePage(driver);
    }

    public LoginPage loginExpectingFailure(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLoginButton();
        return this;
    }

    public String getErrorMessage() {
        wait.waitForVisibility(errorMessage);
        return getText(errorMessage);
    }

    public boolean isErrorMessageDisplayed() {
        return wait.isElementDisplayed(
                By.cssSelector(".alert-danger, .alert, [class*='error'], [class*='invalid']"), 5);
    }

    public boolean isLoginButtonEnabled() {
        return isEnabled(loginButton);
    }

    public boolean isOnLoginPage() {
        String currentUrl = getCurrentUrl();
        return currentUrl.contains("/login") || currentUrl.contains("/user/login");
    }

    public boolean isOnHomePage() {
        String currentUrl = getCurrentUrl();
        // Home page is just the root domain or ends with /
        return currentUrl.endsWith("ctflearn.com/") || 
               currentUrl.endsWith("ctflearn.com") ||
               (!currentUrl.contains("/dashboard") && !currentUrl.contains("/challenge"));
    }

    public boolean isPasswordMasked() {
        return "password".equals(getAttribute(passwordInput, "type"));
    }

    public LoginPage clearForm() {
        usernameInput.clear();
        passwordInput.clear();
        return this;
    }
}