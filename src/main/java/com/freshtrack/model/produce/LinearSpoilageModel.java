package com.freshtrack.model.produce;

/** loss per hour = base rate x temperature factor. The default model. */
public class LinearSpoilageModel implements SpoilageModel {

    @Override
    public double calculateLoss(Produce p, double t) {
        throw new UnsupportedOperationException("TODO: LinearSpoilageModel.calculateLoss");
    }
}
