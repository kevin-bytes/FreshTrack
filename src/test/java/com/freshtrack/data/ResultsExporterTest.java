package com.freshtrack.data;

import com.freshtrack.simulation.Condition;
import com.freshtrack.simulation.Journey;
import com.freshtrack.simulation.JourneyLeg;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Checks that ResultsExporter writes and reads CSV files correctly.
 *
 * Each test works like a small Main: build some input, call one method, check the answer.
 *  - assertEquals(expected, actual) fails the test if the two are different.
 *  - assertThrows(SomeException.class, () -> ...) fails the test if that code does NOT throw.
 *
 * @TempDir gives each test a fresh, empty folder that JUnit deletes afterwards,
 * so the tests never leave files behind on your computer.
 */
class ResultsExporterTest {

    @TempDir
    File tempDir;

    // ---------------------------------------------------------------- write

    @Test
    void writeCreatesHeaderAndOneRowPerCondition() throws FileNotFoundException {
        ResultsExporter exporter = new ResultsExporter(tempDir.getPath());
        List<Condition> conditions = List.of(
                new Condition(0, 25.0, 100.0),
                new Condition(1, 32.5, 99.2));

        exporter.write(conditions, "run.csv");

        List<String> lines = readLines(new File(tempDir, "run.csv"));
        assertEquals(3, lines.size());
        assertEquals("hour,temperature_c,freshness", lines.get(0));
        assertEquals("0,25.0,100.0", lines.get(1));
        assertEquals("1,32.5,99.2", lines.get(2));
    }

    @Test
    void writeRoundsToTwoDecimals() throws FileNotFoundException {
        ResultsExporter exporter = new ResultsExporter(tempDir.getPath());

        exporter.write(List.of(new Condition(3, 28.456, 97.1234)), "run.csv");

        List<String> lines = readLines(new File(tempDir, "run.csv"));
        assertEquals("3,28.46,97.12", lines.get(1));
    }

    @Test
    void writeCreatesMissingFolder() {
        File folder = new File(tempDir, "results");
        ResultsExporter exporter = new ResultsExporter(folder.getPath());

        exporter.write(List.of(new Condition(0, 25.0, 100.0)), "run.csv");

        assertTrue(new File(folder, "run.csv").exists());
    }

    @Test
    void emptyFolderNameIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new ResultsExporter("  "));
    }

    // ----------------------------------------------------------------- read

    @Test
    void readBuildsLegsInOrder() throws FileNotFoundException {
        writeScenario(
                "Test,Tomato,500,Techiman,1,storage,Warehouse,2",
                "Test,Tomato,500,Techiman,2,transport,Open truck,6",
                "Test,Tomato,500,Techiman,3,storage,Cold room,12");

        Journey journey = new ResultsExporter(tempDir.getPath()).read("scenario.csv");

        List<JourneyLeg> legs = journey.getLegs();
        assertEquals(3, legs.size());
        assertEquals("Warehouse", legs.get(0).getStageName());
        assertEquals(2, legs.get(0).getHours());
        assertEquals("Open truck", legs.get(1).getStageName());
        assertEquals(6, legs.get(1).getHours());
        assertEquals("Cold room", legs.get(2).getStageName());
        assertEquals(12, legs.get(2).getHours());
    }

    @Test
    void readOnlyTakesFirstScenario() throws FileNotFoundException {
        writeScenario(
                "First,Tomato,500,Techiman,1,transport,Open truck,6",
                "Second,Tomato,500,Techiman,1,transport,Refrigerated truck,6",
                "Second,Tomato,500,Techiman,2,storage,Cold room,12");

        Journey journey = new ResultsExporter(tempDir.getPath()).read("scenario.csv");

        assertEquals(1, journey.getLegs().size());
        assertEquals("Open truck", journey.getLegs().get(0).getStageName());
    }

    @Test
    void readsTheSampleScenarioFile() {
        // The real sample file in src/main/resources/data. Its first scenario has 3 legs.
        ResultsExporter exporter = new ResultsExporter("src/main/resources/data");
        Journey journey = exporter.read("sample-scenario.csv");
        assertEquals(3, journey.getLegs().size());
    }

    @Test
    void legsOutOfOrderAreRejected() throws FileNotFoundException {
        writeScenario(
                "Test,Tomato,500,Techiman,2,transport,Open truck,6",
                "Test,Tomato,500,Techiman,1,storage,Warehouse,2");
        ResultsExporter exporter = new ResultsExporter(tempDir.getPath());
        assertThrows(IllegalArgumentException.class, () -> exporter.read("scenario.csv"));
    }

    @Test
    void unknownLegTypeIsRejected() throws FileNotFoundException {
        writeScenario("Test,Tomato,500,Techiman,1,transport,Bicycle,6");
        ResultsExporter exporter = new ResultsExporter(tempDir.getPath());
        assertThrows(IllegalArgumentException.class, () -> exporter.read("scenario.csv"));
    }

    @Test
    void wrongNumberOfColumnsIsRejected() throws FileNotFoundException {
        writeScenario("Test,Tomato,500,Techiman,1,transport");
        ResultsExporter exporter = new ResultsExporter(tempDir.getPath());
        assertThrows(IllegalArgumentException.class, () -> exporter.read("scenario.csv"));
    }

    @Test
    void hoursThatAreNotANumberAreRejected() throws FileNotFoundException {
        writeScenario("Test,Tomato,500,Techiman,1,transport,Open truck,six");
        ResultsExporter exporter = new ResultsExporter(tempDir.getPath());
        assertThrows(IllegalArgumentException.class, () -> exporter.read("scenario.csv"));
    }

    @Test
    void fileWithOnlyHeaderIsRejected() throws FileNotFoundException {
        writeScenario();
        ResultsExporter exporter = new ResultsExporter(tempDir.getPath());
        assertThrows(IllegalArgumentException.class, () -> exporter.read("scenario.csv"));
    }

    @Test
    void missingFileIsReported() {
        ResultsExporter exporter = new ResultsExporter(tempDir.getPath());
        assertThrows(IllegalArgumentException.class, () -> exporter.read("nope.csv"));
    }

    // -------------------------------------------------------------- helpers

    /** Writes tempDir/scenario.csv: the scenario header, then the given rows. */
    private void writeScenario(String... rows) throws FileNotFoundException {
        PrintWriter out = new PrintWriter(new File(tempDir, "scenario.csv"));
        out.println(ResultsExporter.SCENARIO_HEADER);
        for (String row : rows) {
            out.println(row);
        }
        out.close();
    }

    /** Reads every line of a file into a list. */
    private List<String> readLines(File file) throws FileNotFoundException {
        List<String> lines = new ArrayList<>();
        Scanner in = new Scanner(file);
        while (in.hasNextLine()) {
            lines.add(in.nextLine());
        }
        in.close();
        return lines;
    }
}
