package com.freshtrack.ui;

import com.freshtrack.simulation.Condition;

import java.util.ArrayList;
import java.util.List;

/**
 * SAMPLE simulation results, so every screen has something to show before the real
 * simulation is finished. In step 3 this class is replaced by engine.run(scenario).
 *
 * A journey here always has 3 legs:
 *   1. farm storage (2 hours)  ->  2. transport  ->  3. market storage
 *
 * Every hour, freshness drops by:  base rate x temperature factor
 * (the same idea as LinearSpoilageModel). The numbers are approximate.
 */
public class SampleRun {

    /** Hours the batch waits at the farm before the truck leaves. */
    private static final int FARM_STORAGE_HOURS = 2;

    /** Freshness at or above this is "Good"; below WARNING_LIMIT it is "Spoiling". */
    public static final double GOOD_LIMIT = 70;
    public static final double WARNING_LIMIT = 40;

    // Colours used by every screen for good / warning / bad freshness.
    public static final String GREEN = "#3ddc97";
    public static final String AMBER = "#f5b942";
    public static final String RED = "#ff6b6b";

    private final String produce;
    private final double quantityKg;
    private final String transport;
    private final String storage;

    // The three legs: names and hours, kept in parallel arrays (legNames[i] goes with legHours[i]).
    private final String[] legNames;
    private final int[] legHours;

    /** One Condition per hour. Index 0 is the start (hour 0). */
    private final List<Condition> conditions = new ArrayList<>();
    /** Which leg each hour belongs to. legOfHour.get(5) is the leg number for hour 5. */
    private final List<Integer> legOfHour = new ArrayList<>();

    public SampleRun(String produce, double quantityKg, String transport, int transportHours,
                     String storage, int storageHours) {
        this.produce = produce;
        this.quantityKg = quantityKg;
        this.transport = transport;
        this.storage = storage;
        this.legNames = new String[] {storage, transport, storage};
        this.legHours = new int[] {FARM_STORAGE_HOURS, transportHours, storageHours};
        simulate();
    }

    /** Works out freshness for every hour of the journey. */
    private void simulate() {
        double freshness = 100;
        int hour = 0;

        // Hour 0: the start of the journey.
        conditions.add(new Condition(hour, temperatureOf(legNames[0], 0), freshness));
        legOfHour.add(0);

        for (int leg = 0; leg < legNames.length; leg++) {
            for (int i = 0; i < legHours[leg]; i++) {
                hour++;
                double temperature = temperatureOf(legNames[leg], hour);
                freshness = freshness - baseRate() * temperatureFactor(temperature);
                if (freshness < 0) {
                    freshness = 0;
                }
                conditions.add(new Condition(hour, temperature, freshness));
                legOfHour.add(leg);
            }
        }
    }

    /**
     * Sample temperature in deg C for a transport or storage type.
     * Open places get a little warmer and cooler during the day (hour % 6 makes a small wave).
     */
    private double temperatureOf(String place, int hour) {
        switch (place) {
            case "Open truck":
                return 31 + (hour % 6);         // 31 to 36 deg C
            case "Refrigerated truck":
                return 8;
            case "Warehouse":
                return 27 + (hour % 4);         // 27 to 30 deg C
            case "Cold room":
                return 6;
            default:
                return 25;
        }
    }

    /** Freshness points lost per hour inside the ideal range (values from produce.csv). */
    private double baseRate() {
        switch (produce) {
            case "Tomato":
                return 0.40;
            case "Yam":
                return 0.10;
            case "Maize":
                return 0.30;
            case "Mango":
                return 0.35;
            default:
                return 0.30;
        }
    }

    /** Highest ideal temperature for this produce (values from produce.csv). */
    private double idealMax() {
        switch (produce) {
            case "Yam":
                return 16;
            case "Maize":
                return 4;
            default:
                return 13;                      // Tomato and Mango
        }
    }

    /** 1.0 inside the ideal range, then +0.1 for every degree above it. */
    private double temperatureFactor(double temperature) {
        if (temperature <= idealMax()) {
            return 1.0;
        }
        return 1.0 + (temperature - idealMax()) / 10.0;
    }

    // ------------------------------------------------------------- getters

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

    /** Which leg (0, 1 or 2) the given hour belongs to. */
    public int getLegAt(int hour) {
        return legOfHour.get(hour);
    }

    public double getFinalFreshness() {
        return conditions.get(getTotalHours()).getFreshness();
    }

    /** Kilograms lost after the given hour: the share of freshness gone, times the quantity. */
    public double getKgLostAt(int hour) {
        double freshness = conditions.get(hour).getFreshness();
        return quantityKg * (100 - freshness) / 100;
    }

    public double getKgLost() {
        return getKgLostAt(getTotalHours());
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

    // -------------------------------------------------- shared static helpers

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

    /** Rounds to 1 decimal place: 82.456 becomes 82.5. */
    public static double round1(double value) {
        return Math.round(value * 10) / 10.0;
    }
}
