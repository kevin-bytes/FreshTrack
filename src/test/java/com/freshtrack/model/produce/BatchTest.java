package com.freshtrack.model.produce;

import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class BatchTest {
    private Batch batch() { return new Batch(new Tomato(), 200.0, "Techiman"); }

    @Test void startsFullyFreshWithNoLoss() {
        Batch b = batch();
        assertEquals(100.0, b.getFreshness());
        assertEquals(0.0, b.lostKg());
    }
    @Test void applyLossReducesFreshness() {
        Batch b = batch(); b.applyLoss(25.0);
        assertEquals(75.0, b.getFreshness(), 1e-9);
    }
    @Test void freshnessNeverBelowZero() {
        Batch b = batch(); b.applyLoss(500.0);
        assertEquals(0.0, b.getFreshness());
    }
    @Test void nothingLostAtOrAboveSellableLimit() {
        Batch b = batch(); b.applyLoss(20.0);   // freshness 80
        assertEquals(0.0, b.lostKg());
        b.applyLoss(20.0);                       // freshness 60
        assertEquals(0.0, b.lostKg());
    }
    @Test void halfLostAtHalfTheLimit() {
        Batch b = batch(); b.applyLoss(70.0);   // freshness 30
        assertEquals(100.0, b.lostKg(), 1e-9);
    }
    @Test void wholeBatchLostAtZeroFreshness() {
        Batch b = batch(); b.applyLoss(100.0);
        assertEquals(200.0, b.lostKg(), 1e-9);
    }
    @Test void negativeLossRejected() {
        assertThrows(IllegalArgumentException.class, () -> batch().applyLoss(-1));
    }
    @Test void badConstructorArgsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Batch(null, 10, "x"));
        assertThrows(IllegalArgumentException.class, () -> new Batch(new Yam(), 0, "x"));
    }
    @Test void stableAsHashMapKeyWhileFreshnessChanges() {
        Batch b = batch();
        Map<Batch, String> map = new HashMap<>();
        map.put(b, "run1");
        b.applyLoss(40.0);
        assertEquals("run1", map.get(b));
    }
    @Test void differentBatchesAreNotEqual() {
        assertNotEquals(batch(), batch());
    }
}
