package com.freshtrack.ui;

import com.freshtrack.simulation.Condition;
import com.freshtrack.simulation.Results;
import com.freshtrack.simulation.Scenario;
import com.freshtrack.simulation.SimulationEngine;

import java.util.List;

/**
 * One run of the real simulation, shaped for the screens.
 * It builds a Scenario, asks SimulationEngine to run it, and keeps the Results.
 */
public class SampleRun {

    /** Freshness at or above this is "Good"; below WARNING_LIMIT it is "Spoiling". */
    public static final double GOOD_LIMIT = 70;
    public static final double WARNING_LIMIT = 40;

    /** Below this freshness part of the batch counts as lost (same as Produce.DEFAULT_SELLABLE_LIMIT). */
    private static final double SELLABLE_LIMIT = 60;

    public static final String GREEN = "#3ddc97";
    public static final String AMBER = "#f5b942";
    public static final String RED = "#ff6b6b";

    private static final SimulationEngine ENGINE = new SimulationEngine();

    private final String produce;
    private final double quantityKg;
    private final String transport;
    private final String storage;

    private final String[] legNames;
    private final int[] legHours;

    private final Results results;
    /** One Condition per hour (hour 0 is the start). */
    private final List<Condition> conditions;

    public SampleRun(String produce, double quantityKg, String transport, int transportHours,
                     String storage, int storageHours) {
        this.produce = produce;
        this.quantityKg = quantityKg;
        this.transport = transport;
        this.storage = storage;
        this.legNames = new String[] {transport, storage};
        this.legHours = new int[] {transportHours, storageHours};

        Scenario scenario = new Scenario(produce, quantityKg, "Farm",
                transport, transportHours, storage, storageHours);
        this.results = ENGINE.run(scenario);
        this.conditions = results.conditions();
    }

    /** The real results from SimulationEngine. */
    public Results getResults() {
        return results;
    }

    public String getProduce() {
        return produce;
    }

    public double getQuantityKg() {
        return quantityKg;
    }

    public String getTransport() {
        return transport;
    }

    public String getStorage() {
        return storage;
    }

    /** Short description, e.g. "Open truck + Warehouse". */
    public String getLabel() {
        return transport + " + " + storage;
    }

    public String[] getLegNames() {
        return legNames;
    }

    public int[] getLegHours() {
        return legHours;
    }

    public List<Condition> getConditions() {
        return conditions;
    }

    /** Number of hours in the whole journey (the last hour number). */
    public int getTotalHours() {
        return conditions.size() - 1;
    }

    /** The Condition for one hour (0 = start). */
    public Condition getCondition(int hour) {
        return conditions.get(hour);
    }

    /** Which leg (0 = transport, 1 = storage) the given hour belongs to. */
    public int getLegAt(int hour) {
        return hour <= legHours[0] ? 0 : 1;
    }

    public double getFinalFreshness() {
        return conditions.get(getTotalHours()).getFreshness();
    }

    /** Kilograms lost after the given hour (same rule as Batch.lostKg). */
    public double getKgLostAt(int hour) {
        double freshness = conditions.get(hour).getFreshness();
        if (freshness >= SELLABLE_LIMIT) {
            return 0;
        }
        return quantityKg * (SELLABLE_LIMIT - freshness) / SELLABLE_LIMIT;
    }

    public double getKgLost() {
        return results.lostKg();
    }

    public double getMaxTemperature() {
        double max = conditions.get(0).getTemperature();
        for (Condition c : conditions) {
            if (c.getTemperature() > max) {
                max = c.getTemperature();
            }
        }
        return max;
    }

    /** "Good", "Warning" or "Spoiling" for a freshness value. */
    public static String statusOf(double freshness) {
        if (freshness >= GOOD_LIMIT) {
            return "Good";
        } else if (freshness >= WARNING_LIMIT) {
            return "Warning";
        } else {
            return "Spoiling";
        }
    }

    /** Green, amber or red for a freshness value. */
    public static String colorOf(double freshness) {
        if (freshness >= GOOD_LIMIT) {
            return GREEN;
        } else if (freshness >= WARNING_LIMIT) {
            return AMBER;
        } else {
            return RED;
        }
    }

    /** Rounds to 1 decimal place. */
    public static double round1(double value) {
        return Math.round(value * 10) / 10.0;
    }
}
