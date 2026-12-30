package com.practice.automation.api.client;

import com.practice.automation.api.model.SpotStatus;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Map;

import static io.restassured.RestAssured.given;

/**
 * Provides typed operations for the Parking Garage REST API.
 *
 * <p>The client centralizes endpoint paths, request setup, and HTTP mechanics so tests can
 * describe business behavior instead of low-level requests.</p>
 */
public final class GarageApiClient {

    private static final String API_BASE_PATH = "/api";
    private final RequestSpecification requestSpec;

    /**
     * Creates a client configured for a specific application instance.
     *
     * @param baseUrl base URL of the running application
     */
    public GarageApiClient(String baseUrl) {
        requestSpec = new RequestSpecBuilder()
                .setBaseUri(baseUrl)
                .setBasePath(API_BASE_PATH)
                .setContentType(ContentType.JSON)
                .build();
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    /**
     * Creates a garage floor.
     *
     * @param name display name of the floor
     * @return the API response
     */
    public Response createFloor(String name) {
        return post("/floors", Map.of("name", name));
    }

    /**
     * Retrieves a floor by identifier.
     *
     * @param id floor identifier
     * @return the API response
     */
    public Response getFloor(String id) {
        return get("/floors/{id}", id);
    }

    /**
     * Updates a floor name.
     *
     * @param id floor identifier
     * @param name replacement name
     * @return the API response
     */
    public Response updateFloor(String id, String name) {
        return put("/floors/{id}", id, Map.of("name", name));
    }

    /**
     * Deletes a floor.
     *
     * @param id floor identifier
     * @return the API response
     */
    public Response deleteFloor(String id) {
        return delete("/floors/{id}", id);
    }

    /**
     * Creates a bay within a floor.
     *
     * @param floorId parent floor identifier
     * @param name display name of the bay
     * @return the API response
     */
    public Response createBay(String floorId, String name) {
        return post("/floors/{floorId}/bays", floorId, Map.of("name", name));
    }

    /**
     * Retrieves a bay by identifier.
     *
     * @param id bay identifier
     * @return the API response
     */
    public Response getBay(String id) {
        return get("/bays/{id}", id);
    }

    /**
     * Updates a bay name.
     *
     * @param id bay identifier
     * @param name replacement name
     * @return the API response
     */
    public Response updateBay(String id, String name) {
        return put("/bays/{id}", id, Map.of("name", name));
    }

    /**
     * Deletes a bay.
     *
     * @param id bay identifier
     * @return the API response
     */
    public Response deleteBay(String id) {
        return delete("/bays/{id}", id);
    }

    /**
     * Creates a parking spot within a floor and bay.
     *
     * @param spotId unique external spot identifier
     * @param floorId parent floor identifier
     * @param bayId parent bay identifier
     * @param spotNumber display number of the spot
     * @return the API response
     */
    public Response createSpot(String spotId, String floorId, String bayId, String spotNumber) {
        return post("/spots", Map.of(
                "spotId", spotId,
                "floorId", floorId,
                "bayId", bayId,
                "spotNumber", spotNumber
        ));
    }

    /**
     * Retrieves a parking spot by identifier.
     *
     * @param id spot identifier
     * @return the API response
     */
    public Response getSpot(String id) {
        return get("/spots/{id}", id);
    }

    /**
     * Retrieves every parking spot.
     *
     * @return the API response
     */
    public Response listSpots() {
        return get("/spots");
    }

    /**
     * Retrieves only available parking spots.
     *
     * @return the API response
     */
    public Response listAvailableSpots() {
        return get("/spots/available");
    }

    /**
     * Changes a parking spot's status.
     *
     * @param id spot identifier
     * @param status new spot status
     * @return the API response
     */
    public Response updateSpotStatus(String id, SpotStatus status) {
        return patch("/spots/{id}/status", id, Map.of("status", status.apiValue()));
    }

    /**
     * Deletes a parking spot.
     *
     * @param id spot identifier
     * @return the API response
     */
    public Response deleteSpot(String id) {
        return delete("/spots/{id}", id);
    }

    /**
     * Checks a vehicle into a requested spot.
     *
     * @param licensePlate vehicle license plate
     * @param spotId requested spot identifier
     * @return the API response
     */
    public Response checkIn(String licensePlate, String spotId) {
        return post("/cars/check-in", Map.of("licensePlate", licensePlate, "spotId", spotId));
    }

    /**
     * Checks a vehicle in and lets the system assign an available spot.
     *
     * @param licensePlate vehicle license plate
     * @return the API response
     */
    public Response checkIn(String licensePlate) {
        return post("/cars/check-in", Map.of("licensePlate", licensePlate));
    }

    /**
     * Retrieves the parking record for a vehicle.
     *
     * @param licensePlate vehicle license plate
     * @return the API response
     */
    public Response getCar(String licensePlate) {
        return get("/cars/{licensePlate}", licensePlate);
    }

    /**
     * Checks a vehicle out of its assigned spot.
     *
     * @param licensePlate vehicle license plate
     * @return the API response
     */
    public Response checkOut(String licensePlate) {
        return post("/cars/{licensePlate}/check-out", licensePlate, Map.of());
    }

    /** Sends a GET request to a path without parameters. */
    private Response get(String path) {
        return given().spec(requestSpec).when().get(path);
    }

    /** Sends a GET request to a path containing one path parameter. */
    private Response get(String path, Object pathParameter) {
        return givenWithPathParameter(path, pathParameter).when().get(path);
    }

    /** Sends a POST request with a JSON body. */
    private Response post(String path, Map<String, ?> body) {
        return given().spec(requestSpec).body(body).when().post(path);
    }

    /** Sends a POST request with one path parameter and a JSON body. */
    private Response post(String path, Object pathParameter, Map<String, ?> body) {
        return givenWithPathParameter(path, pathParameter).body(body).when().post(path);
    }

    /** Sends a PUT request with one path parameter and a JSON body. */
    private Response put(String path, Object pathParameter, Map<String, ?> body) {
        return givenWithPathParameter(path, pathParameter).body(body).when().put(path);
    }

    /** Sends a PATCH request with one path parameter and a JSON body. */
    private Response patch(String path, Object pathParameter, Map<String, ?> body) {
        return givenWithPathParameter(path, pathParameter).body(body).when().patch(path);
    }

    /** Sends a DELETE request to a path containing one path parameter. */
    private Response delete(String path, Object pathParameter) {
        return givenWithPathParameter(path, pathParameter).when().delete(path);
    }

    /** Builds a request and binds the value to the path's placeholder. */
    private RequestSpecification givenWithPathParameter(String path, Object value) {
        return given().spec(requestSpec).pathParam(parameterName(path), value);
    }

    /** Extracts the first placeholder name from a templated path. */
    private static String parameterName(String path) {
        int start = path.indexOf('{') + 1;
        int end = path.indexOf('}');
        return path.substring(start, end);
    }
}
