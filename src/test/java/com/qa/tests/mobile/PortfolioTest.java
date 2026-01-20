package com.qa.tests.mobile;

import com.qa.pages.mobile.HomePage;
import com.qa.pages.mobile.LoginPage;
import com.qa.pages.mobile.PortfolioPage;
import io.qameta.allure.*;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("Mobile Trading App")
@Feature("Portfolio")
public class PortfolioTest extends BaseMobileTest {

    private LoginPage loginPage;
    private HomePage homePage;
    private PortfolioPage portfolioPage;

    @BeforeMethod
    public void initPages() {
        loginPage = new LoginPage(driver);
        homePage = loginPage.login(
                config.getMobileTestUsername(),
                config.getMobileTestPassword());
    }

    @Test(priority = 1, description = "TC3.03 - View search results after login")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify user can search and view results after successful login")
    public void testViewPortfolioAfterLogin() {
        homePage.searchFor("BrowserStack");
        portfolioPage = homePage.goToPortfolio();

        assertThat(portfolioPage.isOnPortfolioPage())
                .as("User should be on results page")
                .isTrue();
    }

    @Test(priority = 2, description = "TC3.04 - Verify search results UI elements")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify search results page displays results count")
    public void testPortfolioUIElements() {
        homePage.searchFor("Testing");
        portfolioPage = homePage.goToPortfolio();

        assertThat(portfolioPage.getTotalBalance())
                .as("Results count should be displayed")
                .isNotNull();

        assertThat(portfolioPage.getInvestmentCount())
                .as("Results count should be retrieved")
                .isGreaterThanOrEqualTo(0);
    }

    @Test(priority = 3, description = "TC3.05 - Verify navigation from results")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify user can navigate back from results to home")
    public void testNavigationFromPortfolio() {
        homePage.searchFor("Automation");
        portfolioPage = homePage.goToPortfolio();
        portfolioPage.goBack();

        assertThat(homePage.isOnHomePage())
                .as("User should return to home page")
                .isTrue();
    }
}
