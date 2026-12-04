package com.freshtrack.model.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class StorageTest {

    @Test
    void warehouseIsHotterInTheAfternoon() {
        Warehouse warehouse = new Warehouse();
        assertEquals(26.0, warehouse.tempAt(8), 0.001);
        assertEquals(31.0, warehouse.tempAt(12), 0.001);
    }

    @Test
    void coldRoomStaysCold() {
        ColdRoom room = new ColdRoom();
        assertEquals(8.0, room.tempAt(0), 0.001);
        assertEquals(8.0, room.tempAt(15), 0.001);
    }
}
