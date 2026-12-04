package com.freshtrack.model.produce;

/** Maize. Values are placeholders until the produce data is sourced (see docs/DATA_FORMAT.md). */
public class Maize extends Produce {

    public Maize() {
        super("Maize", 0.0, 0.0, 0.0); // TODO: real idealMin, idealMax, baseRate
    }

    @Override
    public double getBaseRate() {
        return baseRate;
    }
}
