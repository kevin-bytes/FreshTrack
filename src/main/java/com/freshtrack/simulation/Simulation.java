package com.freshtrack.simulation;

import com.freshtrack.model.produce.Batch;
import com.freshtrack.model.produce.SpoilageModel;

import java.util.HashMap;
import java.util.List;

/** Moves a Batch through a Journey hour by hour and records a Condition for each hour. */
public class Simulation {

    private final SpoilageModel model;
    private final HashMap<Batch, List<Condition>> conditions = new HashMap<>();

    public Simulation(SpoilageModel model) {
        this.model = model;
    }

    /** Runs the whole journey and returns one Condition per hour (hour 0 is the start). */
    public List<Condition> run(Batch batch, Journey journey) {
        throw new UnsupportedOperationException("TODO: Simulation.run");
    }

    /** Conditions recorded for a batch by an earlier run, or an empty list. */
    public List<Condition> getConditions(Batch batch) {
        return conditions.getOrDefault(batch, List.of());
    }

    public double lostKg(Batch batch) {
        throw new UnsupportedOperationException("TODO: Simulation.lostKg");
    }
}
