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
     * @return the controller of the new screen, so you can pass data to it
     */
    public static <T> T switchTo(Node anyNodeOnScreen, String fxmlPath) throws IOException {
        FXMLLoader loader = new FXMLLoader(Objects.requireNonNull(SceneSwitcher.class.getResource(fxmlPath)));
        Parent root = loader.load();
        Stage stage = (Stage) anyNodeOnScreen.getScene().getWindow();
        stage.getScene().setRoot(root);
        stage.sizeToScene();
        return loader.getController();
    }
}
