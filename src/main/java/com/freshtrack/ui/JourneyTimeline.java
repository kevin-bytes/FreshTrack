package com.freshtrack.ui;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

/**
 * The journey drawn as steps from left to right:
 *
 *   [Farm] -> [Warehouse 2 h] -> [Open truck 6 h] -> [Warehouse 12 h] -> [Market]
 *
 * Steps already finished are dark green, the current step is bright green,
 * and steps still to come are grey. The colours come from styles.css.
 */
public class JourneyTimeline extends HBox {

    /** One box per leg, in order, so we can colour them later. */
    private final List<VBox> legSteps = new ArrayList<>();

    public JourneyTimeline() {
        getStyleClass().add("timeline");
        setAlignment(Pos.CENTER_LEFT);
    }

    /** Draws the steps for a journey. Call again to draw a different journey. */
    public void setLegs(String[] names, int[] hours) {
        getChildren().clear();
        legSteps.clear();

        getChildren().add(makeStep("Farm", "start"));
        for (int i = 0; i < names.length; i++) {
            getChildren().add(makeArrow());
            VBox step = makeStep(names[i], hours[i] + " h");
            legSteps.add(step);
            getChildren().add(step);
        }
        getChildren().add(makeArrow());
        getChildren().add(makeStep("Market", "end"));
    }

    /** Colours the steps: legs before currentLeg are done, currentLeg is active. */
    public void highlight(int currentLeg) {
        for (int i = 0; i < legSteps.size(); i++) {
            VBox step = legSteps.get(i);
            step.getStyleClass().removeAll("step-done", "step-active");
            if (i < currentLeg) {
                step.getStyleClass().add("step-done");
            } else if (i == currentLeg) {
                step.getStyleClass().add("step-active");
            }
        }
    }

    private VBox makeStep(String name, String detail) {
        Label nameLabel = new Label(name);
        nameLabel.getStyleClass().add("step-name");
        Label detailLabel = new Label(detail);
        detailLabel.getStyleClass().add("step-detail");
        VBox step = new VBox(nameLabel, detailLabel);
        step.getStyleClass().add("step");
        step.setAlignment(Pos.CENTER);
        return step;
    }

    private Label makeArrow() {
        Label arrow = new Label("→");        // the -> arrow character
        arrow.getStyleClass().add("step-arrow");
        return arrow;
    }
}
