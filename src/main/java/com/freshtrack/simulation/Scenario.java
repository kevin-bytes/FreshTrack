package com.freshtrack.simulation;

/**
 * What the user picks on the Setup screen, as plain values.
 * The UI builds one of these; SimulationEngine turns it into model objects.
 * Type names must be ones returned by SimulationEngine (e.g. "Tomato", "Open truck").
 */
public record Scenario(
        String produceType,
        double quantityKg,
        String origin,
        String transportType,
        int transportHours,
        String storageType,
        int storageHours) {
}
