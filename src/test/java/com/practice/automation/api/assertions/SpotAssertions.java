package com.practice.automation.api.assertions;

import com.practice.automation.api.model.SpotStatus;

import java.util.List;
import java.util.Map;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

/** Contains reusable assertions for collections of parking spot responses. */
public final class SpotAssertions {

    /** Prevents this utility class from being instantiated. */
    private SpotAssertions() {
    }

    /**
     * Verifies that a collection contains a particular spot with the expected status.
     *
     * @param spots API spot representations to search
     * @param spotId identifier of the expected spot
     * @param expectedStatus required status of the spot
     */
    public static void assertContainsSpot(
            List<Map<String, Object>> spots,
            String spotId,
            SpotStatus expectedStatus
    ) {
        assertTrue(
                spots.stream().anyMatch(spot -> spotId.equals(spot.get("spotId"))
                        && expectedStatus.apiValue().equals(spot.get("status"))),
                "Expected spot %s with status %s".formatted(spotId, expectedStatus.apiValue())
        );
    }

    /**
     * Verifies that a collection does not contain a particular spot.
     *
     * @param spots API spot representations to search
     * @param spotId identifier that must be absent
     */
    public static void assertDoesNotContainSpot(List<Map<String, Object>> spots, String spotId) {
        assertFalse(
                spots.stream().anyMatch(spot -> spotId.equals(spot.get("spotId"))),
                "Did not expect spot " + spotId
        );
    }

    /**
     * Verifies that every spot in a collection has the expected status.
     *
     * @param spots API spot representations to verify
     * @param expectedStatus required status for every spot
     */
    public static void assertAllSpotsHaveStatus(List<Map<String, Object>> spots, SpotStatus expectedStatus) {
        assertTrue(
                spots.stream().allMatch(spot -> expectedStatus.apiValue().equals(spot.get("status"))),
                "Expected every spot to have status " + expectedStatus.apiValue()
        );
    }
}
