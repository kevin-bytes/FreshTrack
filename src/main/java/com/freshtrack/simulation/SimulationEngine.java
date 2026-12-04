package com.freshtrack.simulation;

import com.freshtrack.data.ResultsExporter;
import java.io.File;

import com.freshtrack.model.produce.Batch;
import com.freshtrack.model.produce.LinearSpoilageModel;
import com.freshtrack.model.produce.Maize;
import com.freshtrack.model.produce.Mango;
import com.freshtrack.model.produce.Produce;
import com.freshtrack.model.produce.Tomato;
import com.freshtrack.model.produce.Yam;
import com.freshtrack.model.storage.ColdRoom;
import com.freshtrack.model.storage.Storage;
import com.freshtrack.model.storage.Warehouse;
import com.freshtrack.model.transport.OpenTruck;
import com.freshtrack.model.transport.RefrigeratedTruck;
import com.freshtrack.model.transport.Transport;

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

    /**
     * Builds the Batch and Journey from the scenario, runs a Simulation and packs the Results.
     * The journey is transport first, then storage. A leg with 0 hours is left out.
     */
    public Results run(Scenario scenario) {
        if (scenario == null) {
            throw new InvalidJourneyException("Scenario cannot be null");
        }
        if (scenario.quantityKg() <= 0) {
            throw new InvalidJourneyException(
                    "Quantity must be above 0 kg, got " + scenario.quantityKg());
        }
        if (scenario.transportHours() < 0 || scenario.storageHours() < 0) {
            throw new InvalidJourneyException("Leg hours cannot be negative");
        }

        Batch batch = new Batch(createProduce(scenario.produceType()),
                scenario.quantityKg(), scenario.origin());

        Journey journey = new Journey();
        if (scenario.transportHours() > 0) {
            journey.addLeg(new JourneyLeg(createTransport(scenario.transportType()),
                    scenario.transportHours()));
        }
        if (scenario.storageHours() > 0) {
            journey.addLeg(new JourneyLeg(createStorage(scenario.storageType()),
                    scenario.storageHours()));
        }

        Simulation simulation = new Simulation(new LinearSpoilageModel());
        List<Condition> conditions = simulation.run(batch, journey);
        return new Results(scenario, conditions, batch.getFreshness(), simulation.lostKg(batch));
    }

    /** Writes a run's hourly conditions to a CSV file (delegates to data.ResultsExporter). */
    public void exportResults(Results results, String file) {
        if (results == null) {
            throw new InvalidJourneyException("Results cannot be null");
        }
        File target = new File(file).getAbsoluteFile();
        new ResultsExporter(target.getParent()).write(results.conditions(), target.getName());
    }

    /** Loads a saved scenario CSV (delegates to data.ResultsExporter). */
    public Scenario loadScenario(String file) {
        throw new UnsupportedOperationException("TODO: SimulationEngine.loadScenario");
    }

    private Produce createProduce(String type) {
        if (type == null) {
            throw new InvalidJourneyException("Produce type cannot be null");
        }
        return switch (type) {
            case "Tomato" -> new Tomato();
            case "Yam" -> new Yam();
            case "Maize" -> new Maize();
            case "Mango" -> new Mango();
            default -> throw new InvalidJourneyException("Unknown produce type: " + type);
        };
    }

    private Transport createTransport(String type) {
        if (type == null) {
            throw new InvalidJourneyException("Transport type cannot be null");
        }
        return switch (type) {
            case "Open truck" -> new OpenTruck();
            case "Refrigerated truck" -> new RefrigeratedTruck();
            default -> throw new InvalidJourneyException("Unknown transport type: " + type);
        };
    }

    private Storage createStorage(String type) {
        if (type == null) {
            throw new InvalidJourneyException("Storage type cannot be null");
        }
        return switch (type) {
            case "Warehouse" -> new Warehouse();
            case "Cold room" -> new ColdRoom();
            default -> throw new InvalidJourneyException("Unknown storage type: " + type);
        };
    }
}
