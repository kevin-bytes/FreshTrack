package com.freshtrack.model.produce;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class ProduceTest {
    @Test void factorIsOneInsideAndBelowIdealRange() {
        Produce t = new Tomato();
        assertEquals(1.0, t.tempFactor(12.0), 1e-9);
        assertEquals(1.0, t.tempFactor(15.0), 1e-9);
        assertEquals(1.0, t.tempFactor(2.0), 1e-9);
    }
    @Test void factorRisesLinearlyAboveRange() {
        assertEquals(1.0 + 0.15 * 17, new Tomato().tempFactor(32.0), 1e-9);
    }
    @Test void mangoMoreHeatSensitiveThanTomato() {
        assertTrue(new Mango().tempFactor(35.0) > new Tomato().tempFactor(35.0));
    }
    @Test void yamSuffersChillingInjuryBelowRange() {
        Produce y = new Yam();
        assertEquals(1.0 + 0.8 * 8, y.tempFactor(4.0), 1e-9);
        assertTrue(y.tempFactor(4.0) > y.tempFactor(14.0));
    }
    @Test void yamUsesNormalHeatRuleAboveRange() {
        assertEquals(1.0 + 0.05 * 16, new Yam().tempFactor(32.0), 1e-9);
    }
    @Test void polymorphicBaseRates() {
        Produce[] all = { new Tomato(), new Yam(), new Maize(), new Mango() };
        for (Produce p : all) assertTrue(p.getBaseRate() > 0, p.getName());
        assertEquals(1.0, all[0].getBaseRate(), 1e-9);
        assertEquals(0.3, all[1].getBaseRate(), 1e-9);
    }
    @Test void defaultSellableLimitIsSixty() {
        assertEquals(60.0, new Tomato().getSellableLimit(), 1e-9);
    }
    @Test void invalidRangeRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Produce("Bad", 20, 10, 1, 0.1) {
            @Override public double getBaseRate() { return 1; }
        });
    }
}
