package com.freshtrack.ui;

import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.FillRule;
import javafx.scene.shape.SVGPath;

/**
 * Small drawn icons for produce, transport and storage. No image files are needed:
 * each icon is built from simple shapes (circles, ellipses) or an SVGPath, which is a
 * shape described by drawing commands such as "M2 10 L12 3" (Move to, Line to).
 *
 * Every method is static, so you call it on the class: Icons.produce("Tomato").
 * Each icon sits inside a round dark "badge" (the icon-badge style in styles.css).
 */
public class Icons {

    // Truck shape on a 24 x 24 grid: the box, the cab, then two wheels.
    private static final String TRUCK =
            "M1 5h13v11H1z M14 8h4.5L22 12v4h-8z "
            + "M3.5 18a2 2 0 1 0 4 0a2 2 0 1 0 -4 0z M15.5 18a2 2 0 1 0 4 0a2 2 0 1 0 -4 0z";

    // Building shape: a house outline with a door cut out of it (the door is a hole).
    private static final String BUILDING = "M2 10L12 3l10 7v11H2z M9 21v-6h6v6z";

    // Snowflake lines for the cold room and refrigerated truck.
    private static final String SNOWFLAKE =
            "M11 2h2v20h-2z M2 11h20v2H2z M4.2 5.6l1.4-1.4 14.2 14.2-1.4 1.4z M18.4 4.2l1.4 1.4L5.6 19.8l-1.4-1.4z";

    /** A drawing of the produce: tomato, yam, maize or mango. */
    public static Node produce(String name) {
        Group drawing = new Group();
        switch (name) {
            case "Tomato":
                drawing.getChildren().addAll(
                        circle(0, 2, 10, "#e5484d"),
                        ellipse(-3, -8, 4, 2, "#46a758"),
                        ellipse(3, -8, 4, 2, "#46a758"));
                break;
            case "Yam":
                Ellipse yam = ellipse(0, 0, 13, 7, "#8d6748");
                yam.setRotate(-25);
                drawing.getChildren().add(yam);
                break;
            case "Maize":
                drawing.getChildren().addAll(
                        ellipse(-5, 3, 3, 9, "#46a758"),
                        ellipse(5, 3, 3, 9, "#46a758"),
                        ellipse(0, 0, 5, 11, "#f5c542"));
                break;
            case "Mango":
                Ellipse mango = ellipse(0, 1, 11, 8, "#f59e0b");
                mango.setRotate(-30);
                drawing.getChildren().addAll(mango, ellipse(6, -8, 4, 2, "#46a758"));
                break;
            default:
                drawing.getChildren().add(circle(0, 0, 10, "#8b97a8"));
        }
        return badge(drawing);
    }

    /** A truck, orange for an open truck, blue with a snowflake for a refrigerated one. */
    public static Node transport(String name) {
        if (name.equals("Refrigerated truck")) {
            return badge(new Group(path(TRUCK, "#4da3ff"), smallSnowflake(5, 8)));
        }
        return badge(path(TRUCK, "#f5b942"));
    }

    /** A building, brown for a warehouse, blue with a snowflake for a cold room. */
    public static Node storage(String name) {
        if (name.equals("Cold room")) {
            return badge(new Group(path(BUILDING, "#4da3ff"), smallSnowflake(8, 11)));
        }
        return badge(path(BUILDING, "#c08552"));
    }

    // ------------------------------------------------------------- helpers

    /** Puts a drawing in the middle of a round dark badge. */
    private static StackPane badge(Node drawing) {
        StackPane badge = new StackPane(drawing);
        badge.getStyleClass().add("icon-badge");
        return badge;
    }

    private static SVGPath path(String content, String color) {
        SVGPath path = new SVGPath();
        path.setContent(content);
        path.setFill(Color.web(color));
        path.setFillRule(FillRule.EVEN_ODD);   // overlapping parts become holes (the door)
        return path;
    }

    /** A white snowflake, shrunk to 40 % and moved to (x, y). */
    private static SVGPath smallSnowflake(double x, double y) {
        SVGPath flake = path(SNOWFLAKE, "#ffffff");
        flake.setScaleX(0.4);
        flake.setScaleY(0.4);
        flake.setTranslateX(x - 12);
        flake.setTranslateY(y - 12);
        return flake;
    }

    private static Circle circle(double x, double y, double radius, String color) {
        return new Circle(x, y, radius, Color.web(color));
    }

    private static Ellipse ellipse(double x, double y, double radiusX, double radiusY, String color) {
        Ellipse e = new Ellipse(x, y, radiusX, radiusY);
        e.setFill(Color.web(color));
        return e;
    }
}
