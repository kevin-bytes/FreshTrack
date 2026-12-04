package com.freshtrack.simulation;

import com.freshtrack.model.produce.Batch;
import com.freshtrack.model.produce.Produce;
import com.freshtrack.model.produce.SpoilageModel;
import com.freshtrack.model.storage.Storage;
import com.freshtrack.model.transport.Transport;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests Simulation with pretend model parts, because the real Batch, Produce, Transport and
 * Storage methods are still TODO in other people's areas. Swap in the real classes later.
 */
class SimulationTest {

    /** A pretend batch that really loses freshness, so no real Batch method is needed. */
    private static class FakeBatch extends Batch {
        private double fresh = 100.0;

        FakeBatch() {
            super(new Produce("Fake", 10, 15, 0.5) {
                @Override
                public double getBaseRate() {
                    return baseRate;
                }
            }, 100, "Test");
        }

        @Override
        public void applyLoss(double loss) {
            fresh = Math.max(0, fresh - loss);
        }

        @Override
        public double getFreshness() {
            return fresh;
        }

        @Override
        public double lostKg() {
            return getQuantityKg() * (100 - fresh) / 100;
        }
    }

    private static Transport truck(double temp) {
        return new Transport("Test truck", temp) {
            @Override
            public double tempAt(int hour) {
                return baseTemp;
            }
        };
    }

    private static Storage store(double temp) {
        return new Storage("Test store", temp) {
            @Override
            public double tempAt(int hour) {
                return baseTemp;
            }
        };
    }

    private final SpoilageModel oneAHour = (p, t) -> 1.0;

    @Test
    void recordsOneConditionPerHourPlusTheStart() {
        Journey journey = new Journey();
        journey.addLeg(new JourneyLeg(store(10), 2));
        journey.addLeg(new JourneyLeg(truck(30), 3));

        List<Condition> result = new Simulation(oneAHour).run(new FakeBatch(), journey);

        assertEquals(6, result.size());
        assertEquals(0, result.get(0).getHour());
        assertEquals(5, result.get(5).getHour());
    }

    @Test
    void freshnessFallsByTheModelLossEachHour() {
        Journey journey = new Journey();
        journey.addLeg(new JourneyLeg(truck(30), 3));

        List<Condition> result = new Simulation(oneAHour).run(new FakeBatch(), journey);

        assertEquals(100.0, result.get(0).getFreshness());
        assertEquals(99.0, result.get(1).getFreshness());
        assertEquals(97.0, result.get(3).getFreshness());
    }

    @Test
    void usesTheTemperatureOfEachLeg() {
        Journey journey = new Journey();
        journey.addLeg(new JourneyLeg(store(10), 1));
        journey.addLeg(new JourneyLeg(truck(30), 1));

        List<Condition> result = new Simulation(oneAHour).run(new FakeBatch(), journey);

        assertEquals(10.0, result.get(1).getTemperature());
        assertEquals(30.0, result.get(2).getTemperature());
    }

    @Test
    void remembersConditionsAndReportsLostKg() {
        Journey journey = new Journey();
        journey.addLeg(new JourneyLeg(truck(30), 10));
        Simulation simulation = new Simulation(oneAHour);
        FakeBatch batch = new FakeBatch();

        simulation.run(batch, journey);

        assertEquals(11, simulation.getConditions(batch).size());
        assertEquals(10.0, simulation.lostKg(batch), 0.0001);
        assertTrue(simulation.getConditions(new FakeBatch()).isEmpty());
    }

    @Test
    void rejectsBadInput() {
        Simulation simulation = new Simulation(oneAHour);
        Journey empty = new Journey();

        assertThrows(InvalidJourneyException.class, () -> simulation.run(new FakeBatch(), empty));
        assertThrows(InvalidJourneyException.class, () -> simulation.run(null, empty));
        assertThrows(InvalidJourneyException.class, () -> simulation.run(new FakeBatch(), null));
        assertThrows(InvalidJourneyException.class, () -> new Simulation(null));
    }
}
