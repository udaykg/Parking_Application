package com.practice.automation.ui.pages;

import com.practice.automation.config.TestConfig;
import com.practice.automation.api.model.SpotStatus;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

/** Models user interactions and state queries on the garage dashboard. */
public final class GarageDashboardPage extends BasePage {

    private static final By DASHBOARD = By.cssSelector("[data-testid='garage-dashboard']");
    private static final By LICENSE_PLATE = By.cssSelector("[data-testid='license-plate-input']");
    private static final By SPOT_SELECT = By.cssSelector("[data-testid='spot-select']");
    private static final By CHECK_IN = By.cssSelector("[data-testid='check-in-button']");
    private static final By AVAILABLE_ONLY = By.cssSelector("[data-testid='available-only-filter']");

    /**
     * Creates a dashboard page object for an active browser session.
     *
     * @param driver active browser driver
     */
    public GarageDashboardPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Opens the configured dashboard and waits for it to load.
     *
     * @return this page object for method chaining
     */
    public GarageDashboardPage open() {
        driver.get(TestConfig.uiBaseUrl());
        visible(DASHBOARD);
        return this;
    }

    /**
     * Checks a vehicle into a selected parking spot through the dashboard.
     *
     * @param licensePlate vehicle license plate
     * @param spotId selected spot identifier
     * @return this page object for method chaining
     */
    public GarageDashboardPage checkIn(String licensePlate, String spotId) {
        WebElement plateInput = clickable(LICENSE_PLATE);
        plateInput.clear();
        plateInput.sendKeys(licensePlate);
        new Select(driver.findElement(SPOT_SELECT)).selectByValue(spotId);
        click(CHECK_IN);
        waitForSpotStatus(spotId, SpotStatus.OCCUPIED);
        return this;
    }

    /**
     * Checks a vehicle out and waits for its spot to become available.
     *
     * @param licensePlate vehicle license plate
     * @param spotId assigned spot identifier
     * @return this page object for method chaining
     */
    public GarageDashboardPage checkOut(String licensePlate, String spotId) {
        click(checkOutButtonFor(licensePlate));
        waitForSpotStatus(spotId, SpotStatus.AVAILABLE);
        return this;
    }

    /**
     * Enables the dashboard filter that displays only available spots.
     *
     * @return this page object for method chaining
     */
    public GarageDashboardPage showAvailableOnly() {
        click(AVAILABLE_ONLY);
        return this;
    }

    /**
     * Reads the status displayed for a spot.
     *
     * @param spotId spot identifier
     * @return the displayed status
     */
    public SpotStatus spotStatus(String spotId) {
        return SpotStatus.from(text(statusFor(spotId)));
    }

    /**
     * Determines whether a spot is currently displayed.
     *
     * @param spotId spot identifier
     * @return {@code true} when the spot row is present
     */
    public boolean isSpotDisplayed(String spotId) {
        return !elements(rowFor(spotId)).isEmpty();
    }

    /**
     * Reads the statuses of all spots currently displayed.
     *
     * @return displayed spot statuses
     */
    public List<SpotStatus> displayedSpotStatuses() {
        return elements(By.cssSelector("[data-testid^='spot-'] [data-testid='spot-status']"))
                .stream().map(WebElement::getText).map(SpotStatus::from).toList();
    }

    /** Waits until a spot displays the expected status. */
    private void waitForSpotStatus(String spotId, SpotStatus status) {
        waitUntil(ignored -> status == SpotStatus.from(driver.findElement(statusFor(spotId)).getText()));
    }

    /** Builds the locator for a spot row. */
    private static By rowFor(String spotId) {
        return By.cssSelector("[data-testid='spot-" + spotId + "']");
    }

    /** Builds the locator for the status within a spot row. */
    private static By statusFor(String spotId) {
        return By.cssSelector("[data-testid='spot-" + spotId + "'] [data-testid='spot-status']");
    }

    /** Builds the locator for a vehicle's checkout button. */
    private static By checkOutButtonFor(String licensePlate) {
        return By.cssSelector("[data-testid='car-" + licensePlate + "'] [data-testid='check-out-button']");
    }
}
