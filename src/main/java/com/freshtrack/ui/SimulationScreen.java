package com.freshtrack.ui;

import com.freshtrack.simulation.SimulationEngine;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/** Freshness bar and temperature, updating hour by hour, with start, pause and speed controls. */
public class SimulationScreen {

    private final SimulationEngine engine;
    private final VBox root = new VBox();

    public SimulationScreen(SimulationEngine engine) {
        this.engine = engine;
        root.getStyleClass().add("screen");
        root.getChildren().add(new Label("Simulation screen (placeholder)"));
    }

    public Parent getView() {
        return root;
    }
}
