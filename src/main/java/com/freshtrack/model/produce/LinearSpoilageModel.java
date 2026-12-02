package com.freshtrack.model.produce;

/** Default spoilage model: loss per hour = base rate x temperature factor. */
public class LinearSpoilageModel implements SpoilageModel {
    @Override
    public double calculateLoss(Produce p, double t) {
        if (p == null) {
            throw new IllegalArgumentException("Produce cannot be null.");
        }

        double loss = p.getBaseRate() * p.tempFactor(t);

        if (loss < 0) {
            return 0;
        }
        return loss;
    }
}
