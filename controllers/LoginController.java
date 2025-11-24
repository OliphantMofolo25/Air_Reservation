package oop_2.maluti_airline.controllers;

import javafx.animation.*;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import javafx.util.Duration;

public class LoginController {

    // ---------- LOGIN COMPONENTS ----------
    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label errorLabel;

    // ---------- INTRO COMPONENTS ----------
    @FXML
    private ImageView image1;

    @FXML
    private ImageView image2;

    @FXML
    private Label label_1;

    @FXML
    private Label label_2;

    @FXML
    private Label label_3;

    // To control animation lifecycle
    private SequentialTransition introSequence;

    // ---------- LOGIN HANDLER ----------
    @FXML
    private void handleLogin() {
        String username = usernameField.getText();
        String password = passwordField.getText();

        // Smoothly fade out the images if they're visible
        if (introSequence != null) {
            introSequence.stop();
            fadeOut(image1, 1.5).play();
            fadeOut(image2, 1.5).play();
            // Leave labels visible
        }

        // Simple login simulation
        if ("admin".equals(username) && "12345".equals(password)) {
            errorLabel.setText("Login successful! Welcome aboard ✈️");
            errorLabel.setStyle("-fx-text-fill: green;");

            // Launch main application after successful login
            launchMainApplication();

        } else {
            errorLabel.setText("Invalid username or password.");
            errorLabel.setStyle("-fx-text-fill: red;");
        }
    }

    // ---------- LAUNCH MAIN APPLICATION ----------
    private void launchMainApplication() {
        try {
            // Close the login window
            Stage currentStage = (Stage) usernameField.getScene().getWindow();
            currentStage.close();

            // Load your existing Main.fxml
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/oop_2/maluti_airline/fxml/Main.fxml")
            );
            Parent root = loader.load();

            // Create new stage for main application
            Stage mainStage = new Stage();
            mainStage.setTitle("Maluti Airline - Booking Flight Application");
            Scene scene = new Scene(root, 1280, 720);
            mainStage.setScene(scene);
            mainStage.setMaximized(true); // Your original setting
            mainStage.show();

        } catch (Exception e) {
            e.printStackTrace();
            errorLabel.setText("Error launching application: " + e.getMessage());
            errorLabel.setStyle("-fx-text-fill: red;");
        }
    }

    // ---------- INTRO ANIMATION ----------
    @FXML
    public void initialize() {
        // Start all invisible
        image1.setOpacity(0);
        image2.setOpacity(0);
        label_1.setOpacity(0);
        label_2.setOpacity(0);
        label_3.setOpacity(0);

        // --- Image 1 ---
        FadeTransition fadeInImage1 = fadeIn(image1, 2);
        PauseTransition pauseImage1 = new PauseTransition(Duration.seconds(1.5));
        FadeTransition fadeOutImage1 = fadeOut(image1, 1.5);

        // --- Image 2 ---
        FadeTransition fadeInImage2 = fadeIn(image2, 2);
        PauseTransition pauseImage2 = new PauseTransition(Duration.seconds(1.5));
        FadeTransition fadeOutImage2 = fadeOut(image2, 1.5);

        // --- Labels ---
        FadeTransition fadeInLabel1 = fadeIn(label_1, 1.5);
        FadeTransition fadeInLabel2 = fadeIn(label_2, 1.5);
        FadeTransition fadeInLabel3 = fadeIn(label_3, 1.5);

        ParallelTransition fadeInAllLabels = new ParallelTransition(
                fadeInLabel1, fadeInLabel2, fadeInLabel3
        );

        PauseTransition pauseLabels = new PauseTransition(Duration.seconds(2));
        ParallelTransition fadeOutAllLabels = new ParallelTransition(
                fadeOut(label_1, 2),
                fadeOut(label_2, 2),
                fadeOut(label_3, 2)
        );

        // --- Full Animation Sequence ---
        introSequence = new SequentialTransition(
                fadeInImage1,
                pauseImage1,
                fadeOutImage1,
                fadeInImage2,
                pauseImage2,
                fadeOutImage2,
                fadeInAllLabels,
                pauseLabels,
                fadeOutAllLabels
        );

        introSequence.setCycleCount(Animation.INDEFINITE); // loop forever
        introSequence.play();
    }

    // ---------- ANIMATION HELPERS ----------
    private FadeTransition fadeIn(javafx.scene.Node node, double durationSec) {
        FadeTransition fade = new FadeTransition(Duration.seconds(durationSec), node);
        fade.setFromValue(0);
        fade.setToValue(1);
        return fade;
    }

    private FadeTransition fadeOut(javafx.scene.Node node, double durationSec) {
        FadeTransition fade = new FadeTransition(Duration.seconds(durationSec), node);
        fade.setFromValue(1);
        fade.setToValue(0);
        return fade;
    }
}