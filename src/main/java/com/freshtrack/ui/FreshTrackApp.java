package com.freshtrack.ui;

import com.freshtrack.simulation.SimulationEngine;

import java.io.File;
import javafx.animation.FadeTransition;
import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;

/** The main window of FreshTrack. */
public class FreshTrackApp extends Application {
    private static final int WIDTH = 1200;
    private static final int HEIGHT = 780;

    /** The one object the UI uses to reach the simulation logic . */
    private final SimulationEngine engine = new SimulationEngine();

    private Stage stage;
    private BorderPane layout;

    private SetupScreen setupScreen;
    private SimulationScreen simulationScreen;
    private ResultsScreen resultsScreen;
    private ComparisonScreen comparisonScreen;

    private Button setupButton;
    private Button simulationButton;
    private Button resultsButton;
    private Button comparisonButton;

    /** The journey everyone is looking at. */
    private SampleRun currentRun = new SampleRun("Tomato", 500, "Open truck", 6, "Warehouse", 12);

    /** JavaFX calls start() once, when the program begins. */
    @Override
    public void start(Stage stage) {
        this.stage = stage;
        setupScreen = new SetupScreen(engine, this);
        simulationScreen = new SimulationScreen(engine, this);
        resultsScreen = new ResultsScreen(engine, this);
        comparisonScreen = new ComparisonScreen(engine, this);

        layout = new BorderPane();
        layout.setLeft(buildSidebar());
        showSetup();

        Scene scene = new Scene(layout, WIDTH, HEIGHT);
        scene.getStylesheets().add(
                FreshTrackApp.class.getResource("/com/freshtrack/ui/styles.css").toExternalForm());

        stage.setTitle("FreshTrack: cold-chain spoilage simulator");
        stage.setScene(scene);
        stage.setMinWidth(1000);
        stage.setMinHeight(700);
        stage.show();
    }

    /** Builds the sidebar. */
    private VBox buildSidebar() {
        Label logo = new Label("FreshTrack");
        logo.getStyleClass().add("logo");
        Label tagline = new Label("Cold-chain simulator");
        tagline.getStyleClass().add("muted");

        setupButton = makeNavButton("1   Setup");
        simulationButton = makeNavButton("2   Simulation");
        resultsButton = makeNavButton("3   Results");
        comparisonButton = makeNavButton("4   Comparison");

        setupButton.setOnAction(e -> showSetup());
        simulationButton.setOnAction(e -> showSimulation());
        resultsButton.setOnAction(e -> showResults());
        comparisonButton.setOnAction(e -> showComparison());

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        Label footer = new Label("Group 8 · Ashesi University");
        footer.getStyleClass().add("muted");

        VBox sidebar = new VBox(logo, tagline, setupButton, simulationButton,
                resultsButton, comparisonButton, spacer, footer);
        sidebar.getStyleClass().add("sidebar");
        return sidebar;
    }

    private Button makeNavButton(String text) {
        Button button = new Button(text);
        button.getStyleClass().add("nav-button");
        button.setMaxWidth(Double.MAX_VALUE);
        return button;
    }

    public void showSetup() {
        showScreen(setupScreen.getView(), setupButton);
    }

    public void showSimulation() {
        simulationScreen.stop();
        showScreen(simulationScreen.getView(), simulationButton);
    }

    public void showResults() {
        simulationScreen.stop();
        resultsScreen.showRun(currentRun);
        showScreen(resultsScreen.getView(), resultsButton);
    }

    public void showComparison() {
        simulationScreen.stop();
        comparisonScreen.showRun(currentRun);
        showScreen(comparisonScreen.getView(), comparisonButton);
    }

    /** Called by the Setup screen's Run button. */
    public void startRun(SampleRun run) {
        currentRun = run;
        simulationScreen.loadRun(run);
        showScreen(simulationScreen.getView(), simulationButton);
        simulationScreen.play();
    }

    public SampleRun getCurrentRun() {
        return currentRun;
    }

    /** Puts a screen in the centre, fades it in, and highlights its sidebar button. */
    private void showScreen(Parent view, Button activeButton) {
        layout.setCenter(view);

        FadeTransition fade = new FadeTransition(Duration.millis(250), view);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();

        Button[] all = {setupButton, simulationButton, resultsButton, comparisonButton};
        for (Button b : all) {
            b.getStyleClass().remove("nav-active");
        }
        activeButton.getStyleClass().add("nav-active");
    }

    /** Runs the current journey again on the Simulation screen. */
    public void runSimulation() {
        startRun(currentRun);
    }

    /** Shows the current journey next to the other setup. */
    public void compareSetups() {
        showComparison();
    }

    /** Asks where to save, then writes the hourly results of the current run as CSV. */
    public void exportResults() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Export results as CSV");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV files", "*.csv"));
        chooser.setInitialFileName(currentRun.getProduce().toLowerCase() + "-results.csv");
        File file = chooser.showSaveDialog(stage);
        if (file == null) {
            return; // user pressed Cancel
        }

        Alert alert;
        try {
            engine.exportResults(currentRun.getResults(), file.getPath());
            alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setHeaderText("Results saved");
            alert.setContentText("Saved to " + file.getPath());
        } catch (RuntimeException e) {
            alert = new Alert(Alert.AlertType.ERROR);
            alert.setHeaderText("Could not save the results");
            alert.setContentText(e.getMessage());
        }
        alert.setTitle("Export CSV");
        alert.getDialogPane().getStylesheets().add(
                FreshTrackApp.class.getResource("/com/freshtrack/ui/styles.css").toExternalForm());
        alert.showAndWait();
    }

    /** Used by ./mvnw javafx:run. */
    public static void main(String[] args) {
        launch(args);
    }
}
