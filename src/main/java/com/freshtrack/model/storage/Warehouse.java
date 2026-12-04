package com.freshtrack.model.storage;

/** Warehouse. Temperatures from Stephen's transport-storage work (approximate values). */
public class Warehouse extends Storage {

    public Warehouse() {
        super("Warehouse", 26.0);
    }

    /** Temperature in deg C at the given hour of the leg. */
    @Override
    public double tempAt(int hour) {
        int hourOfDay = hour % 24;
        if (hourOfDay >= 12 && hourOfDay <= 16) {
            return 31.0; // afternoon heat
        }
        return baseTemp;
    }
}
