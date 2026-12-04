package com.freshtrack.ui;

import javafx.application.Application;

/**
 * Run this class from IntelliJ, Eclipse or VS Code. Starting FreshTrackApp directly from an IDE
 * fails with "JavaFX runtime components are missing" because it extends Application;
 * this small launcher avoids that. From the command line, use ./mvnw javafx:run instead.
 */
public final class Launcher {

    private Launcher() {
    }

    public static void main(String[] args) {
        Application.launch(FreshTrackApp.class, args);
    }
}
