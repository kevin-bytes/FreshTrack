package com.freshtrack.model.produce;

/** Works out how much freshness a produce loses in one hour at a given temperature. */
public interface SpoilageModel {

    /**
     * @param p the produce being moved
     * @param t the temperature in deg C during this hour
     * @return freshness points lost in this hour (0 or more)
     */
    double calculateLoss(Produce p, double t);
}
