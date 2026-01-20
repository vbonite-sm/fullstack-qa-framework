package com.qa.tests.mobile;

import com.qa.pages.mobile.HomePage;
import com.qa.pages.mobile.LoginPage;
import com.qa.pages.mobile.PortfolioPage;
import io.qameta.allure.*;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("Mobile Trading App")
@Feature("E2E Flow")
public class MobileE2ETest extends BaseMobileTest {

    private LoginPage loginPage;

    @BeforeMethod
    public void initPages() {
        loginPage = new LoginPage(driver);
    }

    @Test(description = "E2E - Login, Search, View Results, Navigate Back flow")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Complete E2E flow: Launch app → Login → Search → View Results → Navigate Back")
    public void testMobileE2EFlow() {
        HomePage homePage = performLogin();
        performSearch(homePage);
        PortfolioPage portfolioPage = viewResults(homePage);
        navigateBack(portfolioPage, homePage);
    }

    @Step("Step 1: Login/Skip onboarding")
    private HomePage performLogin() {
        HomePage homePage = loginPage.login(
                config.getMobileTestUsername(),
                config.getMobileTestPassword());

        assertThat(homePage.isOnHomePage())
                .as("User should be on home page after login")
                .isTrue();

        log.info("Login successful");
        return homePage;
    }

    @Step("Step 2: Search for content")
    private void performSearch(HomePage homePage) {
        homePage.searchFor("BrowserStack");
        log.info("Search performed");
    }

    @Step("Step 3: View search results")
    private PortfolioPage viewResults(HomePage homePage) {
        PortfolioPage portfolioPage = homePage.goToPortfolio();

        assertThat(portfolioPage.isOnPortfolioPage())
                .as("Should be on results page")
                .isTrue();

        String results = portfolioPage.getTotalBalance();
        log.info("Results: {}", results);
        return portfolioPage;
    }

    @Step("Step 4: Navigate back")
    private void navigateBack(PortfolioPage portfolioPage, HomePage homePage) {
        portfolioPage.goBack();

        assertThat(homePage.isOnHomePage())
                .as("Should be back on home page")
                .isTrue();

        log.info("Navigation successful");
    }
}
