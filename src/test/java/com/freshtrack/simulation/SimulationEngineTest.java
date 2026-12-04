package com.freshtrack.simulation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SimulationEngineTest {

    private final SimulationEngine engine = new SimulationEngine();

    @Test
    void listsTheAgreedOptions() {
        assertEquals(4, engine.produceTypes().size());
        assertFalse(engine.transportTypes().isEmpty());
        assertFalse(engine.storageTypes().isEmpty());
    }

    @Test
    void runsAFullJourneyForEveryProduce() {
        for (String produce : engine.produceTypes()) {
            Results open = engine.run(new Scenario(produce, 500, "Techiman",
                    "Open truck", 6, "Warehouse", 12));
            Results cold = engine.run(new Scenario(produce, 500, "Techiman",
                    "Refrigerated truck", 6, "Cold room", 12));

            assertEquals(19, open.conditions().size(), produce + ": hour 0 plus 18 hours");
            assertTrue(open.finalFreshness() < 100, produce + " should lose freshness");
            if (!produce.equals("Yam")) { // yam gets chilling injury below 12 deg C, so cold can be worse
                assertTrue(cold.finalFreshness() >= open.finalFreshness(),
                        produce + ": the cold setup should not be worse than the open one");
            }
        }
    }
}
