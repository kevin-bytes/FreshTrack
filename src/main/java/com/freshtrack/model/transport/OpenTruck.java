package com.freshtrack.model.transport;

/** Open truck. Temperatures from Stephen's transport-storage work (approximate values). */
public class OpenTruck extends Transport {

    public OpenTruck() {
        super("Open truck", 28.0);
    }

    /** Temperature in deg C at the given hour of the leg. */
    @Override
    public double tempAt(int hour) {
        int hourOfDay = hour % 24;
        if (hourOfDay >= 12 && hourOfDay <= 16) {
            return 35.0; // afternoon heat
        }
        return baseTemp; // morning, evening and night
    }
}
