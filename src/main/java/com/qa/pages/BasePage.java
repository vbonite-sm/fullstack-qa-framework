package com.qa.pages;

import com.qa.utils.WaitUtils;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.Select;

public abstract class BasePage {

    protected final WebDriver driver;
    protected final WaitUtils wait;
    protected final Actions actions;

    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitUtils(driver);
        this.actions = new Actions(driver);
        PageFactory.initElements(driver, this);
    }

    // Navigation
    protected void navigateTo(String url) {
        driver.get(url);
        wait.waitForPageLoad();
    }

    protected String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    protected String getPageTitle() {
        return driver.getTitle();
    }

    // Click actions
    protected void click(WebElement element) {
        wait.waitForClickable(element);
        element.click();
    }

    protected void click(By locator) {
        WebElement element = wait.waitForClickable(locator);
        element.click();
    }

    protected void jsClick(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
    }

    // Input actions
    protected void type(WebElement element, String text) {
        wait.waitForVisibility(element);
        element.clear();
        element.sendKeys(text);
    }

    protected void type(By locator, String text) {
        WebElement element = wait.waitForVisibility(locator);
        element.clear();
        element.sendKeys(text);
    }

    protected void clearAndType(WebElement element, String text) {
        wait.waitForVisibility(element);
        element.clear();
        element.sendKeys(text);
    }

    // Get element properties
    protected String getText(WebElement element) {
        wait.waitForVisibility(element);
        return element.getText();
    }

    protected String getText(By locator) {
        WebElement element = wait.waitForVisibility(locator);
        return element.getText();
    }

    protected String getAttribute(WebElement element, String attribute) {
        wait.waitForVisibility(element);
        return element.getAttribute(attribute);
    }

    protected String getValue(WebElement element) {
        return getAttribute(element, "value");
    }

    // Element state checks
    protected boolean isDisplayed(WebElement element) {
        try {
            return element.isDisplayed();
        } catch (NoSuchElementException | StaleElementReferenceException e) {
            return false;
        }
    }

    protected boolean isDisplayed(By locator) {
        try {
            return driver.findElement(locator).isDisplayed();
        } catch (NoSuchElementException e) {
            return false;
        }
    }

    protected boolean isEnabled(WebElement element) {
        wait.waitForVisibility(element);
        return element.isEnabled();
    }

    // Dropdown
    protected void selectByVisibleText(WebElement element, String text) {
        wait.waitForVisibility(element);
        new Select(element).selectByVisibleText(text);
    }

    protected void selectByValue(WebElement element, String value) {
        wait.waitForVisibility(element);
        new Select(element).selectByValue(value);
    }

    protected void selectByIndex(WebElement element, int index) {
        wait.waitForVisibility(element);
        new Select(element).selectByIndex(index);
    }

    // Scrolling
    protected void scrollToElement(WebElement element) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({behavior: 'smooth', block: 'center'});", element);
    }

    protected void scrollToTop() {
        ((JavascriptExecutor) driver).executeScript("window.scrollTo(0, 0);");
    }

    protected void scrollToBottom() {
        ((JavascriptExecutor) driver).executeScript(
                "window.scrollTo(0, document.body.scrollHeight);");
    }

    // Hover
    protected void hoverOver(WebElement element) {
        wait.waitForVisibility(element);
        actions.moveToElement(element).perform();
    }

    // Alerts
    protected void acceptAlert() {
        wait.waitForAlert().accept();
    }

    protected void dismissAlert() {
        wait.waitForAlert().dismiss();
    }

    protected String getAlertText() {
        return wait.waitForAlert().getText();
    }

    // JavaScript executor
    protected Object executeScript(String script, Object... args) {
        return ((JavascriptExecutor) driver).executeScript(script, args);
    }
}