package com.freshtrack.ui;

import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

/** A dashboard card with a title, a big value and a small note. */
public class StatCard extends VBox {
    private final Label valueLabel = new Label("-");
    private final Label noteLabel = new Label("");

    public StatCard(String title) {
        Label titleLabel = new Label(title.toUpperCase());
        titleLabel.getStyleClass().add("card-title");
        valueLabel.getStyleClass().add("card-value");
        noteLabel.getStyleClass().add("muted");
        noteLabel.setWrapText(true);

        getStyleClass().addAll("card", "stat-card");
        getChildren().addAll(titleLabel, valueLabel, noteLabel);
    }

    /** Changes the big value, e.g. "42.5 kg". */
    public void setValue(String value) {
        valueLabel.setText(value);
    }

    /** Changes the small grey line under the value. */
    public void setNote(String note) {
        noteLabel.setText(note);
    }

    /** Colours the big value, e.g. with SampleRun.GREEN. */
    public void setColor(String hexColor) {
        valueLabel.setTextFill(Color.web(hexColor));
    }
}
