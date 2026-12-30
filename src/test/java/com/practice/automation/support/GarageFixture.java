package com.practice.automation.support;

import com.practice.automation.api.client.GarageApiClient;
import com.practice.automation.api.model.GarageLayout;
import com.practice.automation.api.model.ParkingScenario;

import java.util.UUID;

/** Creates unique garage resources and registers them for automatic cleanup. */
public final class GarageFixture {

    private final GarageApiClient apiClient;
    private final TestDataRegistry registry;

    /**
     * Creates a fixture backed by the API and cleanup registry.
     *
     * @param apiClient client used to create resources
     * @param registry registry that tracks created resources
     */
    GarageFixture(GarageApiClient apiClient, TestDataRegistry registry) {
        this.apiClient = apiClient;
        this.registry = registry;
    }

    /**
     * Creates a uniquely named floor and bay.
     *
     * @param label readable prefix used in resource names
     * @return identifiers for the created floor and bay
     */
    public GarageLayout createLayout(String label) {
        String suffix = uniqueSuffix();
        String floorId = apiClient.createFloor(label + " Floor " + suffix)
                .then().statusCode(201).extract().path("id.toString()");
        registry.trackFloor(floorId);

        String bayId = apiClient.createBay(floorId, label + " Bay " + suffix)
                .then().statusCode(201).extract().path("id.toString()");
        registry.trackBay(bayId);
        return new GarageLayout(floorId, bayId);
    }

    /**
     * Creates a unique parking spot in an existing layout.
     *
     * @param layout parent floor and bay identifiers
     * @param prefix readable spot identifier prefix
     * @return the created spot identifier
     */
    public String createSpot(GarageLayout layout, String prefix) {
        String suffix = uniqueSuffix().toUpperCase();
        String spotId = prefix + "-" + suffix;
        apiClient.createSpot(spotId, layout.floorId(), layout.bayId(), suffix)
                .then().statusCode(201);
        registry.trackSpot(spotId);
        return spotId;
    }

    /**
     * Creates and registers a unique test license plate.
     *
     * @param prefix readable license plate prefix
     * @return the generated license plate
     */
    public String newLicensePlate(String prefix) {
        String licensePlate = prefix + "-" + uniqueSuffix().toUpperCase();
        registry.trackCar(licensePlate);
        return licensePlate;
    }

    /**
     * Creates a complete layout, spot, and vehicle scenario.
     *
     * @param prefix readable resource prefix
     * @return identifiers needed by a parking scenario
     */
    public ParkingScenario createParkingScenario(String prefix) {
        GarageLayout layout = createLayout(prefix);
        return new ParkingScenario(createSpot(layout, prefix), newLicensePlate(prefix + "-CAR"));
    }

    /** Returns a short random value used to keep test data unique. */
    private static String uniqueSuffix() {
        return UUID.randomUUID().toString().substring(0, 8);
    }
}
