package com.freshtrack.simulation;

/**
 * The state of a batch at one hour of a run. Immutable, so the UI can show it safely.
 */
public class Condition {

    private final int hour;
    private final double temperature;
    private final double freshness;

    public Condition(int hour, double temperature, double freshness) {
        this.hour = hour;
        this.temperature = temperature;
        this.freshness = freshness;
    }

    public int getHour() {
        return hour;
    }

    public double getTemperature() {
        return temperature;
    }

    public double getFreshness() {
        return freshness;
    }

    @Override
    public String toString() {
        return String.format("Hour %d, %.1f C, freshness %.1f", hour, temperature, freshness);
    }
}
