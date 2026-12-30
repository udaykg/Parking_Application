# Requirements, Test Coverage, and Assumptions

This document records how the requirements in `Building-project.pdf` are tested and defines the contract assumed by this black-box framework.

## Traceability

| ID | Source requirement | Automated coverage |
| --- | --- | --- |
| GL-01 | Manage floors within a garage | `GarageLayoutApiTest.floorAndBayCanBeManaged` creates, reads, updates, and deletes a floor. |
| GL-02 | Manage bays within a floor | `GarageLayoutApiTest.floorAndBayCanBeManaged` creates a bay under a floor, verifies the relationship, updates it, and deletes it. |
| PS-01 | Define spots with unique identifiers and required fields | `spotContainsEveryRequiredFieldAndDefaultsToAvailable` verifies spot ID, floor, bay, spot number, and initial status. `duplicateSpotIdentifierIsRejected` verifies uniqueness. |
| PS-02 | List all spots with availability | `allSpotsAreListedWithAvailabilityAndAvailableEndpointFiltersOccupiedSpots` verifies both available and occupied spots in the complete list. |
| PS-03 | Retrieve only available spots | The same test verifies that the available endpoint excludes occupied spots and contains no non-available status. |
| PS-04 | Mark a spot occupied or available | `spotStatusCanBeChangedInBothDirections` verifies both transitions and persistence. |
| CT-01 | Check a car into an available spot | `carCanBeCheckedIntoASpecificAvailableSpot` verifies the assignment and the spot transition. |
| CT-02 | Assign an available spot automatically | `systemCanAutomaticallyAssignAnAvailableSpot` checks in without a spot ID and verifies the assigned spot. |
| CT-03 | Prevent assignment to an occupied spot | `carCannotBeAssignedToAnOccupiedSpot` expects a conflict. |
| CT-04 | Handle a full garage | `checkInFailsWhenNoSpotIsAvailable` expects a conflict when no spot is available. |
| CT-05 | Prevent duplicate active check-ins | `sameCarCannotBeCheckedInTwice` verifies one active assignment per plate and no side effect on the second spot. |
| CT-06 | Check out and free the spot | `checkOutRecordsTimestampAndFreesAssignedSpot` verifies the check-out response and available spot status. |
| CT-07 | Track check-in and check-out timestamps | Check-in and check-out tests require non-null, ISO-8601 timestamps; the car remains queryable after checkout. |
| UI-01 | UI consumes the API and demonstrates car tracking | `ParkingGarageUiTest.userCanCheckCarInAndOutFromDashboard` seeds through the API, acts through the browser, and verifies persisted API state. |
| UI-02 | UI demonstrates availability | `ParkingGarageUiTest.availableFilterHidesOccupiedSpots` verifies the available-only browser view. |
| SEC-01 | No authentication required | All clients intentionally send no credentials. |

## Assumed REST contract

The source document specifies behavior, not routes or schemas. The following contract is therefore assumed. If the implementation differs, change the API mapping in `api/client/GarageApiClient` and, where field names differ, the assertions.

| Operation | Method and path | Request/response assumption |
| --- | --- | --- |
| Create/list floor | `POST /api/floors` | Request `{ "name": string }`; response `201` with `id`, `name`. |
| Read/update/delete floor | `GET/PUT/DELETE /api/floors/{id}` | Update uses the create schema; delete returns `204`; missing resource returns `404`. |
| Create bay | `POST /api/floors/{floorId}/bays` | Request `{ "name": string }`; response `201` with `id`, `name`, `floorId`. |
| Read/update/delete bay | `GET/PUT/DELETE /api/bays/{id}` | Update uses `{ "name": string }`; delete returns `204`. |
| Create spot | `POST /api/spots` | Request contains `spotId`, `floorId`, `bayId`, `spotNumber`; response `201`. |
| Read/list/delete spot | `GET /api/spots/{spotId}`, `GET /api/spots`, `DELETE /api/spots/{spotId}` | List response is a top-level JSON array. |
| List available spots | `GET /api/spots/available` | Returns a top-level JSON array containing only `status: "available"`. |
| Update spot status | `PATCH /api/spots/{spotId}/status` | Request `{ "status": "available" | "occupied" }`; response `200`. |
| Check in | `POST /api/cars/check-in` | Request requires `licensePlate`; optional `spotId` requests a specific spot. Response `201`. |
| Read car | `GET /api/cars/{licensePlate}` | Returns current/historical assignment and timestamps. |
| Check out | `POST /api/cars/{licensePlate}/check-out` | Response `200` includes `licensePlate`, `assignedSpotId`, `checkInTimestamp`, and `checkOutTimestamp`. |

Conflict conditions—duplicate spot IDs, occupied spot assignment, duplicate active check-in, and no available spot—return HTTP `409`.

## Assumed UI test contract

Stable `data-testid` attributes are treated as the UI automation contract:

| Element | Selector |
| --- | --- |
| Dashboard root | `garage-dashboard` |
| Spot row | `spot-{spotId}` |
| Status inside a spot row | `spot-status` |
| License plate input | `license-plate-input` |
| Spot `<select>` | `spot-select`, with option value equal to the spot ID |
| Check-in button | `check-in-button` |
| Active car row | `car-{licensePlate}` |
| Checkout button inside car row | `check-out-button` |
| Available-only control | `available-only-filter` |

The dashboard updates after successful actions without a manual page refresh.

## Additional assumptions and boundaries

1. A single garage is in scope. Garage identity and multi-garage tenancy are not represented in the source requirements.
2. “Manage” is interpreted as create, read, update, and delete for floors and bays. Delete endpoints are also needed for isolated automated cleanup.
3. IDs may be numeric or strings for floors and bays; tests normalize them to strings. Spot IDs and license plates are strings and comparisons are case-sensitive.
4. New spots start as `available`. Status values are lowercase JSON strings: `available` and `occupied`.
5. Timestamps are server-generated ISO-8601 values with an offset, for example `2026-12-29T10:30:00Z`.
6. A checked-out car record remains retrievable so both timestamps can be audited. Only one active parking assignment is allowed per license plate.
7. Directly marking a spot occupied does not require creating a car record. Checking a car out always returns its assigned spot to available.
8. Tests require an empty or test-dedicated environment where their generated IDs will not collide. They do not delete data they did not create.
9. Authentication, authorization, roles, payments, reservations, vehicle metadata, capacity rules, accessibility/EV spot types, pagination, sorting, and localization are outside the supplied scope.
10. Security, performance, load, accessibility, deployment, and concurrency testing are not asserted because the document asks only for initial functional behavior and provides no measurable acceptance criteria for those qualities.
11. The framework does not start or implement the system under test. API and UI base URLs are externally configurable to support local, container, or deployed environments.
