package com.freshtrack.ui;

import com.freshtrack.simulation.Condition;
import com.freshtrack.simulation.SimulationEngine;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Results screen: the summary of one finished run.
 *
 *   [Final freshness] [Kg lost] [Journey] [Hottest]     <- four stat cards
 *   +--- Freshness over time (line chart) ------------+
 *   +--- Temperature over time (line chart) ----------+
 *   [Export CSV]  [Compare with cold chain ->]
 *
 * A LineChart needs two axes (NumberAxis = an axis of numbers) and one or more
 * series. A series is a list of points (x, y): here x = hour, y = freshness.
 */
public class ResultsScreen {

    private final SimulationEngine engine;
    private final FreshTrackApp app;
    private final VBox root = new VBox();

    private final Label runLabel = new Label();
    private final StatCard freshnessCard = new StatCard("Final freshness");
    private final StatCard kgLostCard = new StatCard("Kg lost");
    private final StatCard hoursCard = new StatCard("Journey");
    private final StatCard hottestCard = new StatCard("Hottest");

    private final LineChart<Number, Number> freshnessChart;
    private final LineChart<Number, Number> temperatureChart;

    public ResultsScreen(SimulationEngine engine, FreshTrackApp app) {
        this.engine = engine;
        this.app = app;

        Label title = new Label("Results");
        title.getStyleClass().add("title");
        runLabel.getStyleClass().add("muted");

        HBox cards = new HBox(freshnessCard, kgLostCard, hoursCard, hottestCard);
        cards.getStyleClass().add("row");
        HBox.setHgrow(freshnessCard, Priority.ALWAYS);
        HBox.setHgrow(kgLostCard, Priority.ALWAYS);
        HBox.setHgrow(hoursCard, Priority.ALWAYS);
        HBox.setHgrow(hottestCard, Priority.ALWAYS);

        freshnessChart = makeChart("Freshness over time", "Freshness (%)", 0, 100);
        temperatureChart = makeChart("Temperature over time", "Temperature (°C)", 0, 40);
        temperatureChart.getStyleClass().add("temperature-chart");

        HBox charts = new HBox(chartCard(freshnessChart), chartCard(temperatureChart));
        charts.getStyleClass().add("row");

        Button exportButton = new Button("⤓  Export CSV");
        exportButton.getStyleClass().add("secondary");
        exportButton.setOnAction(e -> export());

        Button compareButton = new Button("Compare with another setup  →");
        compareButton.getStyleClass().add("primary");
        compareButton.setOnAction(e -> app.showComparison());

        HBox actions = new HBox(exportButton, compareButton);
        actions.setAlignment(Pos.CENTER_LEFT);
        actions.getStyleClass().add("row");

        root.getStyleClass().add("screen");
        root.getChildren().addAll(title, runLabel, cards, charts, actions);
    }

    /** Fills the cards and charts with a run's numbers. */
    public void showRun(SampleRun run) {
        runLabel.setText(run.getProduce() + ", " + (int) run.getQuantityKg() + " kg  |  " + run.getLabel());

        double finalFreshness = run.getFinalFreshness();
        freshnessCard.setValue(SampleRun.round1(finalFreshness) + " %");
        freshnessCard.setColor(SampleRun.colorOf(finalFreshness));
        freshnessCard.setNote(SampleRun.statusOf(finalFreshness));
        kgLostCard.setValue(SampleRun.round1(run.getKgLost()) + " kg");
        kgLostCard.setNote("of " + (int) run.getQuantityKg() + " kg");
        hoursCard.setValue(run.getTotalHours() + " h");
        hoursCard.setNote("3 legs");
        hottestCard.setValue(SampleRun.round1(run.getMaxTemperature()) + " °C");
        hottestCard.setNote("highest temperature");

        // One series per chart: one point per hour.
        XYChart.Series<Number, Number> freshness = new XYChart.Series<>();
        freshness.setName("Freshness");
        XYChart.Series<Number, Number> temperature = new XYChart.Series<>();
        temperature.setName("Temperature");
        for (Condition c : run.getConditions()) {
            freshness.getData().add(new XYChart.Data<>(c.getHour(), c.getFreshness()));
            temperature.getData().add(new XYChart.Data<>(c.getHour(), c.getTemperature()));
        }
        freshnessChart.getData().setAll(freshness);
        temperatureChart.getData().setAll(temperature);
    }

    /** Step 3 connects this to ResultsExporter through SimulationEngine. */
    private void export() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Export CSV");
        alert.setHeaderText("Export is not connected yet");
        alert.setContentText("In step 3 this button will save the hourly results as a CSV file, "
                + "using ResultsExporter through SimulationEngine.");
        // A pop-up has its own window, so give it the dark theme too.
        alert.getDialogPane().getStylesheets().add(
                ResultsScreen.class.getResource("/com/freshtrack/ui/styles.css").toExternalForm());
        alert.showAndWait();
    }

    /** Builds an empty line chart with hours along the bottom. */
    private LineChart<Number, Number> makeChart(String title, String yLabel, double yMin, double yMax) {
        NumberAxis xAxis = new NumberAxis();
        xAxis.setLabel("Hour");
        // (min, max, gap between ticks): we fix the range instead of letting JavaFX guess.
        NumberAxis yAxis = new NumberAxis(yMin, yMax, (yMax - yMin) / 5);
        yAxis.setLabel(yLabel);

        LineChart<Number, Number> chart = new LineChart<>(xAxis, yAxis);
        chart.setTitle(title);
        chart.setCreateSymbols(false);   // a smooth line, no dot on every hour
        chart.setLegendVisible(false);
        chart.setAnimated(false);
        return chart;
    }

    private VBox chartCard(LineChart<Number, Number> chart) {
        VBox card = new VBox(chart);
        card.getStyleClass().add("card");
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    public Parent getView() {
        return root;
    }
}
