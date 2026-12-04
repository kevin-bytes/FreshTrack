package freshtrack;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BatchTest {

    private Batch batch() {
        return new Batch(new Tomato(), 200.0, "Techiman");
    }

    @Test
    void startsFullyFreshWithNoLoss() {
        Batch b = batch();
        assertEquals(100.0, b.getFreshness());
        assertEquals(0.0, b.lostKg());
    }

    @Test
    void applyLossReducesFreshnessAndCapsAtZero() {
        Batch b = batch();
        b.applyLoss(25.0);
        assertEquals(75.0, b.getFreshness(), 1e-9);
        b.applyLoss(500.0);
        assertEquals(0.0, b.getFreshness());
    }

    @Test
    void lostKgCalculatedBelowSellableLimit() {
        Batch b = batch();
        b.applyLoss(40.0); // freshness 60 (sellable limit)
        assertEquals(0.0, b.lostKg());
        b.applyLoss(30.0); // freshness 30 (half the limit)
        assertEquals(100.0, b.lostKg(), 1e-9);
    }

    @Test
    void badInputsRejected() {
        assertThrows(IllegalArgumentException.class, () -> batch().applyLoss(-1));
        assertThrows(IllegalArgumentException.class, () -> new Batch(null, 10, "x"));
        assertThrows(IllegalArgumentException.class, () -> new Batch(new Yam(), 0, "x"));
    }

    @Test
    void stableAsHashMapKeyWhileFreshnessChanges() {
        Batch b = batch();
        Map<Batch, String> map = new HashMap<>();
        map.put(b, "run1");
        b.applyLoss(40.0);
        assertEquals("run1", map.get(b));
        assertNotEquals(batch(), batch());
    }
}
