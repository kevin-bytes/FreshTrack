package com.freshtrack.ui;

import com.freshtrack.simulation.SimulationEngine;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/** Choose produce, quantity, transport, storage and journey length. */
public class SetupScreen {

    private final SimulationEngine engine;
    private final VBox root = new VBox();

    public SetupScreen(SimulationEngine engine) {
        this.engine = engine;
        root.getStyleClass().add("screen");
        root.getChildren().add(new Label("Setup screen (placeholder)"));
    }

    public Parent getView() {
        return root;
    }
}
