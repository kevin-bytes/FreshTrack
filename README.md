# FreshTrack

FreshTrack is a Java and JavaFX application that simulates how fresh farm produce spoils during transport and storage in Ghana. You configure a batch (produce type, origin, and quantity), select a transport mode and storage type, run the simulation hour by hour, compare two setups side by side, and export the hourly results to CSV.

Built as an Object-Oriented Programming course project at Ashesi University (Group 8).

## Features

- Four produce types (`Tomato`, `Yam`, `Maize`, `Mango`) with individual spoilage rates and temperature sensitivities
- Two spoilage models (`LinearSpoilageModel` and `HeatSensitiveSpoilageModel`) implementing `SpoilageModel`
- Two transport types (`OpenTruck`, `RefrigeratedTruck`) and two storage types (`Warehouse`, `ColdRoom`)
- Hour-by-hour simulation recording temperature, freshness, and kilograms lost
- Side-by-side comparison of two cold-chain setups for the same batch
- CSV import of sample scenarios and CSV export of hourly results via `ResultsExporter`
- JavaFX desktop GUI (`FreshTrackApp`) with Setup, Simulation, Comparison, and Results tabs

## Object-Oriented Design

| Concept | Implementation |
|---|---|
| Inheritance | `Produce` (`Tomato`, `Yam`, `Maize`, `Mango`), `Transport` (`OpenTruck`, `RefrigeratedTruck`), `Storage` (`Warehouse`, `ColdRoom`) |
| Interface | `SpoilageModel` implemented by `LinearSpoilageModel` and `HeatSensitiveSpoilageModel` |
| Polymorphism | Subclasses override `getBaseRate()`, `tempFactor(double)`, `tempAt(int)`, and `calculateLoss(Produce, double)` |
| Composition | `Batch` holds a `Produce`; `JourneyLeg` holds a `Transport` or `Storage`; `Journey` holds a list of `JourneyLeg` objects |
| Collections | `ArrayList<JourneyLeg>`, `List<Condition>`, and `HashMap<Batch, List<Condition>>` |
| File I/O | `ResultsExporter` reads scenario CSVs and writes hourly result CSVs |

UML class diagram: [docs/class-diagram.png](docs/class-diagram.png)

## Requirements

- **JDK 17 or newer** (Maven and JavaFX dependencies are downloaded automatically by the Maven wrapper)

## Launch Instructions

From the repository root:

```bash
# macOS / Linux
./mvnw javafx:run

# Windows
mvnw.cmd javafx:run
```

In an IDE (IntelliJ IDEA, VS Code, or Eclipse), open the folder as a Maven project (`pom.xml`) and run the Maven `javafx:run` goal (or run `freshtrack.FreshTrackApp` with JavaFX module arguments configured).

## Sample Data

Sample CSV files and format documentation:

- [src/main/resources/data/produce.csv](src/main/resources/data/produce.csv) — reference produce ideal temperature ranges and base spoilage rates
- [src/main/resources/data/sample-scenario.csv](src/main/resources/data/sample-scenario.csv) — sample Techiman tomato journeys (open truck vs. cold chain), loadable directly from the Setup tab
- [docs/DATA_FORMAT.md](docs/DATA_FORMAT.md) — column specifications for input and exported CSV files

## Tests

Unit tests are written with JUnit 5 in `src/test/java/freshtrack/`:

- [src/test/java/freshtrack/ProduceTest.java](src/test/java/freshtrack/ProduceTest.java) — produce base rates, heat sensitivity, and yam chilling injury
- [src/test/java/freshtrack/BatchTest.java](src/test/java/freshtrack/BatchTest.java) — freshness updates, sellable limit loss calculations, and input validation
- [src/test/java/freshtrack/SimulationAndExporterTest.java](src/test/java/freshtrack/SimulationAndExporterTest.java) — journey validation, simulation runs, spoilage models, and CSV import/export

Run all tests and verify the build:

```bash
# macOS / Linux
./mvnw test
./mvnw verify

# Windows
mvnw.cmd test
mvnw.cmd verify
```

To run a single test class:

```bash
./mvnw test -Dtest=BatchTest
```

## Project Structure

```text
FreshTrack/
  pom.xml                                    Maven configuration (Java 17, JavaFX 21, JUnit 5)
  mvnw / mvnw.cmd                            Maven wrapper scripts
  docs/
    class-diagram.png                        UML class diagram
    DATA_FORMAT.md                           CSV format specification
  src/
    main/
      java/freshtrack/
        Produce.java                         Abstract produce class
        Tomato.java, Yam.java,
        Maize.java, Mango.java               Produce subclasses
        Batch.java                           Produce batch, freshness, and lost kg logic
        SpoilageModel.java                   Spoilage calculation interface
        LinearSpoilageModel.java             Linear temperature spoilage model
        HeatSensitiveSpoilageModel.java      Accelerated heat spoilage model
        Transport.java                       Abstract transport class
        OpenTruck.java,
        RefrigeratedTruck.java               Transport subclasses
        Storage.java                         Abstract storage class
        Warehouse.java, ColdRoom.java        Storage subclasses
        JourneyLeg.java                      Single transport or storage leg
        Journey.java                         Ordered list of journey legs
        Condition.java                       Hourly temperature and freshness snapshot
        Simulation.java                      Runs a Batch through a Journey hour by hour
        ResultsExporter.java                 CSV reader and writer
        InvalidJourneyException.java         Validation exception
        FreshTrackApp.java                   JavaFX GUI entry point
      resources/
        com/freshtrack/ui/styles.css         JavaFX stylesheet
        data/produce.csv                     Sample produce reference values
        data/sample-scenario.csv             Sample journey scenarios
    test/
      java/freshtrack/
        ProduceTest.java
        BatchTest.java
        SimulationAndExporterTest.java
```
