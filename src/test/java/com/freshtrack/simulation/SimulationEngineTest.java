package com.freshtrack.simulation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class SimulationEngineTest {

    private final SimulationEngine engine = new SimulationEngine();

    @Test
    void listsTheAgreedOptions() {
        assertEquals(4, engine.produceTypes().size());
        assertFalse(engine.transportTypes().isEmpty());
        assertFalse(engine.storageTypes().isEmpty());
    }
}
