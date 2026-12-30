package com.practice.automation.support;

import com.practice.automation.api.client.GarageApiClient;
import com.practice.automation.api.model.SpotStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Tracks resources created by a test and removes them in dependency-safe order. */
final class TestDataRegistry {

    private final GarageApiClient apiClient;
    private final List<String> cars = new ArrayList<>();
    private final List<String> spots = new ArrayList<>();
    private final List<String> bays = new ArrayList<>();
    private final List<String> floors = new ArrayList<>();

    /**
     * Creates a registry that uses the supplied client for cleanup.
     *
     * @param apiClient client used to remove registered resources
     */
    TestDataRegistry(GarageApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /** Registers a vehicle for checkout during cleanup. */
    void trackCar(String licensePlate) {
        cars.add(licensePlate);
    }

    /** Registers a spot for deletion during cleanup. */
    void trackSpot(String spotId) {
        spots.add(spotId);
    }

    /** Registers a bay for deletion during cleanup. */
    void trackBay(String bayId) {
        bays.add(bayId);
    }

    /** Registers a floor for deletion during cleanup. */
    void trackFloor(String floorId) {
        floors.add(floorId);
    }

    /** Removes all registered resources in reverse dependency order. */
    void cleanUp() {
        applyInReverse(cars, apiClient::checkOut);
        applyInReverse(spots, spotId -> {
            apiClient.updateSpotStatus(spotId, SpotStatus.AVAILABLE);
            apiClient.deleteSpot(spotId);
        });
        applyInReverse(bays, apiClient::deleteBay);
        applyInReverse(floors, apiClient::deleteFloor);
    }

    /** Applies a cleanup action in reverse creation order and tolerates individual failures. */
    private static void applyInReverse(List<String> values, Consumer<String> action) {
        for (int index = values.size() - 1; index >= 0; index--) {
            try {
                action.accept(values.get(index));
            } catch (RuntimeException cleanupFailure) {
                System.err.printf("Cleanup failed for resource '%s': %s%n",
                        values.get(index), cleanupFailure.getMessage());
            }
        }
    }
}
