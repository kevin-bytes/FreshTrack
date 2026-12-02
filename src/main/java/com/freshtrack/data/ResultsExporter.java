package com.freshtrack.data;

import com.freshtrack.model.storage.ColdRoom;
import com.freshtrack.model.storage.Warehouse;
import com.freshtrack.model.transport.OpenTruck;
import com.freshtrack.model.transport.RefrigeratedTruck;
import com.freshtrack.simulation.Condition;
import com.freshtrack.simulation.Journey;
import com.freshtrack.simulation.JourneyLeg;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.List;
import java.util.Scanner;

/** Reads and writes CSV files. */
public class ResultsExporter {
    /** First line of every exported results file. */
    public static final String RESULTS_HEADER = "hour,temperature_c,freshness";

    /** First line of a scenario file. */
    public static final String SCENARIO_HEADER =
            "scenario,produce,quantity_kg,origin,leg_order,leg_kind,leg_type,leg_hours";

    /** How many columns a scenario row must have. */
    private static final int SCENARIO_COLUMNS = 8;

    /** Folder that files are written to and read from, e.g. "results". */
    private final String folder;

    public ResultsExporter(String folder) {
        if (folder == null || folder.trim().isEmpty()) {
            throw new IllegalArgumentException("Folder cannot be empty.");
        }
        this.folder = folder;
    }

    public String getFolder() {
        return folder;
    }

    /** Writes one row per Condition to the file folder/fileName. */
    public void write(List<Condition> conditions, String fileName) {
        if (conditions == null) {
            throw new IllegalArgumentException("Conditions cannot be null.");
        }

        File dir = new File(folder);
        dir.mkdirs();

        File file = new File(dir, fileName);

        PrintWriter out;
        try {
            out = new PrintWriter(file);
        } catch (FileNotFoundException e) {
            throw new IllegalArgumentException("Could not write to " + file.getPath());
        }

        out.println(RESULTS_HEADER);
        for (Condition c : conditions) {
            out.println(c.getHour() + "," + round2(c.getTemperature()) + "," + round2(c.getFreshness()));
        }

        out.close();
    }

    /** Rounds to 2 decimal places. */
    private double round2(double value) {
        return Math.round(value * 100) / 100.0;
    }

    /** Reads a scenario CSV file from the folder and rebuilds its Journey. */
    public Journey read(String fileName) {
        File file = new File(folder, fileName);

        Scanner in;
        try {
            in = new Scanner(file);
        } catch (FileNotFoundException e) {
            throw new IllegalArgumentException("File not found: " + file.getPath());
        }

        Journey journey = new Journey();
        String scenarioName = "";
        int expectedOrder = 1;
        int lineNumber = 0;

        if (in.hasNextLine()) {
            in.nextLine();
            lineNumber++;
        }

        while (in.hasNextLine()) {
            String line = in.nextLine().trim();
            lineNumber++;

            if (line.isEmpty()) {
                continue;
            }

            String[] cols = line.split(",");
            if (cols.length != SCENARIO_COLUMNS) {
                in.close();
                throw new IllegalArgumentException("Line " + lineNumber + ": expected "
                        + SCENARIO_COLUMNS + " columns but found " + cols.length + ".");
            }

            String name = cols[0].trim();
            if (scenarioName.isEmpty()) {
                scenarioName = name;
            } else if (!scenarioName.equals(name)) {
                continue;
            }

            int order = parseWholeNumber(cols[4], "leg_order", lineNumber, in);
            String kind = cols[5].trim();
            String type = cols[6].trim();
            int hours = parseWholeNumber(cols[7], "leg_hours", lineNumber, in);

            if (order != expectedOrder) {
                in.close();
                throw new IllegalArgumentException("Line " + lineNumber + ": expected leg_order "
                        + expectedOrder + " but found " + order + ".");
            }

            journey.addLeg(makeLeg(kind, type, hours, lineNumber, in));
            expectedOrder++;
        }

        in.close();
        if (expectedOrder == 1) {
            throw new IllegalArgumentException("No legs found in " + file.getPath());
        }
        return journey;
    }

    /** Builds one leg from the leg_kind and leg_type columns. */
    private JourneyLeg makeLeg(String kind, String type, int hours, int lineNumber, Scanner in) {
        if (hours <= 0) {
            in.close();
            throw new IllegalArgumentException("Line " + lineNumber + ": leg_hours must be more than 0.");
        }

        if (kind.equals("transport")) {
            switch (type) {
                case "Open truck":
                    return new JourneyLeg(new OpenTruck(), hours);
                case "Refrigerated truck":
                    return new JourneyLeg(new RefrigeratedTruck(), hours);
                default:
                    in.close();
                    throw new IllegalArgumentException("Line " + lineNumber
                            + ": unknown transport type '" + type + "'.");
            }
        }

        if (kind.equals("storage")) {
            switch (type) {
                case "Warehouse":
                    return new JourneyLeg(new Warehouse(), hours);
                case "Cold room":
                    return new JourneyLeg(new ColdRoom(), hours);
                default:
                    in.close();
                    throw new IllegalArgumentException("Line " + lineNumber
                            + ": unknown storage type '" + type + "'.");
            }
        }

        in.close();
        throw new IllegalArgumentException("Line " + lineNumber
                + ": leg_kind must be 'transport' or 'storage', not '" + kind + "'.");
    }

    /** Parses a whole number, with a clear error if the text is not one. */
    private int parseWholeNumber(String text, String column, int lineNumber, Scanner in) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            in.close();
            throw new IllegalArgumentException("Line " + lineNumber + ": " + column
                    + " must be a whole number, not '" + text.trim() + "'.");
        }
    }
}
