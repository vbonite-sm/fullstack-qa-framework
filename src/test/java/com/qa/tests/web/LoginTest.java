package com.qa.tests.web;

import com.qa.pages.ctflearn.HomePage;
import com.qa.pages.ctflearn.LoginPage;
import com.qa.tests.base.BaseTest;
import io.qameta.allure.*;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("CTFlearn Web Application")
@Feature("Authentication")
public class LoginTest extends BaseTest {

    private LoginPage loginPage;

    @BeforeMethod
    public void initPages() {
        loginPage = new LoginPage(driver);
    }

    @Test(priority = 1, description = "TC1.01 - Verify successful login with valid credentials")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that user can login with valid username and password")
    public void testValidLogin() {
        // Arrange
        String username = config.getTestUserEmail();
        String password = config.getTestUserPassword();

        // Act
        loginPage.navigateToLoginPage();
        HomePage homePage = loginPage.loginWithCredentials(username, password);

        // Assert
        assertThat(homePage.isLoggedIn())
                .as("User should be logged in after valid credentials")
                .isTrue();
    }

    @Test(priority = 2, description = "TC1.02 - Verify login fails with invalid password")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that login fails when user enters wrong password")
    public void testInvalidLoginWrongPassword() {
        // Arrange
        String username = config.getTestUserEmail();
        String invalidPassword = "WrongPassword123!";

        // Act
        loginPage.navigateToLoginPage();
        loginPage.loginExpectingFailure(username, invalidPassword);

        // Assert
        assertThat(loginPage.isErrorMessageDisplayed())
                .as("Error message should be displayed for invalid password")
                .isTrue();

        assertThat(loginPage.isOnLoginPage())
                .as("User should remain on login page after failed login")
                .isTrue();
    }

    @Test(priority = 3, description = "TC1.03 - Verify login fails with empty fields")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that validation errors appear when submitting empty login form")
    public void testLoginWithEmptyFields() {
        // Act
        loginPage.navigateToLoginPage();
        loginPage.loginExpectingFailure("", "");

        // Assert
        assertThat(loginPage.isOnLoginPage())
                .as("User should remain on login page")
                .isTrue();
    }

    @Test(priority = 4, description = "Verify password field is masked")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that password field masks input characters")
    public void testPasswordFieldIsMasked() {
        // Act
        loginPage.navigateToLoginPage();

        // Assert
        assertThat(loginPage.isPasswordMasked())
                .as("Password field should be of type 'password' to mask input")
                .isTrue();
    }

    @Test(priority = 5, description = "Verify login page loads correctly")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that login page elements are displayed correctly")
    public void testLoginPageLoads() {
        // Act
        loginPage.navigateToLoginPage();

        // Assert
        assertThat(loginPage.isOnLoginPage())
                .as("Should be on login page")
                .isTrue();

        assertThat(loginPage.isLoginButtonEnabled())
                .as("Login button should be present and enabled")
                .isTrue();
    }
}