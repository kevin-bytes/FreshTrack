package freshtrack;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.util.List;

public class ResultsExporter {

    private final String folder;

    public ResultsExporter(String folder) {
        this.folder = (folder == null || folder.isBlank()) ? "results" : folder;
    }

    public String getFolder() {
        return folder;
    }

    public void write(List<Condition> conditions, String file) {
        if (conditions == null) {
            throw new InvalidJourneyException("Conditions cannot be null");
        }
        if (file == null || file.isBlank()) {
            throw new InvalidJourneyException("File name cannot be blank");
        }

        File dir = new File(folder);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        File target = new File(dir, file.trim());

        try (PrintWriter out = new PrintWriter(new FileWriter(target))) {
            out.println("hour,temperature_c,freshness");
            for (Condition c : conditions) {
                out.printf("%d,%.2f,%.2f%n", c.getHour(), c.getTemperature(), c.getFreshness());
            }
        } catch (IOException e) {
            throw new InvalidJourneyException("Could not write CSV file: " + e.getMessage(), e);
        }
    }

    public Journey read(String file) {
        Journey journey = new Journey();
        String firstScenario = null;

        try (BufferedReader reader = openReader(file)) {
            String line;
            boolean header = true;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                if (header && line.startsWith("scenario,")) {
                    header = false;
                    continue;
                }
                header = false;

                String[] parts = line.split(",");
                if (parts.length < 8) {
                    throw new InvalidJourneyException("Invalid CSV row: " + line);
                }
                String scenarioName = parts[0].trim();
                if (firstScenario == null) {
                    firstScenario = scenarioName;
                } else if (!firstScenario.equals(scenarioName)) {
                    break;
                }

                String kind = parts[5].trim();
                String type = parts[6].trim();
                int hours = Integer.parseInt(parts[7].trim());

                if ("transport".equalsIgnoreCase(kind)) {
                    journey.addLeg(new JourneyLeg(createTransport(type), hours));
                } else if ("storage".equalsIgnoreCase(kind)) {
                    journey.addLeg(new JourneyLeg(createStorage(type), hours));
                } else {
                    throw new InvalidJourneyException("Unknown leg kind: " + kind);
                }
            }
        } catch (IOException | NumberFormatException e) {
            throw new InvalidJourneyException("Could not read scenario file: " + e.getMessage(), e);
        }

        journey.validate();
        return journey;
    }

    private BufferedReader openReader(String file) throws IOException {
        if (file == null || file.isBlank()) {
            throw new InvalidJourneyException("File path cannot be blank");
        }
        File f = new File(file.trim());
        if (f.exists()) {
            return new BufferedReader(new FileReader(f));
        }
        String resourcePath = file.startsWith("/") ? file : "/" + file;
        InputStream in = ResultsExporter.class.getResourceAsStream(resourcePath);
        if (in == null) {
            throw new InvalidJourneyException("Scenario file not found: " + file);
        }
        return new BufferedReader(new InputStreamReader(in));
    }

    private Transport createTransport(String type) {
        return switch (type) {
            case "Open truck" -> new OpenTruck();
            case "Refrigerated truck" -> new RefrigeratedTruck();
            default -> throw new InvalidJourneyException("Unknown transport type: " + type);
        };
    }

    private Storage createStorage(String type) {
        return switch (type) {
            case "Warehouse" -> new Warehouse();
            case "Cold room" -> new ColdRoom();
            default -> throw new InvalidJourneyException("Unknown storage type: " + type);
        };
    }
}
