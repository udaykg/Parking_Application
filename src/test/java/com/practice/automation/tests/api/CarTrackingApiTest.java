package com.practice.automation.tests.api;

import com.practice.automation.api.model.GarageLayout;
import com.practice.automation.api.model.SpotStatus;
import com.practice.automation.support.ApiTestSupport;
import org.testng.annotations.Test;

import java.time.OffsetDateTime;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

/** Verifies vehicle check-in, assignment, tracking, and checkout behavior. */
public class CarTrackingApiTest extends ApiTestSupport {

    /** Verifies that a vehicle can be checked into a specifically requested available spot. */
    @Test(groups = {"api", "e2e"})
    public void carCanBeCheckedIntoASpecificAvailableSpot() {
        GarageLayout layout = fixture.createLayout("Check In");
        String spotId = fixture.createSpot(layout, "CHECKIN");
        String licensePlate = fixture.newLicensePlate("TA");

        String checkedInAt = apiClient.checkIn(licensePlate, spotId).then()
                .statusCode(201)
                .body("licensePlate", equalTo(licensePlate))
                .body("assignedSpotId", equalTo(spotId))
                .body("checkInTimestamp", notNullValue())
                .extract().path("checkInTimestamp");

        assertIsoTimestamp(checkedInAt);
        apiClient.getSpot(spotId).then()
                .statusCode(200).body("status", equalTo(SpotStatus.OCCUPIED.apiValue()));
        apiClient.getCar(licensePlate).then()
                .statusCode(200).body("assignedSpotId", equalTo(spotId));
    }

    /** Verifies that check-in can automatically assign an available spot. */
    @Test(groups = {"api", "e2e"})
    public void systemCanAutomaticallyAssignAnAvailableSpot() {
        GarageLayout layout = fixture.createLayout("Automatic Assignment");
        String spotId = fixture.createSpot(layout, "AUTO");
        String licensePlate = fixture.newLicensePlate("TA");

        apiClient.checkIn(licensePlate).then()
                .statusCode(201)
                .body("licensePlate", equalTo(licensePlate))
                .body("assignedSpotId", equalTo(spotId));
    }

    /** Verifies that checkout records its time and releases the assigned spot. */
    @Test(groups = {"api", "e2e"})
    public void checkOutRecordsTimestampAndFreesAssignedSpot() {
        GarageLayout layout = fixture.createLayout("Check Out");
        String spotId = fixture.createSpot(layout, "CHECKOUT");
        String licensePlate = fixture.newLicensePlate("TA");
        apiClient.checkIn(licensePlate, spotId).then().statusCode(201);

        String checkedOutAt = apiClient.checkOut(licensePlate).then()
                .statusCode(200)
                .body("licensePlate", equalTo(licensePlate))
                .body("assignedSpotId", equalTo(spotId))
                .body("checkInTimestamp", notNullValue())
                .body("checkOutTimestamp", notNullValue())
                .extract().path("checkOutTimestamp");

        assertIsoTimestamp(checkedOutAt);
        apiClient.getSpot(spotId).then()
                .statusCode(200).body("status", equalTo(SpotStatus.AVAILABLE.apiValue()));
    }

    /** Verifies that an occupied spot cannot be assigned to a vehicle. */
    @Test(groups = {"api", "e2e"})
    public void carCannotBeAssignedToAnOccupiedSpot() {
        GarageLayout layout = fixture.createLayout("Occupied Spot");
        String spotId = fixture.createSpot(layout, "OCCUPIED");
        apiClient.updateSpotStatus(spotId, SpotStatus.OCCUPIED).then().statusCode(200);

        apiClient.checkIn(fixture.newLicensePlate("TA"), spotId).then().statusCode(409);
    }

    /** Verifies that automatic check-in fails when the garage has no available spot. */
    @Test(groups = {"api", "e2e"})
    public void checkInFailsWhenNoSpotIsAvailable() {
        GarageLayout layout = fixture.createLayout("Full Garage");
        String spotId = fixture.createSpot(layout, "FULL");
        apiClient.updateSpotStatus(spotId, SpotStatus.OCCUPIED).then().statusCode(200);

        apiClient.checkIn(fixture.newLicensePlate("TA")).then().statusCode(409);
    }

    /** Verifies that a vehicle with an active assignment cannot check in again. */
    @Test(groups = {"api", "e2e"})
    public void sameCarCannotBeCheckedInTwice() {
        GarageLayout layout = fixture.createLayout("Duplicate Check In");
        String firstSpot = fixture.createSpot(layout, "FIRST");
        String secondSpot = fixture.createSpot(layout, "SECOND");
        String licensePlate = fixture.newLicensePlate("TA");
        apiClient.checkIn(licensePlate, firstSpot).then().statusCode(201);

        apiClient.checkIn(licensePlate, secondSpot).then().statusCode(409);
        apiClient.getSpot(secondSpot).then()
                .statusCode(200).body("status", equalTo(SpotStatus.AVAILABLE.apiValue()));
    }

    /** Verifies that a timestamp is valid ISO-8601 text with an offset. */
    private static void assertIsoTimestamp(String timestamp) {
        OffsetDateTime.parse(timestamp);
    }
}
