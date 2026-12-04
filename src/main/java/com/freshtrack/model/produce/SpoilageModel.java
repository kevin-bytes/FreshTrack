package com.freshtrack.model.produce;

/** Works out how much freshness a produce loses in one hour at a given temperature. */
public interface SpoilageModel {
    /** Freshness points lost in one hour by produce p at temperature t (deg C). */
    double calculateLoss(Produce p, double t);
}
