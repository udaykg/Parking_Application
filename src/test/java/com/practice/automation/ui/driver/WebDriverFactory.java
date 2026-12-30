package com.practice.automation.ui.driver;

import com.practice.automation.config.TestConfig;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

/** Creates configured WebDriver instances for the supported browsers. */
public final class WebDriverFactory {

    /** Prevents this factory from being instantiated. */
    private WebDriverFactory() {
    }

    /**
     * Creates a driver for the browser selected in the test configuration.
     *
     * @return a configured Chrome or Firefox driver
     * @throws IllegalArgumentException when the configured browser is unsupported
     */
    public static WebDriver create() {
        return switch (TestConfig.browser()) {
            case "chrome" -> new ChromeDriver(chromeOptions());
            case "firefox" -> new FirefoxDriver(firefoxOptions());
            default -> throw new IllegalArgumentException(
                    "Unsupported browser: " + TestConfig.browser() + ". Choose chrome or firefox."
            );
        };
    }

    /** Builds Chrome options from the shared test configuration. */
    private static ChromeOptions chromeOptions() {
        ChromeOptions options = new ChromeOptions();
        if (TestConfig.headless()) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=1440,900", "--disable-search-engine-choice-screen");
        return options;
    }

    /** Builds Firefox options from the shared test configuration. */
    private static FirefoxOptions firefoxOptions() {
        FirefoxOptions options = new FirefoxOptions();
        if (TestConfig.headless()) {
            options.addArguments("-headless");
        }
        options.addArguments("--width=1440", "--height=900");
        return options;
    }
}
