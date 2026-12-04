package com.freshtrack.model.produce;

/** Yam. Values are placeholders until the produce data is sourced (see docs/DATA_FORMAT.md). */
public class Yam extends Produce {

    public Yam() {
        super("Yam", 0.0, 0.0, 0.0); // TODO: real idealMin, idealMax, baseRate
    }

    @Override
    public double getBaseRate() {
        return baseRate;
    }
}
