package freshtrack;

import java.util.UUID;

public class Batch {

    private final String id = UUID.randomUUID().toString();
    private final Produce produce;
    private final double quantityKg;
    private final String origin;
    private double freshness = 100.0;

    public Batch(Produce produce, double quantityKg, String origin) {
        if (produce == null) {
            throw new IllegalArgumentException("Produce required");
        }
        if (quantityKg <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0");
        }
        this.produce = produce;
        this.quantityKg = quantityKg;
        this.origin = (origin == null) ? "" : origin;
    }

    public String getId() {
        return id;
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

    public void applyLoss(double loss) {
        if (loss < 0) {
            throw new IllegalArgumentException("Loss must be >= 0");
        }
        freshness = Math.max(0.0, freshness - loss);
    }

    public double getFreshness() {
        return freshness;
    }

    public double lostKg() {
        double limit = produce.getSellableLimit();
        if (freshness >= limit) {
            return 0.0;
        }
        return quantityKg * (limit - freshness) / limit;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Batch b && id.equals(b.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
