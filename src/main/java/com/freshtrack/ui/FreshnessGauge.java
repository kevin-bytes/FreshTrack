package com.freshtrack.ui;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.StrokeLineCap;

/** A round gauge that shows freshness from 0 to 100, like a speedometer. */
public class FreshnessGauge extends StackPane {
    private static final double RADIUS = 80;
    private static final double THICKNESS = 14;
    private static final double START_ANGLE = 225;
    private static final double FULL_SWEEP = -270;

    private final Arc track = new Arc();
    private final Arc bar = new Arc();
    private final Label valueLabel = new Label();

    public FreshnessGauge() {
        double centre = RADIUS + THICKNESS;

        setUpArc(track, centre);
        track.setLength(FULL_SWEEP);
        track.setStroke(Color.web("#263041"));

        setUpArc(bar, centre);

        Pane canvas = new Pane(track, bar);
        double size = 2 * centre;
        canvas.setMinSize(size, size);
        canvas.setMaxSize(size, size);

        valueLabel.getStyleClass().add("gauge-value");
        Label caption = new Label("freshness");
        caption.getStyleClass().add("muted");
        VBox text = new VBox(valueLabel, caption);
        text.setAlignment(Pos.CENTER);

        getChildren().addAll(canvas, text);
        setValue(100);
    }

    /** Shared settings for both arcs. */
    private void setUpArc(Arc arc, double centre) {
        arc.setCenterX(centre);
        arc.setCenterY(centre);
        arc.setRadiusX(RADIUS);
        arc.setRadiusY(RADIUS);
        arc.setStartAngle(START_ANGLE);
        arc.setType(ArcType.OPEN);
        arc.setFill(Color.TRANSPARENT);
        arc.setStrokeWidth(THICKNESS);
        arc.setStrokeLineCap(StrokeLineCap.ROUND);
    }

    /** Moves the gauge to a new freshness value (0 to 100) and picks its colour. */
    public void setValue(double freshness) {
        bar.setLength(FULL_SWEEP * freshness / 100.0);
        Color color = Color.web(SampleRun.colorOf(freshness));
        bar.setStroke(color);
        valueLabel.setTextFill(color);
        valueLabel.setText(SampleRun.round1(freshness) + " %");
    }
}
