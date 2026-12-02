package com.freshtrack.simulation;

import com.freshtrack.model.storage.Warehouse;
import com.freshtrack.model.transport.OpenTruck;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JourneyTest {

    @Test
    void keepsLegsInOrder() {
        Journey journey = new Journey();
        journey.addLeg(new JourneyLeg(new Warehouse(), 2));
        journey.addLeg(new JourneyLeg(new OpenTruck(), 6));

        assertEquals(2, journey.getLegs().size());
        assertEquals("Warehouse", journey.getLegs().get(0).getStageName());
        assertEquals("Open truck", journey.getLegs().get(1).getStageName());
    }
}
