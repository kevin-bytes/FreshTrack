package com.freshtrack.model.produce;

/** Mango. Values are placeholders until the produce data is sourced (see docs/DATA_FORMAT.md). */
public class Mango extends Produce {

    public Mango() {
        super("Mango", 0.0, 0.0, 0.0); // TODO: real idealMin, idealMax, baseRate
    }

    @Override
    public double getBaseRate() {
        return baseRate;
    }
}
