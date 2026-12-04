package com.freshtrack.model.produce;

/** Spoilage model for heat-sensitive produce: loss = base rate x factor x factor. */
public class HeatSensitiveSpoilageModel implements SpoilageModel {
    @Override
    public double calculateLoss(Produce p, double t) {
        if (p == null) {
            throw new IllegalArgumentException("Produce cannot be null.");
        }

        double factor = p.tempFactor(t);
        double loss = p.getBaseRate() * factor * factor;

        if (loss < 0) {
            return 0;
        }
        return loss;
    }
}
