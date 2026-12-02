package com.freshtrack.ui;

import com.freshtrack.simulation.Condition;
import com.freshtrack.simulation.SimulationEngine;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * Comparison screen: the current journey against the other setup, side by side.
 * If you used an open truck and a warehouse, the other setup is a refrigerated truck
 * and a cold room, and the other way round. Same produce, quantity and hours.
 *
 *   [Setup A card]   [Setup B card]   [Kg saved card]
 *   +-- Freshness: two lines --+  +-- Kg still fresh / lost: bars --+
 */
public class ComparisonScreen {

    private final SimulationEngine engine;
    private final FreshTrackApp app;
    private final VBox root = new VBox();

    private final Label runLabel = new Label();
    private final HBox cards = new HBox();
    private final LineChart<Number, Number> lineChart;
    private final BarChart<String, Number> barChart;

    public ComparisonScreen(SimulationEngine engine, FreshTrackApp app) {
        this.engine = engine;
        this.app = app;

        Label title = new Label("Compare setups");
        title.getStyleClass().add("title");
        runLabel.getStyleClass().add("muted");
        cards.getStyleClass().add("row");

        // Line chart: freshness of both setups over the hours.
        NumberAxis xAxis = new NumberAxis();
        xAxis.setLabel("Hour");
        NumberAxis yAxis = new NumberAxis(0, 100, 20);
        yAxis.setLabel("Freshness (%)");
        lineChart = new LineChart<>(xAxis, yAxis);
        lineChart.setTitle("Freshness over time");
        lineChart.setCreateSymbols(false);
        lineChart.setAnimated(false);
        lineChart.getStyleClass().add("compare-chart");

        // Bar chart: kilograms still fresh and kilograms lost, for both setups.
        // A CategoryAxis shows words (category names) instead of numbers.
        CategoryAxis categories = new CategoryAxis();
        NumberAxis values = new NumberAxis();
        barChart = new BarChart<>(categories, values);
        barChart.setTitle("At the market (kg)");
        barChart.setAnimated(false);
        barChart.getStyleClass().add("compare-chart");

        VBox lineCard = new VBox(lineChart);
        lineCard.getStyleClass().add("card");
        VBox barCard = new VBox(barChart);
        barCard.getStyleClass().add("card");
        HBox.setHgrow(lineCard, Priority.ALWAYS);
        HBox.setHgrow(barCard, Priority.ALWAYS);
        HBox charts = new HBox(lineCard, barCard);
        charts.getStyleClass().add("row");

        root.getStyleClass().add("screen");
        root.getChildren().addAll(title, runLabel, cards, charts);
    }

    /** Compares the given run with the other setup for the same batch. */
    public void showRun(SampleRun a) {
        SampleRun b = otherSetup(a);
        runLabel.setText(a.getProduce() + ", " + (int) a.getQuantityKg() + " kg from the same farm, two ways");

        // Which setup loses less? The difference is what the better one saves.
        SampleRun better = a;
        SampleRun worse = b;
        if (b.getKgLost() < a.getKgLost()) {
            better = b;
            worse = a;
        }
        double kgSaved = worse.getKgLost() - better.getKgLost();

        StatCard savedCard = new StatCard("Kg saved");
        savedCard.setValue(SampleRun.round1(kgSaved) + " kg");
        savedCard.setColor(SampleRun.GREEN);
        savedCard.setNote("with " + better.getLabel());

        VBox cardA = setupCard("Setup A", a);
        VBox cardB = setupCard("Setup B", b);
        HBox.setHgrow(cardA, Priority.ALWAYS);
        HBox.setHgrow(cardB, Priority.ALWAYS);
        HBox.setHgrow(savedCard, Priority.ALWAYS);
        cards.getChildren().setAll(cardA, cardB, savedCard);

        // In the charts the open setup always comes first (amber) and the
        // refrigerated one second (blue), whichever one you picked on Setup.
        SampleRun open = a;
        SampleRun cold = b;
        if (a.getTransport().equals("Refrigerated truck")) {
            open = b;
            cold = a;
        }

        // Line chart: one series (line) per setup.
        lineChart.getData().setAll(freshnessSeries(open), freshnessSeries(cold));

        // Bar chart: one series per setup, two categories each.
        barChart.getData().setAll(barSeries(open), barSeries(cold));
    }

    /** Same batch and hours, but the opposite truck and store. */
    private SampleRun otherSetup(SampleRun run) {
        String transport = "Refrigerated truck";
        String storage = "Cold room";
        if (run.getTransport().equals("Refrigerated truck")) {
            transport = "Open truck";
        }
        if (run.getStorage().equals("Cold room")) {
            storage = "Warehouse";
        }
        int[] hours = run.getLegHours();          // {farm, transport, market}
        return new SampleRun(run.getProduce(), run.getQuantityKg(), transport, hours[1], storage, hours[2]);
    }

    /** A card with the setup's icons, name, final freshness and kg lost. */
    private VBox setupCard(String heading, SampleRun run) {
        Label headingLabel = new Label(heading);
        headingLabel.getStyleClass().add("card-title");
        StackPane truck = new StackPane(Icons.transport(run.getTransport()));
        StackPane store = new StackPane(Icons.storage(run.getStorage()));
        Label name = new Label(run.getLabel());
        name.getStyleClass().add("card-heading");
        name.setWrapText(true);
        HBox icons = new HBox(truck, store);
        icons.setAlignment(Pos.CENTER_LEFT);
        icons.getStyleClass().add("row");

        Label freshness = new Label(SampleRun.round1(run.getFinalFreshness()) + " % fresh");
        freshness.getStyleClass().add("card-value");
        freshness.setStyle("-fx-text-fill: " + SampleRun.colorOf(run.getFinalFreshness()) + ";");
        Label lost = new Label(SampleRun.round1(run.getKgLost()) + " kg lost of " + (int) run.getQuantityKg() + " kg");
        lost.getStyleClass().add("muted");

        VBox card = new VBox(headingLabel, icons, name, freshness, lost);
        card.getStyleClass().add("card");
        return card;
    }

    private XYChart.Series<Number, Number> freshnessSeries(SampleRun run) {
        XYChart.Series<Number, Number> series = new XYChart.Series<>();
        series.setName(run.getLabel());
        for (Condition c : run.getConditions()) {
            series.getData().add(new XYChart.Data<>(c.getHour(), c.getFreshness()));
        }
        return series;
    }

    private XYChart.Series<String, Number> barSeries(SampleRun run) {
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName(run.getLabel());
        double kgLost = SampleRun.round1(run.getKgLost());
        series.getData().add(new XYChart.Data<>("Still fresh", run.getQuantityKg() - kgLost));
        series.getData().add(new XYChart.Data<>("Lost", kgLost));
        return series;
    }

    public Parent getView() {
        return root;
    }
}
