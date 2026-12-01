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

/**
 * Reads and writes CSV files. Column formats are in docs/DATA_FORMAT.md.
 *
 * A CSV file is just a text file: one line per row, values separated by commas,
 * and a first "header" line that names the columns. Example:
 *
 *   hour,temperature_c,freshness
 *   0,25.0,100.0
 *   1,32.5,99.2
 *
 * Two Java classes do the file work:
 *  - PrintWriter writes lines to a file with println, just like System.out.println.
 *  - Scanner reads a file line by line with nextLine, just like reading the keyboard.
 *
 * Owner area: data
 */
public class ResultsExporter {

    /** First line of every exported results file. */
    public static final String RESULTS_HEADER = "hour,temperature_c,freshness";

    /** First line of a scenario file. Columns are explained in docs/DATA_FORMAT.md. */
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

    // =====================================================================
    // write: save a run's results, one line per hour
    // =====================================================================

    /**
     * Writes one row per Condition to the file folder/fileName.
     * Creates the folder if it does not exist yet. An old file with the same name is replaced.
     */
    public void write(List<Condition> conditions, String fileName) {
        if (conditions == null) {
            throw new IllegalArgumentException("Conditions cannot be null.");
        }

        // 1. Make sure the folder exists. mkdirs() does nothing if it is already there.
        File dir = new File(folder);
        dir.mkdirs();

        File file = new File(dir, fileName);

        // 2. Open the file for writing. Java makes us handle the case where the
        //    file cannot be opened, so we use try/catch.
        PrintWriter out;
        try {
            out = new PrintWriter(file);
        } catch (FileNotFoundException e) {
            throw new IllegalArgumentException("Could not write to " + file.getPath());
        }

        // 3. Header first, then one line per hour.
        out.println(RESULTS_HEADER);
        for (Condition c : conditions) {
            out.println(c.getHour() + "," + round2(c.getTemperature()) + "," + round2(c.getFreshness()));
        }

        // 4. Always close the file, or the last lines may never reach the disk.
        out.close();
    }

    /** Rounds to 2 decimal places: 99.1999 becomes 99.2. */
    private double round2(double value) {
        return Math.round(value * 100) / 100.0;   // 100.0, not 100, to avoid integer division
    }

    // =====================================================================
    // read: load a saved scenario and rebuild its Journey
    // =====================================================================

    /**
     * Reads a scenario CSV file from the folder and rebuilds its Journey.
     *
     * A scenario file can hold several scenarios (see sample-scenario.csv).
     * This method reads only the FIRST scenario in the file.
     * Its rows must be in order: leg_order 1, then 2, then 3, and so on.
     */
    public Journey read(String fileName) {
        File file = new File(folder, fileName);

        // 1. Open the file for reading.
        Scanner in;
        try {
            in = new Scanner(file);
        } catch (FileNotFoundException e) {
            throw new IllegalArgumentException("File not found: " + file.getPath());
        }

        Journey journey = new Journey();
        String scenarioName = "";    // name of the first scenario; empty until we meet it
        int expectedOrder = 1;       // the leg_order we expect on the next row
        int lineNumber = 0;          // counts lines from 1, so error messages are easy to follow

        // 2. Skip the header line.
        if (in.hasNextLine()) {
            in.nextLine();
            lineNumber++;
        }

        // 3. Go through the file one line at a time.
        while (in.hasNextLine()) {
            String line = in.nextLine().trim();
            lineNumber++;

            if (line.isEmpty()) {
                continue;            // ignore blank lines, e.g. at the end of the file
            }

            // split(",") cuts the line at every comma and returns an array of Strings:
            // "Test,Tomato,500,Techiman,1,transport,Open truck,6"
            //   -> {"Test", "Tomato", "500", "Techiman", "1", "transport", "Open truck", "6"}
            String[] cols = line.split(",");
            if (cols.length != SCENARIO_COLUMNS) {
                in.close();
                throw new IllegalArgumentException("Line " + lineNumber + ": expected "
                        + SCENARIO_COLUMNS + " columns but found " + cols.length + ".");
            }

            // Only keep rows of the first scenario.
            String name = cols[0].trim();
            if (scenarioName.isEmpty()) {
                scenarioName = name;
            } else if (!scenarioName.equals(name)) {
                continue;            // this row belongs to another scenario, skip it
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

        // 4. Close the file, then check that we found at least one leg.
        in.close();
        if (expectedOrder == 1) {
            throw new IllegalArgumentException("No legs found in " + file.getPath());
        }
        return journey;
    }

    /**
     * Builds one leg from the leg_kind and leg_type columns,
     * e.g. "transport" + "Open truck" becomes new JourneyLeg(new OpenTruck(), hours).
     */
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

    /** Turns text such as "6" into the number 6, with a clear message if it is not a number. */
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
