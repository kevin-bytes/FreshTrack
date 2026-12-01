package com.freshtrack.model.produce;

/**
 * A model for produce that suffers badly in heat (for example ripe mangoes or tomatoes).
 *
 * Formula:  loss per hour = base rate x temperature factor x temperature factor
 *
 * Using the factor twice means heat hurts much more than in LinearSpoilageModel:
 *  - Inside the ideal range the factor is 1.0, and 1.0 x 1.0 = 1.0,
 *    so both models give the same loss.
 *  - If heat makes the factor 2.0, the linear model doubles the loss (x2),
 *    but this model makes it four times bigger (2.0 x 2.0 = x4).
 *
 * Optional class: the team can drop it if time runs short.
 */
public class HeatSensitiveSpoilageModel implements SpoilageModel {

    @Override
    public double calculateLoss(Produce p, double t) {
        // Guard clause: reject bad input first.
        if (p == null) {
            throw new IllegalArgumentException("Produce cannot be null.");
        }

        double factor = p.tempFactor(t);
        double loss = p.getBaseRate() * factor * factor;

        // Freshness can only go down, never up, so a loss is never negative.
        if (loss < 0) {
            return 0;
        }
        return loss;
    }
}
