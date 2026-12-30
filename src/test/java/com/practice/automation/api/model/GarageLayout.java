package com.practice.automation.api.model;

/**
 * Identifies the floor and bay that form a reusable garage test layout.
 *
 * @param floorId identifier of the created floor
 * @param bayId identifier of the created bay
 */
public record GarageLayout(String floorId, String bayId) {
}
