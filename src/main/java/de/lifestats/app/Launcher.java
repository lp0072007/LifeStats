package de.lifestats.app;

/**
 * Start the app from here (green Run button next to main).
 *
 * Main extends javafx.application.Application. If you start that class directly
 * without a module-info.java, the JDK refuses with
 * "JavaFX runtime components are missing". A plain class that isn't an
 * Application gets around that check, and JavaFX loads normally from the classpath.
 */
public class Launcher {
    public static void main(String[] args) {
        Main.main(args);
    }
}
