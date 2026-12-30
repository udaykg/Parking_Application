package com.practice.automation.api.model;

/**
 * Holds the spot and vehicle identifiers required by a parking scenario.
 *
 * @param spotId identifier of the parking spot
 * @param licensePlate unique license plate used by the test
 */
public record ParkingScenario(String spotId, String licensePlate) {
}
