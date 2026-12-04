package com.freshtrack.simulation;

import com.freshtrack.model.storage.Warehouse;
import com.freshtrack.model.transport.OpenTruck;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JourneyTotalsTest {
    @Test
    void totalHoursAddsUpAllLegs() {
        Journey journey = new Journey();
        journey.addLeg(new JourneyLeg(new Warehouse(), 2));
        journey.addLeg(new JourneyLeg(new OpenTruck(), 6));

        assertEquals(8, journey.totalHours());
    }

    @Test
    void emptyJourneyIsInvalidAndNullLegIsRejected() {
        Journey journey = new Journey();

        assertThrows(InvalidJourneyException.class, journey::validate);
        assertThrows(InvalidJourneyException.class, () -> journey.addLeg(null));
    }
}
