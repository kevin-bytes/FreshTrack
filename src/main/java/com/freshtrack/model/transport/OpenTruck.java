package com.freshtrack.model.transport;

/** OpenTruck. Temperature values are placeholders until the data is sourced. */
public class OpenTruck extends Transport {

    public OpenTruck() {
        super("Open truck", 0.0); // TODO: real base temperature
    }

    @Override
    public double tempAt(int hour) {
        throw new UnsupportedOperationException("TODO: OpenTruck.tempAt");
    }
}
