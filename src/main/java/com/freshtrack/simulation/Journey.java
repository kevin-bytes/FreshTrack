package com.freshtrack.simulation;

import java.util.ArrayList;
import java.util.List;

/** An ordered list of legs, for example farm storage, then truck, then market storage. */
public class Journey {

    private final ArrayList<JourneyLeg> legs = new ArrayList<>();

    public void addLeg(JourneyLeg leg) {
        legs.add(leg);
    }

    public int totalHours() {
        throw new UnsupportedOperationException("TODO: Journey.totalHours");
    }

    /** Read-only view of the legs, in order. */
    public List<JourneyLeg> getLegs() {
        return List.copyOf(legs);
    }
}
