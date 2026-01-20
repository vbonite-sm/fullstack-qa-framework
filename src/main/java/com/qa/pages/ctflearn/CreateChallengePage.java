package com.qa.pages.ctflearn;

import com.qa.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class CreateChallengePage extends BasePage {

    private static final String CREATE_CHALLENGE_URL = "https://ctflearn.com/challenge/create";

    @FindBy(id = "title")
    private WebElement titleInput;

    @FindBy(id = "flag")
    private WebElement flagInput;

    @FindBy(id = "flask-pagedown-description")
    private WebElement descriptionInput;

    @FindBy(id = "category")
    private WebElement categoryDropdown;

    @FindBy(id = "points")
    private WebElement pointsDropdown;

    @FindBy(id = "howtosolve")
    private WebElement howToSolveInput;

    @FindBy(xpath = "//button[contains(text(),'Submit for Verification')]")
    private WebElement submitButton;

    @FindBy(css = ".alert-success, .success-message, [class*='success']")
    private WebElement successMessage;

    @FindBy(css = ".alert-danger, .error-message, [class*='error'], .invalid-feedback")
    private WebElement errorMessage;

    public CreateChallengePage(WebDriver driver) {
        super(driver);
    }

    public CreateChallengePage navigateToCreateChallengePage() {
        navigateTo(CREATE_CHALLENGE_URL);
        wait.waitForVisibility(titleInput);
        return this;
    }

    public CreateChallengePage enterTitle(String title) {
        type(titleInput, title);
        return this;
    }

    public CreateChallengePage enterFlag(String flag) {
        type(flagInput, flag);
        return this;
    }

    public CreateChallengePage enterDescription(String description) {
        descriptionInput.clear();
        descriptionInput.sendKeys(description);
        return this;
    }

    public CreateChallengePage selectCategory(String category) {
        selectByVisibleText(categoryDropdown, category);
        return this;
    }

    public CreateChallengePage selectPoints(String points) {
        selectByVisibleText(pointsDropdown, points);
        return this;
    }

    public CreateChallengePage enterHowToSolve(String howToSolve) {
        type(howToSolveInput, howToSolve);
        return this;
    }

    public void clickSubmit() {
        scrollToElement(submitButton);
        click(submitButton);
        // Wait a bit for form submission to process
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        // Try to wait for either a success message or URL change
        try {
            wait.waitForUrlNotContains("/challenge/create");
        } catch (Exception e) {
            // Submission might show a success message on the same page
            // or redirect somewhere else
        }
    }

    public MyChallengesPage createChallenge(String title, String description, String category,
                                            String points, String flag, String howToSolve) {
        enterTitle(title);
        enterFlag(flag);
        enterDescription(description);
        selectCategory(category);
        selectPoints(points);
        enterHowToSolve(howToSolve);
        clickSubmit();
        // After successful creation, navigate to My Challenges
        navigateTo("https://ctflearn.com/challenge/by/vbonite");
        // Wait for page to fully load
        wait.waitForPageLoad();
        return new MyChallengesPage(driver);
    }

    private String getCurrentUsername() {
        // Extract username from URL if on challenge page, or default
        String url = getCurrentUrl();
        if (url.contains("/challenge/")) {
            // Try to get from page or use default
            return "vbonite"; // Will be overridden by config in actual tests
        }
        return "vbonite";
    }

    public CreateChallengePage submitExpectingError() {
        clickSubmit();
        return this;
    }

    public boolean isSuccessMessageDisplayed() {
        return wait.isElementDisplayed(
                By.cssSelector(".alert-success, .success-message, [class*='success']"), 5);
    }

    public boolean isErrorMessageDisplayed() {
        return wait.isElementDisplayed(
                By.cssSelector(".alert-danger, .error-message, [class*='error'], .invalid-feedback"), 5);
    }

    public boolean isOnCreateChallengePage() {
        return getCurrentUrl().contains("challenge/create");
    }

    public CreateChallengePage clearForm() {
        titleInput.clear();
        flagInput.clear();
        return this;
    }

    public boolean isSubmitButtonEnabled() {
        return isEnabled(submitButton);
    }

    public CreateChallengePage enterXSSPayloadInTitle(String xssPayload) {
        type(titleInput, xssPayload);
        return this;
    }
}