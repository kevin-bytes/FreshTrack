package com.freshtrack.model.produce;

/** Test-only produce with fixed numbers, used until Produce.tempFactor is written. */
class FakeProduce extends Produce {
    FakeProduce() {
        super("Fake", 10.0, 15.0, 0.5);
    }

    @Override
    public double getBaseRate() {
        return baseRate;
    }

    @Override
    public double tempFactor(double t) {
        if (t <= idealMax) {
            return 1.0;
        }
        return 1.0 + (t - idealMax) * 0.1;
    }
}
