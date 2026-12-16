package de.lifestats.controller;

import de.lifestats.service.AuthException;
import de.lifestats.service.AuthService;
import de.lifestats.util.SceneSwitcher;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.sql.SQLException;

/** Screen where the user types in the 6-digit code from the email. */
public class VerifyController {
    @FXML private Label infoLabel;
    @FXML private TextField codeField;
    @FXML private Label messageLabel;

    private final AuthService authService = new AuthService();
    private String email;

    /** Called by the previous screen right after switching here. */
    public void setEmail(String email) {
        this.email = AuthService.normalize(email);
        infoLabel.setText("We sent a 6-digit code to\n" + this.email);
    }

    @FXML
    private void onVerify() {
        try {
            authService.verify(email, codeField.getText());
            LoginController login = SceneSwitcher.switchTo(codeField, "/fxml/Login.fxml");
            login.showVerified(email);
        } catch (AuthException e) {
            showError(e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            showError("Database error. Is MySQL running in XAMPP?");
        } catch (IOException e) {
            e.printStackTrace();
            showError("Could not open the next screen.");
        }
    }

    @FXML
    private void onResend() {
        try {
            authService.sendNewCode(email);
            codeField.clear();
            messageLabel.setStyle("-fx-text-fill: #2e7d32;");
            messageLabel.setText("New code sent.");
        } catch (AuthException e) {
            showError(e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            showError("Database error. Is MySQL running in XAMPP?");
        }
    }

    @FXML
    private void onBack() throws IOException {
        SceneSwitcher.switchTo(codeField, "/fxml/Login.fxml");
    }

    private void showError(String text) {
        messageLabel.setStyle("-fx-text-fill: #c62828;");
        messageLabel.setText(text);
    }
}
