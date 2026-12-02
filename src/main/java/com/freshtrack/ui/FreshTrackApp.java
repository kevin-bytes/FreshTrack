package com.freshtrack.ui;

import com.freshtrack.simulation.SimulationEngine;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;

/**
 * JavaFX entry point. Run with: ./mvnw javafx:run
 *
 * The UI talks only to {@link SimulationEngine} (package simulation). It never imports
 * classes from com.freshtrack.model.* or com.freshtrack.data. A test enforces this.
 *
 * Owner area: ui
 */
public class FreshTrackApp extends Application {

    private final SimulationEngine engine = new SimulationEngine();

    @Override
    public void start(Stage stage) {
        TabPane tabs = new TabPane(
                new Tab("Setup", new SetupScreen(engine).getView()),
                new Tab("Simulation", new SimulationScreen(engine).getView()),
                new Tab("Comparison", new ComparisonScreen(engine).getView()),
                new Tab("Results", new ResultsScreen(engine).getView()));
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Scene scene = new Scene(tabs, 960, 640);
        scene.getStylesheets().add(
                FreshTrackApp.class.getResource("/com/freshtrack/ui/styles.css").toExternalForm());

        stage.setTitle("FreshTrack");
        stage.setScene(scene);
        stage.show();
    }

    public void runSimulation() {
        throw new UnsupportedOperationException("TODO: FreshTrackApp.runSimulation");
    }

    public void compareSetups() {
        throw new UnsupportedOperationException("TODO: FreshTrackApp.compareSetups");
    }

    public void exportResults() {
        throw new UnsupportedOperationException("TODO: FreshTrackApp.exportResults");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
