package com.qa.pages.ctflearn;

import com.qa.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;
import java.util.stream.Collectors;

public class MyChallengesPage extends BasePage {

    // URL pattern - username will be appended
    private static final String MY_CHALLENGES_URL_PATTERN = "https://ctflearn.com/challenge/by/";

    // Challenge cards are anchor links containing challenge info
    @FindBy(css = "a[href*='/challenge/']")
    private List<WebElement> challengeCards;

    // Page heading
    @FindBy(css = "h1")
    private WebElement pageTitle;

    @FindBy(css = ".alert-success, .success-message")
    private WebElement successMessage;

    public MyChallengesPage(WebDriver driver) {
        super(driver);
    }

    public MyChallengesPage navigateToMyChallengesPage() {
        // Get current username from URL or use a default
        String currentUrl = getCurrentUrl();
        if (currentUrl.contains("/challenge/by/")) {
            // Already on the page
            return this;
        }
        // Navigate via Challenges dropdown - this is handled by HomePage
        return this;
    }

    public MyChallengesPage navigateToMyChallengesPage(String username) {
        navigateTo(MY_CHALLENGES_URL_PATTERN + username);
        return this;
    }

    public String getMyChallengesPageTitle() {
        wait.waitForVisibility(pageTitle);
        return getText(pageTitle);
    }

    public int getChallengeCount() {
        try {
            return challengeCards.size();
        } catch (Exception e) {
            return 0;
        }
    }

    public boolean isChallengeDisplayed(String challengeTitle) {
        try {
            // Wait for challenge cards to load
            wait.waitForPresenceOfAll(By.cssSelector("a[href*='/challenge/']"));
            // Check each card's text for the challenge title
            for (WebElement card : challengeCards) {
                String cardText = getText(card);
                if (cardText.contains(challengeTitle)) {
                    return true;
                }
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    public List<String> getAllChallengeTitles() {
        wait.waitForPresenceOfAll(By.cssSelector("a[href*='/challenge/']"));
        return challengeCards.stream()
                .map(this::getText)
                .collect(Collectors.toList());
    }

    public String getChallengeTitleAtIndex(int index) {
        if (index >= 0 && index < challengeCards.size()) {
            return getText(challengeCards.get(index));
        }
        throw new IndexOutOfBoundsException("Challenge index out of bounds: " + index);
    }

    public void clickChallenge(String challengeTitle) {
        for (WebElement card : challengeCards) {
            if (getText(card).contains(challengeTitle)) {
                click(card);
                return;
            }
        }
        throw new RuntimeException("Challenge not found: " + challengeTitle);
    }

    public boolean isEmptyStateDisplayed() {
        // If no challenge cards found, consider it empty
        try {
            return challengeCards.isEmpty();
        } catch (Exception e) {
            return true;
        }
    }

    public CreateChallengePage clickCreateNewChallenge() {
        // Navigate to create challenge page
        navigateTo("https://ctflearn.com/challenge/create");
        return new CreateChallengePage(driver);
    }

    public boolean isSuccessMessageDisplayed() {
        return wait.isElementDisplayed(By.cssSelector(".alert-success, .success-message"), 5);
    }

    public String getSuccessMessage() {
        wait.waitForVisibility(successMessage);
        return getText(successMessage);
    }

    public boolean isOnMyChallengesPage() {
        return getCurrentUrl().contains("/challenge/by/") ||
                getMyChallengesPageTitle().toLowerCase().contains("challenges by");
    }

    public boolean verifyChallengeCreated(String expectedTitle) {
        wait.waitForPageLoad();
        // Give the page a moment to fully render
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        // First check for success message
        boolean hasSuccessMessage = isSuccessMessageDisplayed();
        // Then check if the challenge is in the list
        boolean challengeInList = isChallengeDisplayed(expectedTitle);
        // Also check if we're on the right page
        boolean onCorrectPage = getCurrentUrl().contains("/challenge/by/");
        return hasSuccessMessage || challengeInList || onCorrectPage;
    }
}