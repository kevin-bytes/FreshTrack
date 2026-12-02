package com.freshtrack.model.storage;

/** ColdRoom. Temperature values are placeholders until the data is sourced. */
public class ColdRoom extends Storage {

    public ColdRoom() {
        super("Cold room", 0.0); // TODO: real base temperature
    }

    @Override
    public double tempAt(int hour) {
        throw new UnsupportedOperationException("TODO: ColdRoom.tempAt");
    }
}
