package com.freshtrack.simulation;

import java.util.List;

/**
 * The only entry point the UI uses. It hides the model classes (Produce, Transport, Storage,
 * Batch) so the ui package never imports them, and the model can change without breaking the UI.
 */
public class SimulationEngine {

    /** Produce names for the Setup screen, e.g. "Tomato". */
    public List<String> produceTypes() {
        return List.of("Tomato", "Yam", "Maize", "Mango");
    }

    /** Transport names for the Setup screen. */
    public List<String> transportTypes() {
        return List.of("Open truck", "Refrigerated truck");
    }

    /** Storage names for the Setup screen. */
    public List<String> storageTypes() {
        return List.of("Warehouse", "Cold room");
    }

    /** Builds the Batch and Journey from the scenario, runs a Simulation and packs the Results. */
    public Results run(Scenario scenario) {
        throw new UnsupportedOperationException("TODO: SimulationEngine.run");
    }

    /** Writes a run's hourly conditions to a CSV file (delegates to data.ResultsExporter). */
    public void exportResults(Results results, String file) {
        throw new UnsupportedOperationException("TODO: SimulationEngine.exportResults");
    }

    /** Loads a saved scenario CSV (delegates to data.ResultsExporter). */
    public Scenario loadScenario(String file) {
        throw new UnsupportedOperationException("TODO: SimulationEngine.loadScenario");
    }
}
