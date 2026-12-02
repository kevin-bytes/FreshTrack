package com.freshtrack.ui;

import com.freshtrack.simulation.SimulationEngine;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/** Two runs of the same batch side by side, with kilograms saved and lost. */
public class ComparisonScreen {

    private final SimulationEngine engine;
    private final VBox root = new VBox();

    public ComparisonScreen(SimulationEngine engine) {
        this.engine = engine;
        root.getStyleClass().add("screen");
        root.getChildren().add(new Label("Comparison screen (placeholder)"));
    }

    public Parent getView() {
        return root;
    }
}
