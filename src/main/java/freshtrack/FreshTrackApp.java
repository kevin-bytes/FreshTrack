package freshtrack;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.Spinner;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.List;

/** JavaFX application for FreshTrack, directly connected to Batch, Journey, Simulation and ResultsExporter. */
public class FreshTrackApp extends Application {

    private final ResultsExporter exporter = new ResultsExporter("results");
    private TabPane tabs;
    private Tab simTab;
    private Tab compTab;
    private Tab resultsTab;

    // Setup inputs
    private final ComboBox<String> produceBox = new ComboBox<>();
    private final TextField originField = new TextField("Techiman");
    private final TextField quantityField = new TextField("500");
    private final ComboBox<String> transportBox = new ComboBox<>();
    private final Spinner<Integer> transportHoursBox = new Spinner<>(0, 240, 6);
    private final ComboBox<String> storageBox = new ComboBox<>();
    private final Spinner<Integer> storageHoursBox = new Spinner<>(0, 500, 12);
    private final ComboBox<String> modelBox = new ComboBox<>();
    private final Label setupFeedback = new Label();

    // Simulation playback state
    private final Label simSummaryLabel = new Label("Run a simulation from the Setup tab first.");
    private final Label hourLabel = new Label("--");
    private final Label stageLabel = new Label("--");
    private final Label tempLabel = new Label("--");
    private final Label freshLabel = new Label("--");
    private final Label lostLabel = new Label("--");
    private final ProgressBar freshBar = new ProgressBar(1.0);
    private final Label simDoneBanner = new Label();
    private final Button playPauseBtn = new Button("Start");
    private final Button stepBtn = new Button("Step +1h");
    private final Button resetBtn = new Button("Reset");
    private final ComboBox<String> speedBox = new ComboBox<>();
    private final XYChart.Series<Number, Number> simFreshSeries = new XYChart.Series<>();
    private final XYChart.Series<Number, Number> simTempSeries = new XYChart.Series<>();

    private Batch currentBatch;
    private List<Condition> currentConditions;
    private int currentTransportHours;
    private String currentTransportName;
    private String currentStorageName;
    private int currentIndex = 0;
    private Timeline timeline;

    // Comparison controls
    private final ComboBox<String> compProduceBox = new ComboBox<>();
    private final TextField compQtyField = new TextField("500");
    private final ComboBox<String> compModelBox = new ComboBox<>();
    private final ComboBox<String> transABox = new ComboBox<>();
    private final Spinner<Integer> transHoursA = new Spinner<>(0, 240, 6);
    private final ComboBox<String> storABox = new ComboBox<>();
    private final Spinner<Integer> storHoursA = new Spinner<>(0, 500, 12);
    private final ComboBox<String> transBBox = new ComboBox<>();
    private final Spinner<Integer> transHoursB = new Spinner<>(0, 240, 6);
    private final ComboBox<String> storBBox = new ComboBox<>();
    private final Spinner<Integer> storHoursB = new Spinner<>(0, 500, 12);
    private final Label compResultA = new Label("Not run yet");
    private final Label compResultB = new Label("Not run yet");
    private final Label compBanner = new Label("Click Run Comparison to compare two setups.");
    private final Label compError = new Label();
    private final XYChart.Series<Number, Number> compSeriesA = new XYChart.Series<>();
    private final XYChart.Series<Number, Number> compSeriesB = new XYChart.Series<>();

    // Results table controls
    private final Label resultsSummary = new Label("Run a simulation to see hourly results.");
    private final TextField exportFileField = new TextField("freshtrack-results.csv");
    private final Button exportBtn = new Button("Export CSV");
    private final Label exportStatus = new Label();
    private final TableView<Condition> resultsTable = new TableView<>();

    @Override
    public void start(Stage stage) {
        Tab setupTab = new Tab("Setup", createSetupTab());
        simTab = new Tab("Simulation", createSimulationTab());
        compTab = new Tab("Comparison", createComparisonTab());
        resultsTab = new Tab("Results", createResultsTab());

        tabs = new TabPane(setupTab, simTab, compTab, resultsTab);
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        runComparison();

        Scene scene = new Scene(tabs, 960, 660);
        scene.getStylesheets().add(FreshTrackApp.class.getResource("/com/freshtrack/ui/styles.css").toExternalForm());
        stage.setTitle("FreshTrack");
        stage.setScene(scene);
        stage.show();
    }

    private VBox createSetupTab() {
        VBox root = new VBox();
        root.getStyleClass().add("screen");

        Label title = new Label("Journey Setup");
        title.getStyleClass().add("title");

        produceBox.getItems().addAll("Tomato", "Yam", "Maize", "Mango");
        produceBox.setValue("Tomato");
        transportBox.getItems().addAll("Open truck", "Refrigerated truck");
        transportBox.setValue("Open truck");
        storageBox.getItems().addAll("Warehouse", "Cold room");
        storageBox.setValue("Warehouse");
        modelBox.getItems().addAll("Linear", "Heat-sensitive");
        modelBox.setValue("Linear");
        transportHoursBox.setEditable(true);
        storageHoursBox.setEditable(true);

        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(10);
        grid.add(new Label("Produce:"), 0, 0);
        grid.add(produceBox, 1, 0);
        grid.add(new Label("Origin:"), 0, 1);
        grid.add(originField, 1, 1);
        grid.add(new Label("Quantity (kg):"), 0, 2);
        grid.add(quantityField, 1, 2);
        grid.add(new Label("Transport:"), 0, 3);
        grid.add(transportBox, 1, 3);
        grid.add(new Label("Transport Hours:"), 0, 4);
        grid.add(transportHoursBox, 1, 4);
        grid.add(new Label("Storage:"), 0, 5);
        grid.add(storageBox, 1, 5);
        grid.add(new Label("Storage Hours:"), 0, 6);
        grid.add(storageHoursBox, 1, 6);
        grid.add(new Label("Spoilage Model:"), 0, 7);
        grid.add(modelBox, 1, 7);

        VBox card = new VBox(grid);
        card.getStyleClass().add("card");

        Button runBtn = new Button("Run Simulation");
        runBtn.getStyleClass().add("primary-button");
        runBtn.setOnAction(e -> runSimulation());

        Button compareBtn = new Button("Compare vs Cold Chain");
        compareBtn.getStyleClass().add("secondary-button");
        compareBtn.setOnAction(e -> sendToComparison());

        Button sampleBtn = new Button("Load Sample Journey");
        sampleBtn.getStyleClass().add("secondary-button");
        sampleBtn.setOnAction(e -> loadSampleJourney());

        HBox buttons = new HBox(10, runBtn, compareBtn, sampleBtn);
        root.getChildren().addAll(title, card, buttons, setupFeedback);
        return root;
    }

    private VBox createSimulationTab() {
        VBox root = new VBox();
        root.getStyleClass().add("screen");

        Label title = new Label("Simulation");
        title.getStyleClass().add("title");
        simSummaryLabel.getStyleClass().add("subtitle");

        playPauseBtn.getStyleClass().add("primary-button");
        stepBtn.getStyleClass().add("secondary-button");
        resetBtn.getStyleClass().add("secondary-button");
        Button viewResultsBtn = new Button("View Results");
        viewResultsBtn.getStyleClass().add("secondary-button");

        speedBox.getItems().addAll("1x", "2x", "5x", "10x");
        speedBox.setValue("2x");
        speedBox.setOnAction(e -> {
            if (timeline != null && timeline.getStatus() == Timeline.Status.RUNNING) {
                startTimeline();
            }
        });

        playPauseBtn.setOnAction(e -> togglePlayPause());
        stepBtn.setOnAction(e -> stepForward());
        resetBtn.setOnAction(e -> resetPlayback());
        viewResultsBtn.setOnAction(e -> tabs.getSelectionModel().select(resultsTab));

        HBox controls = new HBox(10, playPauseBtn, stepBtn, resetBtn, new Label("Speed:"), speedBox, viewResultsBtn);
        controls.getStyleClass().add("card");
        controls.setAlignment(Pos.CENTER_LEFT);

        HBox metrics = new HBox(12,
                metricCard("Hour", hourLabel),
                metricCard("Stage", stageLabel),
                metricCard("Temperature", tempLabel),
                metricCard("Freshness", freshLabel),
                metricCard("Lost", lostLabel));

        VBox barBox = new VBox(8, new Label("Batch Freshness"), freshBar, simDoneBanner);
        barBox.getStyleClass().add("card");
        freshBar.setMaxWidth(Double.MAX_VALUE);

        NumberAxis xAxis = new NumberAxis();
        xAxis.setLabel("Hour");
        NumberAxis yAxis = new NumberAxis(0, 105, 10);
        LineChart<Number, Number> chart = new LineChart<>(xAxis, yAxis);
        chart.setCreateSymbols(false);
        chart.setAnimated(false);
        chart.setPrefHeight(260);
        simFreshSeries.setName("Freshness (%)");
        simTempSeries.setName("Temperature (°C)");
        chart.getData().add(simFreshSeries);
        chart.getData().add(simTempSeries);

        playPauseBtn.setDisable(true);
        stepBtn.setDisable(true);
        resetBtn.setDisable(true);

        root.getChildren().addAll(title, simSummaryLabel, controls, metrics, barBox, chart);
        return root;
    }

    private VBox createComparisonTab() {
        VBox root = new VBox();
        root.getStyleClass().add("screen");

        Label title = new Label("Comparison");
        title.getStyleClass().add("title");

        compProduceBox.getItems().addAll("Tomato", "Yam", "Maize", "Mango");
        compProduceBox.setValue("Tomato");
        compModelBox.getItems().addAll("Linear", "Heat-sensitive");
        compModelBox.setValue("Linear");
        compQtyField.setPrefWidth(75);

        transABox.getItems().addAll("Open truck", "Refrigerated truck");
        transABox.setValue("Open truck");
        storABox.getItems().addAll("Warehouse", "Cold room");
        storABox.setValue("Warehouse");

        transBBox.getItems().addAll("Open truck", "Refrigerated truck");
        transBBox.setValue("Refrigerated truck");
        storBBox.getItems().addAll("Warehouse", "Cold room");
        storBBox.setValue("Cold room");

        transHoursA.setEditable(true);
        storHoursA.setEditable(true);
        transHoursB.setEditable(true);
        storHoursB.setEditable(true);

        Button compareBtn = new Button("Run Comparison");
        compareBtn.getStyleClass().add("primary-button");
        compareBtn.setOnAction(e -> runComparison());

        HBox topBar = new HBox(10,
                new Label("Produce:"), compProduceBox,
                new Label("Qty (kg):"), compQtyField,
                new Label("Model:"), compModelBox,
                compareBtn);
        topBar.getStyleClass().add("card");
        topBar.setAlignment(Pos.CENTER_LEFT);

        VBox cardA = setupCard("Setup A", transABox, transHoursA, storABox, storHoursA, compResultA);
        VBox cardB = setupCard("Setup B", transBBox, transHoursB, storBBox, storHoursB, compResultB);
        HBox.setHgrow(cardA, Priority.ALWAYS);
        HBox.setHgrow(cardB, Priority.ALWAYS);
        HBox row = new HBox(12, cardA, cardB);

        compBanner.getStyleClass().setAll("banner-good");
        compBanner.setMaxWidth(Double.MAX_VALUE);
        compError.getStyleClass().add("error-label");

        NumberAxis xAxis = new NumberAxis();
        xAxis.setLabel("Hour");
        NumberAxis yAxis = new NumberAxis(0, 105, 10);
        LineChart<Number, Number> chart = new LineChart<>(xAxis, yAxis);
        chart.setCreateSymbols(false);
        chart.setAnimated(false);
        chart.setPrefHeight(250);
        compSeriesA.setName("Setup A");
        compSeriesB.setName("Setup B");
        chart.getData().add(compSeriesA);
        chart.getData().add(compSeriesB);

        root.getChildren().addAll(title, topBar, row, compError, compBanner, chart);
        return root;
    }

    private VBox createResultsTab() {
        VBox root = new VBox();
        root.getStyleClass().add("screen");

        Label title = new Label("Results & CSV Export");
        title.getStyleClass().add("title");
        resultsSummary.getStyleClass().add("subtitle");

        exportBtn.getStyleClass().add("primary-button");
        exportBtn.setDisable(true);
        exportBtn.setOnAction(e -> exportResults());
        HBox exportBar = new HBox(10, new Label("File (results/):"), exportFileField, exportBtn, exportStatus);
        exportBar.setAlignment(Pos.CENTER_LEFT);

        TableColumn<Condition, String> hourCol = new TableColumn<>("Hour");
        hourCol.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getHour())));
        TableColumn<Condition, String> tempCol = new TableColumn<>("Temperature (°C)");
        tempCol.setCellValueFactory(c -> new SimpleStringProperty(String.format("%.2f", c.getValue().getTemperature())));
        TableColumn<Condition, String> freshCol = new TableColumn<>("Freshness (%)");
        freshCol.setCellValueFactory(c -> new SimpleStringProperty(String.format("%.2f", c.getValue().getFreshness())));

        resultsTable.getColumns().add(hourCol);
        resultsTable.getColumns().add(tempCol);
        resultsTable.getColumns().add(freshCol);
        resultsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        VBox.setVgrow(resultsTable, Priority.ALWAYS);

        root.getChildren().addAll(title, resultsSummary, exportBar, resultsTable);
        return root;
    }

    public void runSimulation() {
        try {
            setupFeedback.setText("");
            double qty = Double.parseDouble(quantityField.getText().trim());
            int tHours = readSpinner(transportHoursBox);
            int sHours = readSpinner(storageHoursBox);

            Batch batch = new Batch(createProduce(produceBox.getValue()), qty, originField.getText().trim());
            Journey journey = buildJourney(transportBox.getValue(), tHours, storageBox.getValue(), sHours);
            Simulation sim = new Simulation(createModel(modelBox.getValue()));

            currentBatch = batch;
            currentConditions = sim.run(batch, journey);
            currentTransportHours = tHours;
            currentTransportName = transportBox.getValue();
            currentStorageName = storageBox.getValue();

            simSummaryLabel.setText(String.format("%s (%.0f kg from %s) | %s %dh -> %s %dh",
                    batch.getProduce().getName(), qty, batch.getOrigin(),
                    currentTransportName, tHours, currentStorageName, sHours));

            playPauseBtn.setDisable(false);
            stepBtn.setDisable(false);
            resetBtn.setDisable(false);
            resetPlayback();
            startTimeline();

            double sellable = Math.max(0.0, qty - batch.lostKg());
            resultsSummary.setText(String.format("%s (%.0f kg) | Final Freshness: %.1f%% | Sellable: %.1f kg | Lost: %.1f kg",
                    batch.getProduce().getName(), qty, batch.getFreshness(), sellable, batch.lostKg()));
            resultsTable.getItems().setAll(currentConditions);
            exportBtn.setDisable(false);
            exportStatus.setText("");

            tabs.getSelectionModel().select(simTab);
        } catch (NumberFormatException e) {
            setupFeedback.getStyleClass().setAll("error-label");
            setupFeedback.setText("Quantity and hours must be valid numbers.");
        } catch (InvalidJourneyException | IllegalArgumentException ex) {
            setupFeedback.getStyleClass().setAll("error-label");
            setupFeedback.setText(ex.getMessage());
        }
    }

    public void sendToComparison() {
        try {
            compProduceBox.setValue(produceBox.getValue());
            compQtyField.setText(quantityField.getText().trim());
            compModelBox.setValue(modelBox.getValue());
            transABox.setValue(transportBox.getValue());
            transHoursA.getValueFactory().setValue(readSpinner(transportHoursBox));
            storABox.setValue(storageBox.getValue());
            storHoursA.getValueFactory().setValue(readSpinner(storageHoursBox));
            transBBox.setValue("Refrigerated truck");
            transHoursB.getValueFactory().setValue(readSpinner(transportHoursBox));
            storBBox.setValue("Cold room");
            storHoursB.getValueFactory().setValue(readSpinner(storageHoursBox));
            runComparison();
            tabs.getSelectionModel().select(compTab);
        } catch (NumberFormatException e) {
            setupFeedback.getStyleClass().setAll("error-label");
            setupFeedback.setText("Hours must be valid whole numbers.");
        }
    }

    public void runComparison() {
        try {
            compError.setText("");
            double qty = Double.parseDouble(compQtyField.getText().trim());
            Produce pA = createProduce(compProduceBox.getValue());
            Produce pB = createProduce(compProduceBox.getValue());
            Batch bA = new Batch(pA, qty, "Ghana");
            Batch bB = new Batch(pB, qty, "Ghana");

            Journey jA = buildJourney(transABox.getValue(), readSpinner(transHoursA), storABox.getValue(), readSpinner(storHoursA));
            Journey jB = buildJourney(transBBox.getValue(), readSpinner(transHoursB), storBBox.getValue(), readSpinner(storHoursB));

            SpoilageModel model = createModel(compModelBox.getValue());
            List<Condition> cA = new Simulation(model).run(bA, jA);
            List<Condition> cB = new Simulation(model).run(bB, jB);

            compResultA.setText(String.format("Freshness: %.1f%% | Lost: %.1f kg", bA.getFreshness(), bA.lostKg()));
            compResultB.setText(String.format("Freshness: %.1f%% | Lost: %.1f kg", bB.getFreshness(), bB.lostKg()));

            double saved = bA.lostKg() - bB.lostKg();
            if (saved > 0.05) {
                compBanner.getStyleClass().setAll("banner-good");
                compBanner.setText(String.format("Setup B saves %.1f kg compared to Setup A.", saved));
            } else if (saved < -0.05) {
                compBanner.getStyleClass().setAll("banner-warn");
                compBanner.setText(String.format("Setup A saves %.1f kg compared to Setup B.", -saved));
            } else {
                compBanner.getStyleClass().setAll("banner-good");
                compBanner.setText(String.format("Both setups lose %.1f kg.", bA.lostKg()));
            }

            compSeriesA.getData().clear();
            for (Condition c : cA) {
                compSeriesA.getData().add(new XYChart.Data<>(c.getHour(), c.getFreshness()));
            }
            compSeriesB.getData().clear();
            for (Condition c : cB) {
                compSeriesB.getData().add(new XYChart.Data<>(c.getHour(), c.getFreshness()));
            }
        } catch (NumberFormatException e) {
            compError.setText("Quantity and hours must be valid numbers.");
        } catch (InvalidJourneyException | IllegalArgumentException ex) {
            compError.setText(ex.getMessage());
        }
    }

    public void exportResults() {
        if (currentConditions == null) {
            return;
        }
        String fileName = exportFileField.getText().trim();
        if (fileName.isEmpty()) {
            fileName = "freshtrack-results.csv";
        }
        exporter.write(currentConditions, fileName);
        exportStatus.getStyleClass().setAll("status-label");
        exportStatus.setText("Saved to results/" + fileName);
    }

    private void loadSampleJourney() {
        try {
            Journey sample = exporter.read("/data/sample-scenario.csv");
            int tHours = 0;
            int sHours = 0;
            for (JourneyLeg leg : sample.getLegs()) {
                if (leg.getTransport() != null) {
                    transportBox.setValue(leg.getStageName());
                    tHours += leg.getHours();
                } else {
                    storageBox.setValue(leg.getStageName());
                    sHours += leg.getHours();
                }
            }
            produceBox.setValue("Tomato");
            originField.setText("Techiman");
            quantityField.setText("500");
            transportHoursBox.getValueFactory().setValue(tHours);
            storageHoursBox.getValueFactory().setValue(sHours);
            setupFeedback.getStyleClass().setAll("status-label");
            setupFeedback.setText("Loaded sample journey from sample-scenario.csv.");
        } catch (InvalidJourneyException ex) {
            setupFeedback.getStyleClass().setAll("error-label");
            setupFeedback.setText(ex.getMessage());
        }
    }

    private void togglePlayPause() {
        if (currentConditions == null) {
            return;
        }
        if (timeline != null && timeline.getStatus() == Timeline.Status.RUNNING) {
            stopTimeline();
            playPauseBtn.setText("Resume");
        } else {
            if (currentIndex >= currentConditions.size() - 1) {
                resetPlayback();
            }
            startTimeline();
        }
    }

    private void startTimeline() {
        stopTimeline();
        playPauseBtn.setText("Pause");
        Duration interval = switch (speedBox.getValue()) {
            case "1x" -> Duration.millis(450);
            case "5x" -> Duration.millis(100);
            case "10x" -> Duration.millis(40);
            default -> Duration.millis(220);
        };
        timeline = new Timeline(new KeyFrame(interval, e -> {
            if (!stepForward()) {
                stopTimeline();
                playPauseBtn.setText("Replay");
            }
        }));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    private void stopTimeline() {
        if (timeline != null) {
            timeline.stop();
            timeline = null;
        }
    }

    private boolean stepForward() {
        if (currentConditions == null || currentIndex + 1 >= currentConditions.size()) {
            return false;
        }
        currentIndex++;
        renderHour(currentIndex);
        if (currentIndex == currentConditions.size() - 1) {
            playPauseBtn.setText("Replay");
            return false;
        }
        return true;
    }

    private void resetPlayback() {
        stopTimeline();
        if (currentConditions == null || currentConditions.isEmpty()) {
            return;
        }
        currentIndex = 0;
        simFreshSeries.getData().clear();
        simTempSeries.getData().clear();
        simDoneBanner.setText("");
        simDoneBanner.getStyleClass().clear();
        renderHour(0);
        playPauseBtn.setText("Start");
    }

    private void renderHour(int idx) {
        Condition c = currentConditions.get(idx);
        simFreshSeries.getData().add(new XYChart.Data<>(c.getHour(), c.getFreshness()));
        simTempSeries.getData().add(new XYChart.Data<>(c.getHour(), c.getTemperature()));

        int total = currentConditions.size() - 1;
        hourLabel.setText(c.getHour() + " / " + total + " h");
        if (c.getHour() == 0) {
            stageLabel.setText("Start");
        } else if (c.getHour() <= currentTransportHours) {
            stageLabel.setText(currentTransportName);
        } else {
            stageLabel.setText(currentStorageName);
        }
        tempLabel.setText(String.format("%.1f °C", c.getTemperature()));
        freshLabel.setText(String.format("%.1f %%", c.getFreshness()));
        freshBar.setProgress(Math.max(0.0, Math.min(1.0, c.getFreshness() / 100.0)));

        if (idx == currentConditions.size() - 1 && currentBatch != null) {
            double lost = currentBatch.lostKg();
            double sellable = Math.max(0.0, currentBatch.getQuantityKg() - lost);
            lostLabel.setText(String.format("%.1f kg", lost));
            simDoneBanner.getStyleClass().setAll(lost > 0 ? "banner-warn" : "banner-good");
            simDoneBanner.setText(String.format("Complete: %.1f kg sellable, %.1f kg lost.", sellable, lost));
        } else {
            lostLabel.setText("...");
        }
    }

    private Journey buildJourney(String transType, int tHours, String storType, int sHours) {
        Journey journey = new Journey();
        if (tHours > 0) {
            journey.addLeg(new JourneyLeg(createTransport(transType), tHours));
        }
        if (sHours > 0) {
            journey.addLeg(new JourneyLeg(createStorage(storType), sHours));
        }
        journey.validate();
        return journey;
    }

    private Produce createProduce(String type) {
        return switch (type) {
            case "Tomato" -> new Tomato();
            case "Yam" -> new Yam();
            case "Maize" -> new Maize();
            case "Mango" -> new Mango();
            default -> throw new InvalidJourneyException("Unknown produce: " + type);
        };
    }

    private Transport createTransport(String type) {
        return switch (type) {
            case "Open truck" -> new OpenTruck();
            case "Refrigerated truck" -> new RefrigeratedTruck();
            default -> throw new InvalidJourneyException("Unknown transport: " + type);
        };
    }

    private Storage createStorage(String type) {
        return switch (type) {
            case "Warehouse" -> new Warehouse();
            case "Cold room" -> new ColdRoom();
            default -> throw new InvalidJourneyException("Unknown storage: " + type);
        };
    }

    private SpoilageModel createModel(String name) {
        return "Heat-sensitive".equals(name) ? new HeatSensitiveSpoilageModel() : new LinearSpoilageModel();
    }

    private int readSpinner(Spinner<Integer> spinner) {
        int val = Integer.parseInt(spinner.getEditor().getText().trim());
        spinner.getValueFactory().setValue(val);
        return val;
    }

    private static VBox metricCard(String title, Label value) {
        VBox box = new VBox(4);
        box.getStyleClass().add("card");
        box.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(box, Priority.ALWAYS);
        Label label = new Label(title);
        label.getStyleClass().add("metric-label");
        value.getStyleClass().add("metric-value");
        box.getChildren().addAll(label, value);
        return box;
    }

    private static VBox setupCard(String heading, ComboBox<String> tBox, Spinner<Integer> tHours,
                                  ComboBox<String> sBox, Spinner<Integer> sHours, Label outcome) {
        VBox box = new VBox(8);
        box.getStyleClass().add("card");
        Label title = new Label(heading);
        title.getStyleClass().add("section-heading");
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        grid.add(new Label("Transport:"), 0, 0);
        grid.add(tBox, 1, 0);
        grid.add(new Label("Hours:"), 0, 1);
        grid.add(tHours, 1, 1);
        grid.add(new Label("Storage:"), 0, 2);
        grid.add(sBox, 1, 2);
        grid.add(new Label("Hours:"), 0, 3);
        grid.add(sHours, 1, 3);
        outcome.getStyleClass().add("status-label");
        box.getChildren().addAll(title, grid, outcome);
        return box;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
