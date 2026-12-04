package com.freshtrack.simulation;

import com.freshtrack.model.storage.Storage;
import com.freshtrack.model.transport.Transport;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JourneyLegTest {
    private static Transport truck() {
        return new Transport("Test truck", 20) {
            @Override
            public double tempAt(int hour) {
                return baseTemp + hour;
            }
        };
    }

    private static Storage store() {
        return new Storage("Test store", 5) {
            @Override
            public double tempAt(int hour) {
                return baseTemp;
            }
        };
    }

    @Test
    void transportLegTakesNameAndTemperatureFromTheTransport() {
        JourneyLeg leg = new JourneyLeg(truck(), 3);

        assertEquals("Test truck", leg.getStageName());
        assertEquals(3, leg.getHours());
        assertEquals(22.0, leg.tempAt(2));
        assertNull(leg.getStorage());
    }

    @Test
    void storageLegTakesNameAndTemperatureFromTheStorage() {
        JourneyLeg leg = new JourneyLeg(store(), 4);

        assertEquals("Test store", leg.getStageName());
        assertEquals(5.0, leg.tempAt(0));
        assertNull(leg.getTransport());
    }

    @Test
    void rejectsInvalidLegs() {
        assertThrows(InvalidJourneyException.class, () -> new JourneyLeg(truck(), 0));
        assertThrows(InvalidJourneyException.class, () -> new JourneyLeg(store(), -1));
        assertThrows(InvalidJourneyException.class, () -> new JourneyLeg((Transport) null, 2));
        assertThrows(InvalidJourneyException.class, () -> new JourneyLeg((Storage) null, 2));
    }

    @Test
    void tempAtRejectsAnHourOutsideTheLeg() {
        JourneyLeg leg = new JourneyLeg(truck(), 3);

        assertThrows(InvalidJourneyException.class, () -> leg.tempAt(3));
        assertThrows(InvalidJourneyException.class, () -> leg.tempAt(-1));
    }
}
