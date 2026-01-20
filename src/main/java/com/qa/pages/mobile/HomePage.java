package com.qa.pages.mobile;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.iOSXCUITFindBy;
import org.openqa.selenium.WebElement;

/**
 * Wikipedia Sample App - Home/Search Page
 */
public class HomePage extends MobileBasePage {

    @AndroidFindBy(id = "org.wikipedia.alpha:id/search_container")
    @iOSXCUITFindBy(accessibility = "Search Wikipedia")
    private WebElement searchContainer;

    @AndroidFindBy(id = "org.wikipedia.alpha:id/search_src_text")
    @iOSXCUITFindBy(iOSClassChain = "**/XCUIElementTypeSearchField")
    private WebElement searchInput;

    @AndroidFindBy(id = "org.wikipedia.alpha:id/page_list_item_title")
    @iOSXCUITFindBy(iOSClassChain = "**/XCUIElementTypeCell")
    private WebElement firstSearchResult;

    @AndroidFindBy(id = "org.wikipedia.alpha:id/view_page_header_image")
    @iOSXCUITFindBy(accessibility = "Article image")
    private WebElement articleImage;

    public HomePage(AppiumDriver driver) {
        super(driver);
    }

    public boolean isOnHomePage() {
        return isDisplayed(searchContainer);
    }

    public String getWelcomeMessage() {
        return "Wikipedia Home";
    }

    public HomePage searchFor(String text) {
        click(searchContainer);
        type(searchInput, text);
        return this;
    }

    public PortfolioPage goToPortfolio() {
        // In Wikipedia Sample, clicking search result acts as portfolio equivalent
        if (isDisplayed(firstSearchResult)) {
            click(firstSearchResult);
        }
        return new PortfolioPage(driver);
    }

    public LoginPage logout() {
        driver.navigate().back();
        return new LoginPage(driver);
    }
}
