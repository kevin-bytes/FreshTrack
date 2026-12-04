package com.freshtrack.model.produce;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Checks HeatSensitiveSpoilageModel: loss = base rate x factor x factor. */
class HeatSensitiveSpoilageModelTest {

    private static final double DELTA = 1e-6;

    private final SpoilageModel model = new HeatSensitiveSpoilageModel();
    private final Produce produce = new FakeProduce();

    @Test
    void insideIdealRangeSameAsLinear() {
        // factor 1.0 -> 0.5 x 1.0 x 1.0 = 0.5, the same as the linear model
        double linear = new LinearSpoilageModel().calculateLoss(produce, 12.0);
        assertEquals(linear, model.calculateLoss(produce, 12.0), DELTA);
    }

    @Test
    void heatSquaresTheFactor() {
        // 25 deg C -> factor 2.0 -> 0.5 x 2.0 x 2.0 = 2.0
        assertEquals(2.0, model.calculateLoss(produce, 25.0), DELTA);
    }

    @Test
    void spoilsFasterThanLinearWhenHot() {
        double linear = new LinearSpoilageModel().calculateLoss(produce, 30.0);
        double heatSensitive = model.calculateLoss(produce, 30.0);
        assertTrue(heatSensitive > linear);
    }

    @Test
    void nullProduceIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> model.calculateLoss(null, 20.0));
    }
}
