package com.freshtrack.model.storage;

/** Warehouse. Temperature values are placeholders until the data is sourced. */
public class Warehouse extends Storage {

    public Warehouse() {
        super("Warehouse", 0.0); // TODO: real base temperature
    }

    @Override
    public double tempAt(int hour) {
        throw new UnsupportedOperationException("TODO: Warehouse.tempAt");
    }
}
