package com.freshtrack.model.produce;

/** Tomato. Values are placeholders until the produce data is sourced (see docs/DATA_FORMAT.md). */
public class Tomato extends Produce {

    public Tomato() {
        super("Tomato", 0.0, 0.0, 0.0); // TODO: real idealMin, idealMax, baseRate
    }

    @Override
    public double getBaseRate() {
        return baseRate;
    }
}
