package com.freshtrack.model.transport;

/**
 * A way of moving produce between places.
 * Subclasses override {@link #tempAt(int)} with their own temperature rule.
 *
 * Owner area: model.transport
 */
public abstract class Transport {

    protected String name;
    /** Typical temperature in deg C. */
    protected double baseTemp;

    protected Transport(String name, double baseTemp) {
        this.name = name;
        this.baseTemp = baseTemp;
    }

    public String getName() {
        return name;
    }

    public double getBaseTemp() {
        return baseTemp;
    }

    /** Temperature in deg C during the given hour of a leg (0 = first hour). */
    public abstract double tempAt(int hour);
}
