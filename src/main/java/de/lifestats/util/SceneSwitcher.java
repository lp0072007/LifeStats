package de.lifestats.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

/** Swaps the content of the current window to another FXML file. */
public final class SceneSwitcher {
    private SceneSwitcher() {
    }

    /**
     * @param anyNodeOnScreen any control of the current screen (e.g. a button), used to find the window
     * @param fxmlPath        e.g. "/fxml/Home.fxml"
     */
    public static void switchTo(Node anyNodeOnScreen, String fxmlPath) throws IOException {
        Parent root = FXMLLoader.load(Objects.requireNonNull(SceneSwitcher.class.getResource(fxmlPath)));
        Stage stage = (Stage) anyNodeOnScreen.getScene().getWindow();
        stage.getScene().setRoot(root);
        stage.sizeToScene();
    }
}
