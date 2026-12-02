package com.freshtrack.ui;

import com.freshtrack.simulation.SimulationEngine;
import javafx.animation.FadeTransition;
import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * The main window of FreshTrack. Run it with:  ./mvnw javafx:run
 *
 * HOW THE WINDOW IS BUILT (a dark dashboard)
 *
 *   +-----------+--------------------------------------------------+
 *   | FreshTrack|                                                  |
 *   |           |                                                  |
 *   |  Setup    |      the screen that is showing now (center)     |
 *   |  Simulate |                                                  |
 *   |  Results  |                                                  |
 *   |  Compare  |                                                  |
 *   +-----------+--------------------------------------------------+
 *     sidebar (left)
 *
 * A BorderPane is a layout with five areas: top, bottom, left, right and center.
 * The sidebar goes on the left. To "switch screens" we put a different screen in the
 * center with layout.setCenter(...), and fade it in so the change looks smooth.
 *
 * The app also remembers the current run (the journey set up on the Setup screen),
 * so the Simulation, Results and Comparison screens all show the same journey.
 *
 * RULE: the ui package only talks to SimulationEngine (package simulation). It never
 * imports classes from com.freshtrack.model or com.freshtrack.data. A test checks this.
 *
 * Owner area: ui
 */
public class FreshTrackApp extends Application {

    private static final int WIDTH = 1200;
    private static final int HEIGHT = 780;

    /** The one object the UI uses to reach the simulation logic (connected in step 3). */
    private final SimulationEngine engine = new SimulationEngine();

    private BorderPane layout;

    private SetupScreen setupScreen;
    private SimulationScreen simulationScreen;
    private ResultsScreen resultsScreen;
    private ComparisonScreen comparisonScreen;

    // Sidebar buttons, kept as fields so we can mark the one that is active.
    private Button setupButton;
    private Button simulationButton;
    private Button resultsButton;
    private Button comparisonButton;

    /** The journey everyone is looking at. Starts with a default so no screen is empty. */
    private SampleRun currentRun = new SampleRun("Tomato", 500, "Open truck", 6, "Warehouse", 12);

    /**
     * JavaFX calls start() once, when the program begins.
     * The Stage is the window itself; the Scene is everything drawn inside it.
     */
    @Override
    public void start(Stage stage) {
        // 1. Create the screens. "this" gives each screen a reference to this app,
        //    so a screen can ask the app to switch screens.
        setupScreen = new SetupScreen(engine, this);
        simulationScreen = new SimulationScreen(engine, this);
        resultsScreen = new ResultsScreen(engine, this);
        comparisonScreen = new ComparisonScreen(engine, this);

        // 2. Sidebar on the left, Setup screen in the centre to begin with.
        layout = new BorderPane();
        layout.setLeft(buildSidebar());
        showSetup();

        // 3. Put it all in a Scene, attach the stylesheet, show the window.
        Scene scene = new Scene(layout, WIDTH, HEIGHT);
        scene.getStylesheets().add(
                FreshTrackApp.class.getResource("/com/freshtrack/ui/styles.css").toExternalForm());

        stage.setTitle("FreshTrack: cold-chain spoilage simulator");
        stage.setScene(scene);
        stage.setMinWidth(1000);
        stage.setMinHeight(700);
        stage.show();
    }

    /** Builds the sidebar: app name at the top, then one button per screen. */
    private VBox buildSidebar() {
        Label logo = new Label("FreshTrack");
        logo.getStyleClass().add("logo");
        Label tagline = new Label("Cold-chain simulator");
        tagline.getStyleClass().add("muted");

        setupButton = makeNavButton("1   Setup");
        simulationButton = makeNavButton("2   Simulation");
        resultsButton = makeNavButton("3   Results");
        comparisonButton = makeNavButton("4   Comparison");

        // setOnAction says what happens on a click. "e -> showSetup()" reads:
        // "when the click event e happens, call showSetup()". This short form is a lambda.
        setupButton.setOnAction(e -> showSetup());
        simulationButton.setOnAction(e -> showSimulation());
        resultsButton.setOnAction(e -> showResults());
        comparisonButton.setOnAction(e -> showComparison());

        // An empty Region that grows pushes the footer to the bottom of the sidebar.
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
        button.setMaxWidth(Double.MAX_VALUE);     // stretch to the full sidebar width
        return button;
    }

    // ------------------------------------------------------------------
    // Switching screens. Public, so screens can call them, e.g. app.showResults().
    // ------------------------------------------------------------------

    public void showSetup() {
        showScreen(setupScreen.getView(), setupButton);
    }

    public void showSimulation() {
        simulationScreen.stop();                  // pause any running animation first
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

    /** Called by the Setup screen's Run button: remember the run and play it. */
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

        // A FadeTransition changes opacity (see-through-ness) from 0 to 1 over 250 ms.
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

    // ------------------------------------------------------------------
    // Methods from the UML class diagram, filled in during step 3 when the
    // screens are connected to the real simulation.
    // ------------------------------------------------------------------

    public void runSimulation() {
        throw new UnsupportedOperationException("TODO: FreshTrackApp.runSimulation");
    }

    public void compareSetups() {
        throw new UnsupportedOperationException("TODO: FreshTrackApp.compareSetups");
    }

    public void exportResults() {
        throw new UnsupportedOperationException("TODO: FreshTrackApp.exportResults");
    }

    /** Used by ./mvnw javafx:run. From VS Code, run Launcher instead (see Launcher.java). */
    public static void main(String[] args) {
        launch(args);
    }
}
