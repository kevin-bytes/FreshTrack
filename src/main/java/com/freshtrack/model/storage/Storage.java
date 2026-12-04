package com.freshtrack.model.storage;

/**
 * A place where produce waits between legs.
 * Subclasses override {@link #tempAt(int)} with their own temperature rule.
 *
 * Owner area: model.storage
 */
public abstract class Storage {

    protected String name;
    /** Typical temperature in deg C. */
    protected double baseTemp;

    protected Storage(String name, double baseTemp) {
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
