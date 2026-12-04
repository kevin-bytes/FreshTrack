package com.freshtrack.model.produce;

/** One load of produce: what it is, how much, how fresh, and where it came from. */
public class Batch {

    private final Produce produce;
    private final double quantityKg;
    /** 100 = perfectly fresh, 0 = fully spoiled. */
    private double freshness;
    private final String origin;

    public Batch(Produce produce, double quantityKg, String origin) {
        this.produce = produce;
        this.quantityKg = quantityKg;
        this.origin = origin;
        this.freshness = 100.0;
    }

    public Produce getProduce() {
        return produce;
    }

    public double getQuantityKg() {
        return quantityKg;
    }

    public String getOrigin() {
        return origin;
    }

    /** Lowers freshness by {@code loss} points, never below 0. */
    public void applyLoss(double loss) {
        throw new UnsupportedOperationException("TODO: Batch.applyLoss");
    }

    public double getFreshness() {
        return freshness;
    }

    /** Kilograms counted as lost so far, based on current freshness. */
    public double lostKg() {
        throw new UnsupportedOperationException("TODO: Batch.lostKg");
    }
}
