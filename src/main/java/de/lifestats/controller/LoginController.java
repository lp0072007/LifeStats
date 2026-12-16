package de.lifestats.controller;

import de.lifestats.model.User;
import de.lifestats.service.AuthException;
import de.lifestats.service.AuthService;
import de.lifestats.service.NotVerifiedException;
import de.lifestats.util.SceneSwitcher;
import de.lifestats.util.Session;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.sql.SQLException;

/**
 * One screen for both login and register.
 * registerMode decides which one the main button does; the switch button toggles it.
 */
public class LoginController {
    @FXML private Label titleLabel;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label hintLabel;
    @FXML private Label messageLabel;
    @FXML private Button submitButton;
    @FXML private Button switchButton;

    private final AuthService authService = new AuthService();
    private boolean registerMode = false;

    @FXML
    private void initialize() {
        updateMode();
    }

    @FXML
    private void onSwitch() {
        registerMode = !registerMode;
        updateMode();
    }

    @FXML
    private void onSubmit() {
        String email = emailField.getText();
        String password = passwordField.getText();
        try {
            if (registerMode) {
                authService.register(email, password);
                // Account created and code sent: go to the verify screen
                openVerifyScreen(email);
            } else {
                User user = authService.login(email, password);
                Session.login(user);
                SceneSwitcher.switchTo(submitButton, "/fxml/Home.fxml");
            }
        } catch (NotVerifiedException e) {
            // Right password but email not verified yet: send a fresh code
            try {
                authService.sendNewCode(email);
                openVerifyScreen(email);
            } catch (AuthException | SQLException | IOException ex) {
                showError(ex.getMessage());
            }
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

    private void openVerifyScreen(String email) throws IOException {
        VerifyController verify = SceneSwitcher.switchTo(submitButton, "/fxml/Verify.fxml");
        verify.setEmail(email);
    }

    /** Called by the verify screen after a successful verification. */
    public void showVerified(String email) {
        emailField.setText(email);
        showSuccess("Email verified. You can log in now.");
        passwordField.requestFocus();
    }

    private void updateMode() {
        titleLabel.setText(registerMode ? "Register" : "Login");
        submitButton.setText(registerMode ? "Create account" : "Login");
        // The switch button always offers the other mode
        switchButton.setText(registerMode ? "Login" : "Register");
        hintLabel.setVisible(registerMode);
        hintLabel.setManaged(registerMode);
        passwordField.clear();
        messageLabel.setText("");
    }

    private void showError(String text) {
        messageLabel.setStyle("-fx-text-fill: #c62828;");
        messageLabel.setText(text);
    }

    private void showSuccess(String text) {
        messageLabel.setStyle("-fx-text-fill: #2e7d32;");
        messageLabel.setText(text);
    }
}
