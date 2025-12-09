package com.sesothogame.controllers;

import com.sesothogame.utils.DatabaseHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import java.io.IOException;

public class SignupController {

    @FXML private TextField usernameField;
    @FXML private TextField emailField;
    @FXML private TextField displayNameField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Button signupButton;
    @FXML private Button backButton;
    @FXML private Label errorLabel;
    @FXML private StackPane mainPane;
    @FXML private ProgressIndicator loadingIndicator;
    @FXML private CheckBox termsCheckbox;

    private DatabaseHandler dbHandler;

    @FXML
    public void initialize() {
        // Clear error message when user starts typing
        usernameField.textProperty().addListener((obs, oldVal, newVal) -> errorLabel.setText(""));
        emailField.textProperty().addListener((obs, oldVal, newVal) -> errorLabel.setText(""));
        passwordField.textProperty().addListener((obs, oldVal, newVal) -> errorLabel.setText(""));
        confirmPasswordField.textProperty().addListener((obs, oldVal, newVal) -> errorLabel.setText(""));

        // Enter key support
        usernameField.setOnAction(e -> emailField.requestFocus());
        emailField.setOnAction(e -> displayNameField.requestFocus());
        displayNameField.setOnAction(e -> passwordField.requestFocus());
        passwordField.setOnAction(e -> confirmPasswordField.requestFocus());
        confirmPasswordField.setOnAction(e -> handleSignup());
    }

    public void setDatabaseHandler(DatabaseHandler dbHandler) {
        this.dbHandler = dbHandler;
    }

    @FXML
    private void handleSignup() {
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String displayName = displayNameField.getText().trim();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        // Validate inputs
        if (username.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            showError("Ka kopo, tlatsa litšobotsi tsohle");
            return;
        }

        if (username.length() < 3) {
            showError("Mabitso a tlameha ho ba a sa fokeng ho lisekoere tse 3");
            return;
        }

        if (!isValidEmail(email)) {
            showError("Email e fosahetseng");
            return;
        }

        if (password.length() < 6) {
            showError("Phasewete e tlameha ho ba e sa fokeng ho lisekoere tse 6");
            return;
        }

        if (!password.equals(confirmPassword)) {
            showError("Liphasewete ha li ts'oane");
            return;
        }

        if (!termsCheckbox.isSelected()) {
            showError("Ka kopo dumella lipehelo");
            return;
        }

        showLoading(true);

        new Thread(() -> {
            try {
                Thread.sleep(300);

                // Check if username exists
                if (dbHandler.usernameExists(username)) {
                    javafx.application.Platform.runLater(() -> {
                        showLoading(false);
                        showError("Mabitso ao a se a ntse a le teng");
                    });
                    return;
                }

                // Check if email exists
                if (dbHandler.emailExists(email)) {
                    javafx.application.Platform.runLater(() -> {
                        showLoading(false);
                        showError("Email eo e se e ntse e le teng");
                    });
                    return;
                }

                // Create user
                boolean success = dbHandler.createUser(username, email, password,
                        displayName.isEmpty() ? username : displayName);

                if (success) {
                    javafx.application.Platform.runLater(() -> {
                        showLoading(false);
                        showSuccess("Ak'haonto e thehiloe ka katleho!");

                        // Go back to login after delay
                        new java.util.Timer().schedule(
                                new java.util.TimerTask() {
                                    @Override
                                    public void run() {
                                        javafx.application.Platform.runLater(() -> goBackToLogin());
                                    }
                                },
                                2000
                        );
                    });
                } else {
                    javafx.application.Platform.runLater(() -> {
                        showLoading(false);
                        showError("Ha ho kgonahala ho theha ak'haonto");
                    });
                }

            } catch (Exception e) {
                e.printStackTrace();
                javafx.application.Platform.runLater(() -> {
                    showLoading(false);
                    showError("Bothata bo hlahile: " + e.getMessage());
                });
            }
        }).start();
    }

    private boolean isValidEmail(String email) {
        return email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }

    @FXML
    private void handleBack() {
        goBackToLogin();
    }

    private void goBackToLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/sesothogame/views/login.fxml"));
            Parent loginRoot = loader.load();

            Scene loginScene = new Scene(loginRoot);
            loginScene.getStylesheets().add(getClass().getResource("/com/sesothogame/css/login.css").toExternalForm());

            Stage stage = (Stage) mainPane.getScene().getWindow();
            stage.setScene(loginScene);
            stage.centerOnScreen();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setStyle("-fx-text-fill: #ff4444; -fx-font-weight: bold;");
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    private void showSuccess(String message) {
        errorLabel.setText(message);
        errorLabel.setStyle("-fx-text-fill: #2ecc71; -fx-font-weight: bold;");
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    private void showLoading(boolean show) {
        loadingIndicator.setVisible(show);
        loadingIndicator.setManaged(show);
        signupButton.setDisable(show);
        backButton.setDisable(show);
    }

    @FXML
    private void closeApplication() {
        Stage stage = (Stage) mainPane.getScene().getWindow();
        stage.close();
    }

    @FXML
    private void minimizeWindow() {
        Stage stage = (Stage) mainPane.getScene().getWindow();
        stage.setIconified(true);
    }
}