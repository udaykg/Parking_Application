package com.practice.automation.ui.pages;

import com.practice.automation.config.TestConfig;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.function.Function;

/** Provides explicit-wait and element helpers shared by page objects. */
abstract class BasePage {

    protected final WebDriver driver;
    private final WebDriverWait wait;

    /**
     * Creates page support for a browser session.
     *
     * @param driver active browser driver
     */
    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(TestConfig.timeoutSeconds()));
    }

    /** Waits for an element to become visible. */
    protected WebElement visible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /** Waits for an element to become clickable. */
    protected WebElement clickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    /** Waits for and clicks an element. */
    protected void click(By locator) {
        clickable(locator).click();
    }

    /** Returns the trimmed visible text of an element. */
    protected String text(By locator) {
        return visible(locator).getText().trim();
    }

    /** Returns all elements that currently match a locator. */
    protected List<WebElement> elements(By locator) {
        return driver.findElements(locator);
    }

    /** Waits until a custom WebDriver condition produces a successful result. */
    protected <T> T waitUntil(Function<WebDriver, T> condition) {
        return wait.until(condition);
    }
}
