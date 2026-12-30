package com.practice.automation.tests.ui;

import com.practice.automation.api.model.ParkingScenario;
import com.practice.automation.api.model.SpotStatus;
import com.practice.automation.support.UiTestSupport;
import com.practice.automation.ui.pages.GarageDashboardPage;
import org.testng.annotations.Test;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

/** Verifies the primary parking workflows exposed by the garage dashboard. */
public class ParkingGarageUiTest extends UiTestSupport {

    /** Verifies dashboard check-in and checkout with API-level persistence checks. */
    @Test(groups = {"ui", "e2e"})
    public void userCanCheckCarInAndOutFromDashboard() {
        ParkingScenario scenario = fixture.createParkingScenario("UI");
        GarageDashboardPage dashboard = new GarageDashboardPage(driver).open();
        assertEquals(SpotStatus.AVAILABLE, dashboard.spotStatus(scenario.spotId()));

        dashboard.checkIn(scenario.licensePlate(), scenario.spotId());
        assertEquals(SpotStatus.OCCUPIED, dashboard.spotStatus(scenario.spotId()));
        apiClient.getCar(scenario.licensePlate()).then()
                .statusCode(200)
                .body("assignedSpotId", equalTo(scenario.spotId()))
                .body("checkInTimestamp", notNullValue());

        dashboard.checkOut(scenario.licensePlate(), scenario.spotId());
        assertEquals(SpotStatus.AVAILABLE, dashboard.spotStatus(scenario.spotId()));
        apiClient.getCar(scenario.licensePlate()).then()
                .statusCode(200)
                .body("checkOutTimestamp", notNullValue());
    }

    /** Verifies that the available-only filter hides occupied spots. */
    @Test(groups = {"ui", "e2e"})
    public void availableFilterHidesOccupiedSpots() {
        ParkingScenario available = fixture.createParkingScenario("AVAILABLE");
        ParkingScenario occupied = fixture.createParkingScenario("OCCUPIED");
        apiClient.updateSpotStatus(occupied.spotId(), SpotStatus.OCCUPIED).then().statusCode(200);

        GarageDashboardPage dashboard = new GarageDashboardPage(driver).open().showAvailableOnly();

        assertTrue(dashboard.isSpotDisplayed(available.spotId()));
        assertFalse(dashboard.isSpotDisplayed(occupied.spotId()));
        assertTrue(dashboard.displayedSpotStatuses().stream().allMatch(SpotStatus.AVAILABLE::equals));
    }
}
