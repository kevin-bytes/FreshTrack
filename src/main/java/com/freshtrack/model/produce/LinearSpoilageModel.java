package com.freshtrack.model.produce;

/**
 * The default spoilage model.
 *
 * Formula:  loss per hour = base rate of the produce x temperature factor
 *
 * Example: a tomato with a base rate of 0.4 points per hour, at a temperature where its
 * temperature factor is 2.0, loses 0.4 x 2.0 = 0.8 freshness points in that hour.
 *
 * The produce already knows its base rate (getBaseRate) and how much heat speeds it up
 * (tempFactor). This class only multiplies the two numbers.
 */
public class LinearSpoilageModel implements SpoilageModel {

    @Override
    public double calculateLoss(Produce p, double t) {
        // Guard clause: reject bad input first.
        if (p == null) {
            throw new IllegalArgumentException("Produce cannot be null.");
        }

        double loss = p.getBaseRate() * p.tempFactor(t);

        // Freshness can only go down, never up, so a loss is never negative.
        if (loss < 0) {
            return 0;
        }
        return loss;
    }
}
