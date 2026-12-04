package freshtrack;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SimulationAndExporterTest {

    @Test
    void journeyKeepsLegsAndTotals() {
        Journey journey = new Journey();
        journey.addLeg(new JourneyLeg(new Warehouse(), 2));
        journey.addLeg(new JourneyLeg(new OpenTruck(), 6));

        assertEquals(8, journey.totalHours());
        assertEquals(2, journey.getLegs().size());
        assertThrows(InvalidJourneyException.class, () -> new Journey().validate());
        assertThrows(InvalidJourneyException.class, () -> journey.addLeg(null));
    }

    @Test
    void coldChainPreservesMoreProduceThanOpenTruck() {
        Batch openBatch = new Batch(new Tomato(), 500, "Techiman");
        Journey openJourney = new Journey();
        openJourney.addLeg(new JourneyLeg(new OpenTruck(), 10));
        openJourney.addLeg(new JourneyLeg(new Warehouse(), 20));

        Batch coldBatch = new Batch(new Tomato(), 500, "Techiman");
        Journey coldJourney = new Journey();
        coldJourney.addLeg(new JourneyLeg(new RefrigeratedTruck(), 10));
        coldJourney.addLeg(new JourneyLeg(new ColdRoom(), 20));

        Simulation sim = new Simulation(new LinearSpoilageModel());
        List<Condition> openConditions = sim.run(openBatch, openJourney);
        List<Condition> coldConditions = sim.run(coldBatch, coldJourney);

        assertEquals(31, openConditions.size());
        assertEquals(31, coldConditions.size());
        assertTrue(coldBatch.getFreshness() > openBatch.getFreshness());
        assertTrue(openBatch.lostKg() > coldBatch.lostKg());
    }

    @Test
    void heatSensitiveModelPenalizesHeatMoreThanLinear() {
        Batch linearBatch = new Batch(new Tomato(), 200, "Techiman");
        Batch heatBatch = new Batch(new Tomato(), 200, "Techiman");
        Journey journey = new Journey();
        journey.addLeg(new JourneyLeg(new OpenTruck(), 12));

        new Simulation(new LinearSpoilageModel()).run(linearBatch, journey);
        new Simulation(new HeatSensitiveSpoilageModel()).run(heatBatch, journey);

        assertTrue(heatBatch.getFreshness() < linearBatch.getFreshness());
    }

    @Test
    void exportsAndReadsCsv(@TempDir Path tempDir) throws Exception {
        ResultsExporter exporter = new ResultsExporter(tempDir.toString());
        List<Condition> conditions = List.of(
                new Condition(0, 31.0, 100.0),
                new Condition(1, 32.5, 96.25));

        exporter.write(conditions, "run.csv");
        Path out = tempDir.resolve("run.csv");
        assertTrue(Files.exists(out));
        assertEquals(List.of("hour,temperature_c,freshness", "0,31.00,100.00", "1,32.50,96.25"),
                Files.readAllLines(out));

        Journey sample = exporter.read("/data/sample-scenario.csv");
        assertEquals(20, sample.totalHours());
        assertEquals(3, sample.getLegs().size());
    }
}
