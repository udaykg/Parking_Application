package com.practice.automation.tests.api;

import com.practice.automation.api.model.GarageLayout;
import com.practice.automation.api.model.SpotStatus;
import com.practice.automation.support.ApiTestSupport;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;

import static com.practice.automation.api.assertions.SpotAssertions.assertAllSpotsHaveStatus;
import static com.practice.automation.api.assertions.SpotAssertions.assertContainsSpot;
import static com.practice.automation.api.assertions.SpotAssertions.assertDoesNotContainSpot;
import static org.hamcrest.Matchers.equalTo;

/** Verifies floor, bay, and parking spot management through the API. */
public class GarageLayoutApiTest extends ApiTestSupport {

    /** Verifies that floors and bays can be updated, retrieved, and deleted. */
    @Test(groups = {"api", "e2e"})
    public void floorAndBayCanBeManaged() {
        GarageLayout layout = fixture.createLayout("Manage");

        apiClient.updateFloor(layout.floorId(), "Updated Floor")
                .then().statusCode(200).body("name", equalTo("Updated Floor"));
        apiClient.getFloor(layout.floorId())
                .then().statusCode(200).body("name", equalTo("Updated Floor"));

        apiClient.updateBay(layout.bayId(), "Updated Bay")
                .then().statusCode(200).body("name", equalTo("Updated Bay"));
        apiClient.getBay(layout.bayId())
                .then().statusCode(200).body("name", equalTo("Updated Bay"));

        apiClient.deleteBay(layout.bayId()).then().statusCode(204);
        apiClient.getBay(layout.bayId()).then().statusCode(404);
        apiClient.deleteFloor(layout.floorId()).then().statusCode(204);
        apiClient.getFloor(layout.floorId()).then().statusCode(404);
    }

    /** Verifies required spot fields and the default available status. */
    @Test(groups = {"api", "e2e"})
    public void spotContainsEveryRequiredFieldAndDefaultsToAvailable() {
        GarageLayout layout = fixture.createLayout("Required Fields");
        String spotId = fixture.createSpot(layout, "E2E");
        String spotNumber = spotId.substring(spotId.indexOf('-') + 1);

        apiClient.getSpot(spotId).then()
                .statusCode(200)
                .body("spotId", equalTo(spotId))
                .body("floorId.toString()", equalTo(layout.floorId()))
                .body("bayId.toString()", equalTo(layout.bayId()))
                .body("spotNumber", equalTo(spotNumber))
                .body("status", equalTo(SpotStatus.AVAILABLE.apiValue()));
    }

    /** Verifies complete spot listing and available-only filtering. */
    @Test(groups = {"api", "e2e"})
    public void allSpotsAreListedAndAvailableEndpointFiltersOccupiedSpots() {
        GarageLayout layout = fixture.createLayout("Availability");
        String availableSpot = fixture.createSpot(layout, "AVAILABLE");
        String occupiedSpot = fixture.createSpot(layout, "OCCUPIED");
        apiClient.updateSpotStatus(occupiedSpot, SpotStatus.OCCUPIED).then().statusCode(200);

        List<Map<String, Object>> allSpots = apiClient.listSpots()
                .then().statusCode(200).extract().jsonPath().getList("$");
        assertContainsSpot(allSpots, availableSpot, SpotStatus.AVAILABLE);
        assertContainsSpot(allSpots, occupiedSpot, SpotStatus.OCCUPIED);

        List<Map<String, Object>> availableSpots = apiClient.listAvailableSpots()
                .then().statusCode(200).extract().jsonPath().getList("$");
        assertContainsSpot(availableSpots, availableSpot, SpotStatus.AVAILABLE);
        assertDoesNotContainSpot(availableSpots, occupiedSpot);
        assertAllSpotsHaveStatus(availableSpots, SpotStatus.AVAILABLE);
    }

    /** Verifies that a spot can transition between occupied and available. */
    @Test(groups = {"api", "e2e"})
    public void spotStatusCanBeChangedInBothDirections() {
        GarageLayout layout = fixture.createLayout("Status");
        String spotId = fixture.createSpot(layout, "STATUS");

        apiClient.updateSpotStatus(spotId, SpotStatus.OCCUPIED)
                .then().statusCode(200).body("status", equalTo(SpotStatus.OCCUPIED.apiValue()));
        apiClient.getSpot(spotId)
                .then().statusCode(200).body("status", equalTo(SpotStatus.OCCUPIED.apiValue()));

        apiClient.updateSpotStatus(spotId, SpotStatus.AVAILABLE)
                .then().statusCode(200).body("status", equalTo(SpotStatus.AVAILABLE.apiValue()));
        apiClient.getSpot(spotId)
                .then().statusCode(200).body("status", equalTo(SpotStatus.AVAILABLE.apiValue()));
    }

    /** Verifies that the API rejects a duplicate spot identifier. */
    @Test(groups = {"api", "e2e"})
    public void duplicateSpotIdentifierIsRejected() {
        GarageLayout layout = fixture.createLayout("Duplicate");
        String spotId = fixture.createSpot(layout, "DUPLICATE");

        Response duplicate = apiClient.createSpot(
                spotId,
                layout.floorId(),
                layout.bayId(),
                "different-number"
        );
        duplicate.then().statusCode(409);
    }
}
