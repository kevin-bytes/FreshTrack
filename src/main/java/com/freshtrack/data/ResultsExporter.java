package com.freshtrack.data;

import com.freshtrack.simulation.Condition;
import com.freshtrack.simulation.Journey;

import java.util.List;

/**
 * Reads and writes CSV files. Column formats are in docs/DATA_FORMAT.md.
 *
 * Owner area: data
 */
public class ResultsExporter {

    /** Folder that exported results go into, e.g. "results". */
    private final String folder;

    public ResultsExporter(String folder) {
        this.folder = folder;
    }

    public String getFolder() {
        return folder;
    }

    /** Writes one row per Condition to {@code folder/file}. */
    public void write(List<Condition> conditions, String file) {
        throw new UnsupportedOperationException("TODO: ResultsExporter.write");
    }

    /** Reads a scenario CSV and rebuilds its Journey. */
    public Journey read(String file) {
        throw new UnsupportedOperationException("TODO: ResultsExporter.read");
    }
}
