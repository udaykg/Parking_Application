package com.practice.automation.api.model;

/** Represents the statuses supported by the parking spot API and UI. */
public enum SpotStatus {
    AVAILABLE,
    OCCUPIED;

    /**
     * Converts this enum value to the lowercase value expected by the API.
     *
     * @return the API representation of this status
     */
    public String apiValue() {
        return name().toLowerCase();
    }

    /**
     * Converts an API or UI status value to its enum representation.
     *
     * @param value status text to convert
     * @return the matching status
     */
    public static SpotStatus from(String value) {
        return valueOf(value.trim().toUpperCase());
    }
}
