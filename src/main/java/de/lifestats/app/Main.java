package de.lifestats.app;

import de.lifestats.dao.Database;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.Objects;

public class Main extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) throws Exception {
        try {
            Database.init();
        } catch (SQLException e) {
            // Most common cause: XAMPP's MySQL isn't running.
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("LifeStats");
            alert.setHeaderText("Could not connect to the database");
            alert.setContentText("Is MySQL running in XAMPP?\n\n" + e.getMessage());
            alert.showAndWait();
            Platform.exit();
            return;
        }

        Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("/fxml/Login.fxml")));
        Scene scene = new Scene(root);
        stage.setTitle("LifeStats");
        stage.setScene(scene);
        stage.show();

    }
}
