package com.freshtrack.ui;

import com.freshtrack.simulation.SimulationEngine;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/** Table of hourly conditions with a CSV export button. */
public class ResultsScreen {

    private final SimulationEngine engine;
    private final VBox root = new VBox();

    public ResultsScreen(SimulationEngine engine) {
        this.engine = engine;
        root.getStyleClass().add("screen");
        root.getChildren().add(new Label("Results screen (placeholder)"));
    }

    public Parent getView() {
        return root;
    }
}
