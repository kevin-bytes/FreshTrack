package com.freshtrack.model.produce;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Checks LinearSpoilageModel: loss = base rate x temperature factor. */
class LinearSpoilageModelTest {

    // When comparing decimals, allow a tiny difference (0.000001) for rounding.
    private static final double DELTA = 1e-6;

    private final SpoilageModel model = new LinearSpoilageModel();
    private final Produce produce = new FakeProduce();

    @Test
    void insideIdealRangeLossIsBaseRate() {
        // 12 deg C is inside 10-15, factor 1.0 -> 0.5 x 1.0 = 0.5
        assertEquals(0.5, model.calculateLoss(produce, 12.0), DELTA);
    }

    @Test
    void heatMultipliesLossByFactor() {
        // 25 deg C -> factor 2.0 -> 0.5 x 2.0 = 1.0
        assertEquals(1.0, model.calculateLoss(produce, 25.0), DELTA);
    }

    @Test
    void hotterMeansMoreLoss() {
        double cool = model.calculateLoss(produce, 20.0);
        double hot = model.calculateLoss(produce, 35.0);
        assertTrue(hot > cool, "35 deg C should spoil faster than 20 deg C");
    }

    @Test
    void nullProduceIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> model.calculateLoss(null, 20.0));
    }
}
