package com.practice.automation.config;

/** Provides environment-independent access to the test configuration. */
public final class TestConfig {

    private static final String DEFAULT_BASE_URL = "http://localhost:8080";

    /** Prevents this utility class from being instantiated. */
    private TestConfig() {
    }

    /**
     * Returns the URL opened by browser tests.
     *
     * @return the configured UI base URL
     */
    public static String uiBaseUrl() {
        return value("ui.baseUrl", "UI_BASE_URL", DEFAULT_BASE_URL);
    }

    /**
     * Returns the base URL used for API requests.
     *
     * @return the configured API base URL
     */
    public static String apiBaseUrl() {
        return value("api.baseUrl", "API_BASE_URL", DEFAULT_BASE_URL);
    }

    /**
     * Returns the browser selected for UI tests.
     *
     * @return the lowercase browser name
     */
    public static String browser() {
        return value("browser", "BROWSER", "chrome").toLowerCase();
    }

    /**
     * Indicates whether browser tests should run without a visible window.
     *
     * @return {@code true} when headless execution is enabled
     */
    public static boolean headless() {
        return Boolean.parseBoolean(value("headless", "HEADLESS", "true"));
    }

    /**
     * Returns the maximum duration used by explicit UI waits.
     *
     * @return the timeout in seconds
     */
    public static int timeoutSeconds() {
        return Integer.parseInt(value("test.timeoutSeconds", "TEST_TIMEOUT_SECONDS", "10"));
    }

    /**
     * Resolves a setting using system property, environment variable, and default precedence.
     *
     * @param systemProperty Java system property name
     * @param environmentVariable environment variable name
     * @param defaultValue value used when neither override is present
     * @return the resolved configuration value
     */
    private static String value(String systemProperty, String environmentVariable, String defaultValue) {
        String propertyValue = System.getProperty(systemProperty);
        if (propertyValue != null && !propertyValue.isBlank()) {
            return propertyValue;
        }

        String environmentValue = System.getenv(environmentVariable);
        return environmentValue == null || environmentValue.isBlank() ? defaultValue : environmentValue;
    }
}
