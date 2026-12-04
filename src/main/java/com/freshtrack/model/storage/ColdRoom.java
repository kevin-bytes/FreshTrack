package com.freshtrack.model.storage;

/** Cold room. Temperatures from Stephen's transport-storage work (approximate values). */
public class ColdRoom extends Storage {

    public ColdRoom() {
        super("Cold room", 8.0);
    }

    /** Temperature in deg C at the given hour of the leg. */
    @Override
    public double tempAt(int hour) {
        return baseTemp;
    }
}
