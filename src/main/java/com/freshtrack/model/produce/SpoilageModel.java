package com.freshtrack.model.produce;

/**
 * Works out how much freshness a produce loses in one hour at a given temperature.
 *
 * This is an INTERFACE: a "can do" contract. It only says WHAT a spoilage model must be
 * able to do (calculate a loss), not HOW. Each class that "implements" it writes its own
 * version of the method:
 *  - LinearSpoilageModel: the loss grows in step with the temperature factor.
 *  - HeatSensitiveSpoilageModel: the loss grows much faster when it is hot.
 *
 * Simulation only holds a variable of type SpoilageModel, so we can give it either
 * model without changing Simulation. That is polymorphism: the variable's type decides
 * what we may call, the object's type decides which version runs.
 *
 * UML: a box with <<interface>> above the name. Each model class points to it with a
 * dashed line and a hollow triangle.
 */
public interface SpoilageModel {

    /**
     * Interface methods are automatically public and abstract (no body).
     *
     * @param p the produce being moved
     * @param t the temperature in deg C during this hour
     * @return freshness points lost in this hour (0 or more)
     */
    double calculateLoss(Produce p, double t);
}
