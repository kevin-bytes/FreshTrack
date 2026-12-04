package com.freshtrack.model.transport;

/** RefrigeratedTruck. Temperature values are placeholders until the data is sourced. */
public class RefrigeratedTruck extends Transport {

    public RefrigeratedTruck() {
        super("Refrigerated truck", 0.0); // TODO: real base temperature
    }

    @Override
    public double tempAt(int hour) {
        throw new UnsupportedOperationException("TODO: RefrigeratedTruck.tempAt");
    }
}
