package com.practice.automation.support;

import com.practice.automation.ui.driver.WebDriverFactory;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.time.Duration;

/** Extends API test support with browser setup and teardown for UI scenarios. */
public abstract class UiTestSupport extends ApiTestSupport {

    protected WebDriver driver;

    /** Creates and configures a browser before each UI test method. */
    @BeforeMethod(alwaysRun = true)
    protected void openBrowser() {
        driver = WebDriverFactory.create();
        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
    }

    /** Closes the browser after each UI test method. */
    @AfterMethod(alwaysRun = true)
    protected void closeBrowser() {
        if (driver != null) {
            driver.quit();
        }
    }
}
