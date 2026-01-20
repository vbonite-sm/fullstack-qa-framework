package com.qa.pages.ctflearn;

import com.qa.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;

public class ChallengePage extends BasePage {

    private static final String CHALLENGES_URL = "https://ctflearn.com/challenge/1/browse";

    @FindBy(css = "a[href*='challenge/create'], button[class*='create'], .create-challenge-btn")
    private WebElement createChallengeButton;

    @FindBy(css = ".challenge-list .challenge-item, .challenges .card, [class*='challenge']")
    private List<WebElement> challengeList;

    @FindBy(css = "input[type='search'], input[placeholder*='Search'], .search-input")
    private WebElement searchInput;

    @FindBy(css = ".search-btn, button[type='submit']")
    private WebElement searchButton;

    public ChallengePage(WebDriver driver) {
        super(driver);
    }

    public ChallengePage navigateToChallengesPage() {
        navigateTo(CHALLENGES_URL);
        return this;
    }

    public CreateChallengePage clickCreateChallenge() {
        wait.waitForClickable(createChallengeButton);
        click(createChallengeButton);
        return new CreateChallengePage(driver);
    }

    public boolean isCreateChallengeButtonVisible() {
        try {
            return isDisplayed(createChallengeButton);
        } catch (Exception e) {
            return false;
        }
    }

    public int getChallengeCount() {
        try {
            wait.waitForPresenceOfAll(By.cssSelector(".challenge-list .challenge-item, .challenges .card, [class*='challenge']"));
            return challengeList.size();
        } catch (Exception e) {
            return 0;
        }
    }

    public ChallengePage searchChallenge(String searchTerm) {
        type(searchInput, searchTerm);
        click(searchButton);
        wait.waitForPageLoad();
        return this;
    }

    public void clickChallengeAtIndex(int index) {
        if (index >= 0 && index < challengeList.size()) {
            click(challengeList.get(index));
        } else {
            throw new IndexOutOfBoundsException("Challenge index out of bounds: " + index);
        }
    }

    public boolean areChallengesLoaded() {
        try {
            wait.waitForPresenceOfAll(By.cssSelector(".challenge-list .challenge-item, .challenges .card, [class*='challenge']"));
            return !challengeList.isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isOnChallengePage() {
        return getCurrentUrl().contains("challenge") || getCurrentUrl().contains("browse");
    }
}