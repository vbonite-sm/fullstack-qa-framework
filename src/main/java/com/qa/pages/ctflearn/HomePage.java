package com.qa.pages.ctflearn;

import com.qa.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;

public class HomePage extends BasePage {

    private static final String HOME_URL = "https://ctflearn.com/dashboard";
    private static final String CHALLENGES_URL = "https://ctflearn.com/challenge/1/browse";
    private static final String CREATE_CHALLENGE_URL = "https://ctflearn.com/challenge/create";

    // Challenges dropdown toggle - the small arrow button that opens the dropdown
    @FindBy(css = "a.dropdown-toggle-split, .dropdown-toggle-split")
    private WebElement challengesDropdownToggle;

    // The main Challenges link (not the dropdown arrow)
    @FindBy(id = "navbarDropdownMenuLink")
    private WebElement challengesLink;

    // Dropdown menu items
    @FindBy(css = ".dropdown-menu a[href*='/browse'], .dropdown-menu a[href*='challenge/1']")
    private WebElement solveChallengesLink;

    @FindBy(css = ".dropdown-menu a[href='/challenge/create']")
    private WebElement createChallengeLink;

    @FindBy(css = ".dropdown-menu a[href*='/challenge/by/']")
    private WebElement myChallengesDropdownLink;

    // Avatar/Profile dropdown
    @FindBy(css = ".nav-item.dropdown button.dropdown-toggle, button.dropdown-toggle:last-of-type")
    private WebElement avatarDropdown;

    // Logout link in avatar dropdown
    @FindBy(css = "a[href='/user/logout']")
    private WebElement logoutLink;

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public HomePage navigateToHomePage() {
        navigateTo(HOME_URL);
        return this;
    }

    public boolean isLoggedIn() {
        return wait.isElementDisplayed(By.id("navbarDropdownMenuLink"), 10);
    }

    public ChallengePage goToChallenges() {
        // Direct navigation is more reliable than dropdown
        navigateTo(CHALLENGES_URL);
        return new ChallengePage(driver);
    }

    public CreateChallengePage goToCreateChallenge() {
        // Direct navigation is more reliable
        navigateTo(CREATE_CHALLENGE_URL);
        return new CreateChallengePage(driver);
    }

    public MyChallengesPage goToMyChallenges() {
        // Try to click the dropdown toggle to open menu, then click My Challenges
        try {
            click(challengesDropdownToggle);
            wait.waitForClickable(myChallengesDropdownLink);
            click(myChallengesDropdownLink);
        } catch (Exception e) {
            // Fallback: navigate directly using username from config
            navigateTo("https://ctflearn.com/challenge/by/vbonite");
        }
        return new MyChallengesPage(driver);
    }

    public LoginPage logout() {
        // Direct navigation to logout is more reliable
        navigateTo("https://ctflearn.com/user/logout");
        // Wait for page to load and redirect to login
        wait.waitForPageLoad();
        return new LoginPage(driver);
    }

    public boolean isDashboardDisplayed() {
        return getCurrentUrl().contains("dashboard");
    }

    public String getHomePageTitle() {
        return getPageTitle();
    }
}