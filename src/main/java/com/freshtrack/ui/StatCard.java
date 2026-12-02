package com.freshtrack.ui;

import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

/**
 * A small dashboard card with a title and one big value, for example:
 *
 *   +----------------+
 *   | KG LOST        |
 *   | 42.5 kg        |
 *   | of 500 kg      |
 *   +----------------+
 *
 * StatCard EXTENDS VBox (a vertical box), so it can be placed in any layout.
 */
public class StatCard extends VBox {

    private final Label valueLabel = new Label("-");
    private final Label noteLabel = new Label("");

    public StatCard(String title) {
        Label titleLabel = new Label(title.toUpperCase());
        titleLabel.getStyleClass().add("card-title");
        valueLabel.getStyleClass().add("card-value");
        noteLabel.getStyleClass().add("muted");
        noteLabel.setWrapText(true);              // long notes go onto a second line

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
