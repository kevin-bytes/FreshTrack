package com.freshtrack.model.transport;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class TransportTest {

    @Test
    void openTruckIsHotterInTheAfternoon() {
        OpenTruck truck = new OpenTruck();
        assertEquals(28.0, truck.tempAt(8), 0.001);
        assertEquals(35.0, truck.tempAt(14), 0.001);
        assertEquals(35.0, truck.tempAt(24 + 14), 0.001); // next day, same hour
    }

    @Test
    void refrigeratedTruckStaysCold() {
        RefrigeratedTruck truck = new RefrigeratedTruck();
        assertEquals(10.0, truck.tempAt(0), 0.001);
        assertEquals(10.0, truck.tempAt(14), 0.001);
    }
}
