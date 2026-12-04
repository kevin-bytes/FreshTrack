package com.freshtrack.model.transport;

/** Refrigerated truck. Temperatures from Stephen's transport-storage work (approximate values). */
public class RefrigeratedTruck extends Transport {

    public RefrigeratedTruck() {
        super("Refrigerated truck", 10.0);
    }

    /** Temperature in deg C at the given hour of the leg. */
    @Override
    public double tempAt(int hour) {
        return baseTemp;
    }
}
