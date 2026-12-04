package com.freshtrack.ui;

import com.freshtrack.simulation.SimulationEngine;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/** Form for choosing the batch, transport and storage before a run. */
public class SetupScreen {
    private final SimulationEngine engine;
    private final FreshTrackApp app;
    private final VBox root = new VBox();

    private final ComboBox<String> produceBox = new ComboBox<>();
    private final TextField quantityField = new TextField("500");
    private final TextField originField = new TextField("Techiman");
    private final ComboBox<String> transportBox = new ComboBox<>();
    private final Slider transportSlider = new Slider(1, 24, 6);
    private final ComboBox<String> storageBox = new ComboBox<>();
    private final Slider storageSlider = new Slider(1, 48, 12);

    private final StackPane produceIcon = new StackPane();
    private final StackPane transportIcon = new StackPane();
    private final StackPane storageIcon = new StackPane();

    private final Label errorLabel = new Label();

    public SetupScreen(SimulationEngine engine, FreshTrackApp app) {
        this.engine = engine;
        this.app = app;

        Label title = new Label("Plan a journey");
        title.getStyleClass().add("title");
        Label subtitle = new Label("Choose a batch, a truck and a store, then watch how fresh it stays.");
        subtitle.getStyleClass().add("muted");

        produceBox.getItems().addAll(engine.produceTypes());
        produceBox.getSelectionModel().selectFirst();
        transportBox.getItems().addAll(engine.transportTypes());
        transportBox.getSelectionModel().selectFirst();
        storageBox.getItems().addAll(engine.storageTypes());
        storageBox.getSelectionModel().selectFirst();

        produceBox.setOnAction(e -> updateIcons());
        transportBox.setOnAction(e -> updateIcons());
        storageBox.setOnAction(e -> updateIcons());
        updateIcons();

        quantityField.setTooltip(new Tooltip("How many kilograms are in the batch, e.g. 500"));
        originField.setTooltip(new Tooltip("Where the batch comes from, e.g. Techiman"));
        transportSlider.setTooltip(new Tooltip("Hours on the road"));
        storageSlider.setTooltip(new Tooltip("Hours waiting at the market before sale"));

        VBox batchCard = makeCard("Batch", produceIcon,
                field("Produce", produceBox),
                field("Quantity (kg)", quantityField),
                field("Origin", originField));
        VBox transportCard = makeCard("Transport", transportIcon,
                field("Truck", transportBox),
                sliderField("Hours on the road", transportSlider));
        VBox storageCard = makeCard("Storage", storageIcon,
                field("Store", storageBox),
                sliderField("Hours at the market", storageSlider));

        HBox cards = new HBox(batchCard, transportCard, storageCard);
        cards.getStyleClass().add("row");

        HBox.setHgrow(batchCard, Priority.ALWAYS);
        HBox.setHgrow(transportCard, Priority.ALWAYS);
        HBox.setHgrow(storageCard, Priority.ALWAYS);

        Button runButton = new Button("▶  Run simulation");
        runButton.getStyleClass().add("primary");
        runButton.setOnAction(e -> run());

        errorLabel.getStyleClass().add("error");

        HBox actions = new HBox(runButton, errorLabel);
        actions.setAlignment(Pos.CENTER_LEFT);
        actions.getStyleClass().add("row");

        root.getStyleClass().add("screen");
        root.getChildren().addAll(title, subtitle, cards, actions);
    }

    /** Reads the form, checks it, and starts the run. */
    private void run() {
        int quantity;
        try {
            quantity = Integer.parseInt(quantityField.getText().trim());
        } catch (NumberFormatException e) {
            errorLabel.setText("Quantity must be a whole number, e.g. 500.");
            return;
        }
        if (quantity <= 0 || quantity > 100000) {
            errorLabel.setText("Quantity must be between 1 and 100,000 kg.");
            return;
        }
        if (originField.getText().trim().isEmpty()) {
            errorLabel.setText("Please enter where the batch comes from.");
            return;
        }
        errorLabel.setText("");

        int transportHours = (int) Math.round(transportSlider.getValue());
        int storageHours = (int) Math.round(storageSlider.getValue());

        SampleRun run;
        try {
            run = new SampleRun(produceBox.getValue(), quantity,
                    transportBox.getValue(), transportHours,
                    storageBox.getValue(), storageHours);
        } catch (RuntimeException e) {
            errorLabel.setText("Could not run the simulation: " + e.getMessage());
            return;
        }
        app.startRun(run);
    }

    /** Swaps each icon box's content to match its drop-down. */
    private void updateIcons() {
        produceIcon.getChildren().setAll(Icons.produce(produceBox.getValue()));
        transportIcon.getChildren().setAll(Icons.transport(transportBox.getValue()));
        storageIcon.getChildren().setAll(Icons.storage(storageBox.getValue()));
    }

    /** A card with an icon and a heading at the top, then the given fields. */
    private VBox makeCard(String heading, StackPane icon, VBox... fields) {
        Label headingLabel = new Label(heading);
        headingLabel.getStyleClass().add("card-heading");
        HBox top = new HBox(icon, headingLabel);
        top.setAlignment(Pos.CENTER_LEFT);
        top.getStyleClass().add("row");

        VBox card = new VBox(top);
        card.getChildren().addAll(fields);
        card.getStyleClass().addAll("card", "form-card");
        return card;
    }

    /** A small label above an input. */
    private VBox field(String labelText, javafx.scene.control.Control input) {
        Label label = new Label(labelText);
        label.getStyleClass().add("field-label");
        input.setMaxWidth(Double.MAX_VALUE);
        return new VBox(label, input);
    }

    /** A label above a slider, with the current value shown live, e.g. "6 h". */
    private VBox sliderField(String labelText, Slider slider) {
        Label label = new Label(labelText);
        label.getStyleClass().add("field-label");
        Label valueLabel = new Label(Math.round(slider.getValue()) + " h");
        valueLabel.getStyleClass().add("slider-value");

        slider.valueProperty().addListener((property, oldValue, newValue) ->
                valueLabel.setText(Math.round(newValue.doubleValue()) + " h"));

        HBox top = new HBox(label, valueLabel);
        top.getStyleClass().add("row");
        return new VBox(top, slider);
    }

    public Parent getView() {
        return root;
    }
}
