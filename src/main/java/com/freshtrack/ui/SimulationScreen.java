package com.freshtrack.ui;

import com.freshtrack.simulation.Condition;
import com.freshtrack.simulation.SimulationEngine;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.Slider;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/** Plays a journey hour by hour with a gauge, stat cards and a timeline. */
public class SimulationScreen {
    private static final double MILLIS_PER_HOUR = 400;

    private final SimulationEngine engine;
    private final FreshTrackApp app;
    private final VBox root = new VBox();

    private final Label runLabel = new Label();
    private final FreshnessGauge gauge = new FreshnessGauge();
    private final StatCard hourCard = new StatCard("Hour");
    private final StatCard stageCard = new StatCard("Stage");
    private final StatCard temperatureCard = new StatCard("Temperature");
    private final StatCard kgLostCard = new StatCard("Kg lost");
    private final StatCard statusCard = new StatCard("Status");
    private final StatCard produceCard = new StatCard("Batch");
    private final JourneyTimeline journey = new JourneyTimeline();
    private final ProgressBar progressBar = new ProgressBar(0);
    private final Button playButton = new Button("▶  Play");

    /** Calls nextHour() every MILLIS_PER_HOUR milliseconds while playing. */
    private final Timeline animation;

    private SampleRun run;
    private int hour;

    public SimulationScreen(SimulationEngine engine, FreshTrackApp app) {
        this.engine = engine;
        this.app = app;

        Label title = new Label("Live simulation");
        title.getStyleClass().add("title");
        runLabel.getStyleClass().add("muted");

        VBox gaugeCard = new VBox(gauge);
        gaugeCard.getStyleClass().add("card");
        gaugeCard.setAlignment(Pos.CENTER);

        GridPane stats = new GridPane();
        stats.getStyleClass().add("grid");
        stats.add(hourCard, 0, 0);
        stats.add(stageCard, 1, 0);
        stats.add(temperatureCard, 2, 0);
        stats.add(kgLostCard, 0, 1);
        stats.add(statusCard, 1, 1);
        stats.add(produceCard, 2, 1);
        HBox.setHgrow(stats, Priority.ALWAYS);

        HBox top = new HBox(gaugeCard, stats);
        top.getStyleClass().add("row");

        progressBar.setMaxWidth(Double.MAX_VALUE);
        Label journeyHeading = new Label("Journey");
        journeyHeading.getStyleClass().add("card-heading");
        VBox journeyCard = new VBox(journeyHeading, journey, progressBar);
        journeyCard.getStyleClass().add("card");

        Button pauseButton = new Button("❚❚  Pause");
        Button restartButton = new Button("↺  Restart");
        Button resultsButton = new Button("See results  →");
        playButton.getStyleClass().add("primary");
        resultsButton.getStyleClass().add("secondary");

        playButton.setOnAction(e -> play());
        pauseButton.setOnAction(e -> stop());
        restartButton.setOnAction(e -> restart());
        resultsButton.setOnAction(e -> app.showResults());

        Slider speedSlider = new Slider(0.5, 4, 1);
        Label speedLabel = new Label("Speed");
        speedLabel.getStyleClass().add("muted");

        animation = new Timeline(new KeyFrame(Duration.millis(MILLIS_PER_HOUR), e -> nextHour()));
        animation.setCycleCount(Animation.INDEFINITE);
        speedSlider.valueProperty().addListener((property, oldValue, newValue) ->
                animation.setRate(newValue.doubleValue()));

        HBox controls = new HBox(playButton, pauseButton, restartButton, speedLabel, speedSlider, resultsButton);
        controls.setAlignment(Pos.CENTER_LEFT);
        controls.getStyleClass().add("row");

        root.getStyleClass().add("screen");
        root.getChildren().addAll(title, runLabel, top, journeyCard, controls);

        loadRun(app.getCurrentRun());
    }

    /** Shows a new run, ready to play from hour 0. */
    public void loadRun(SampleRun newRun) {
        stop();
        run = newRun;
        runLabel.setText(run.getProduce() + ", " + (int) run.getQuantityKg() + " kg  |  "
                + run.getLabel() + "  |  " + run.getTotalHours() + " hours in total");
        produceCard.setValue(run.getProduce());
        produceCard.setNote((int) run.getQuantityKg() + " kg");
        journey.setLegs(run.getLegNames(), run.getLegHours());
        hour = 0;
        showHour(hour);
    }

    /** Starts (or continues) the animation. */
    public void play() {
        if (hour >= run.getTotalHours()) {
            hour = 0;
            showHour(hour);
        }
        animation.play();
        playButton.setDisable(true);
    }

    /** Pauses the animation. */
    public void stop() {
        if (animation != null) {
            animation.pause();
        }
        playButton.setDisable(false);
    }

    private void restart() {
        stop();
        hour = 0;
        showHour(hour);
        play();
    }

    /** Called by the animation every tick. */
    private void nextHour() {
        if (hour >= run.getTotalHours()) {
            stop();
            return;
        }
        hour++;
        showHour(hour);
    }

    /** Updates every widget to show the given hour. */
    private void showHour(int h) {
        Condition c = run.getCondition(h);
        double freshness = c.getFreshness();
        String color = SampleRun.colorOf(freshness);

        gauge.setValue(freshness);
        hourCard.setValue(h + " / " + run.getTotalHours());
        stageCard.setValue(run.getLegNames()[run.getLegAt(h)]);
        temperatureCard.setValue(SampleRun.round1(c.getTemperature()) + " °C");
        kgLostCard.setValue(SampleRun.round1(run.getKgLostAt(h)) + " kg");
        kgLostCard.setNote("of " + (int) run.getQuantityKg() + " kg");
        statusCard.setValue(SampleRun.statusOf(freshness));
        statusCard.setColor(color);
        journey.highlight(run.getLegAt(h));

        progressBar.setProgress((double) h / run.getTotalHours());
    }

    public Parent getView() {
        return root;
    }
}
