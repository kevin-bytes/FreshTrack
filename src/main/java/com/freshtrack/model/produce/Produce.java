package com.freshtrack.model.produce;

/**
 * A type of fresh produce with its own spoilage behaviour.
 * Subclasses (Tomato, Yam, Maize, Mango) set the values and override {@link #getBaseRate()}.
 *
 * Owner area: model.produce
 */
public abstract class Produce {

    protected String name;
    /** Lowest temperature (deg C) of the ideal storage range. */
    protected double idealMin;
    /** Highest temperature (deg C) of the ideal storage range. */
    protected double idealMax;
    /** Freshness points lost per hour inside the ideal range. */
    protected double baseRate;

    protected Produce(String name, double idealMin, double idealMax, double baseRate) {
        this.name = name;
        this.idealMin = idealMin;
        this.idealMax = idealMax;
        this.baseRate = baseRate;
    }

    public String getName() {
        return name;
    }

    public double getIdealMin() {
        return idealMin;
    }

    public double getIdealMax() {
        return idealMax;
    }

    /** Freshness points lost per hour inside the ideal range. */
    public abstract double getBaseRate();

    /**
     * How much faster this produce spoils at temperature {@code t} (deg C).
     * 1.0 inside the ideal range, higher outside it.
     */
    public double tempFactor(double t) {
        throw new UnsupportedOperationException("TODO: Produce.tempFactor");
    }
}
