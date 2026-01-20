package com.qa.tests.mobile;

import com.qa.pages.mobile.HomePage;
import com.qa.pages.mobile.LoginPage;
import com.qa.pages.mobile.PortfolioPage;
import io.qameta.allure.*;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("Mobile Trading App")
@Feature("Authentication")
public class LoginTest extends BaseMobileTest {

    private LoginPage loginPage;

    @BeforeMethod
    public void initPages() {
        loginPage = new LoginPage(driver);
    }

    @Test(priority = 1, description = "TC3.01 - Login with valid credentials")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Verify user can login with valid email and password")
    public void testLoginWithValidCredentials() {
        HomePage homePage = loginPage.login(
                config.getMobileTestUsername(),
                config.getMobileTestPassword());

        assertThat(homePage.isOnHomePage())
                .as("User should be on home page after login")
                .isTrue();
    }

    @Test(priority = 2, description = "TC3.02 - Verify app launches correctly", enabled = false)
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify app launches and shows onboarding/home screen - Skipped for Wikipedia Sample (no login)")
    public void testLoginWithInvalidCredentials() {
        // Wikipedia Sample app has no login validation
        // This test is disabled as it's not applicable to sample app
        loginPage.loginExpectingError(
                config.getMobileInvalidUsername(),
                config.getMobileInvalidPassword());

        assertThat(loginPage.isOnLoginPage())
                .as("Should remain on onboarding page")
                .isTrue();
    }
}
