package de.lifestats.controller;

import de.lifestats.util.SceneSwitcher;
import de.lifestats.util.Session;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

import java.io.IOException;

/** First screen after login. Later this shows the user's own stats. */
public class HomeController {
    @FXML private Label welcomeLabel;

    @FXML
    private void initialize() {
        welcomeLabel.setText("Logged in as " + Session.getCurrentUser().email());
    }

    @FXML
    private void onLogout() throws IOException {
        Session.logout();
        SceneSwitcher.switchTo(welcomeLabel, "/fxml/Login.fxml");
    }
}
