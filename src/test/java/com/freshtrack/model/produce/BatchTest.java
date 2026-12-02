package com.freshtrack.model.produce;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BatchTest {

    @Test
    void newBatchIsFullyFresh() {
        Batch batch = new Batch(new Tomato(), 500, "Techiman");
        assertEquals(100.0, batch.getFreshness());
        assertEquals(500, batch.getQuantityKg());
    }
}
