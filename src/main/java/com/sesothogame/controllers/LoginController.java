package com.sesothogame.controllers;

import com.sesothogame.Main;
import com.sesothogame.models.User;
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

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Button loginButton;
    @FXML private Button signupButton;
    @FXML private Button guestButton;
    @FXML private Hyperlink forgotPasswordLink;
    @FXML private CheckBox rememberMeCheckbox;
    @FXML private Label errorLabel;
    @FXML private StackPane mainPane;
    @FXML private ProgressIndicator loadingIndicator;

    private DatabaseHandler dbHandler;
    private Stage primaryStage;

    @FXML
    public void initialize() {
        dbHandler = DatabaseHandler.getInstance();

        // Clear error message when user starts typing
        usernameField.textProperty().addListener((obs, oldVal, newVal) -> errorLabel.setText(""));
        passwordField.textProperty().addListener((obs, oldVal, newVal) -> errorLabel.setText(""));

        // Enter key support
        usernameField.setOnAction(e -> passwordField.requestFocus());
        passwordField.setOnAction(e -> handleLogin());
    }

    public void setPrimaryStage(Stage stage) {
        this.primaryStage = stage;
    }

    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        // Validate inputs
        if (username.isEmpty() || password.isEmpty()) {
            showError("Ka kopo, kenya mabitso a hau le phasewete");
            return;
        }

        showLoading(true);

        // Run in background thread to avoid UI freeze
        new Thread(() -> {
            try {
                Thread.sleep(300); // Small delay for visual feedback

                // Get user from database
                User user = dbHandler.getUserByUsername(username);

                if (user != null && user.validatePassword(password)) {
                    // Update last login
                    user.setLastLogin(java.time.LocalDateTime.now());

                    // Login successful
                    javafx.application.Platform.runLater(() -> {
                        showLoading(false);
                        loginSuccess(user, false);
                    });
                } else {
                    javafx.application.Platform.runLater(() -> {
                        showLoading(false);
                        showError("Mabitso kapa phasewete ha e nepahe");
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

    @FXML
    private void handleGuestLogin() {
        showLoading(true);

        new Thread(() -> {
            try {
                Thread.sleep(200);

                // Create guest user
                User guestUser = User.createGuestUser();

                // Show warning about guest account limitations
                javafx.application.Platform.runLater(() -> {
                    showLoading(false);

                    Alert alert = new Alert(Alert.AlertType.WARNING);
                    alert.setTitle("Tlhokomeliso ea Mosebeletsi");
                    alert.setHeaderText("Tlhokomeliso ka Progrese");
                    alert.setContentText("Progrese ea mosebeletsi e tla bolokoa feela ha u ntse u bapala.\n" +
                            "Ha u koala papali, progrese ea hau e tla lahleha.\n\n" +
                            "Ho boloka progrese ka ho fetisisa, ngolisa account.");
                    alert.showAndWait();

                    loginSuccess(guestUser, true);
                });

            } catch (Exception e) {
                e.printStackTrace();
                javafx.application.Platform.runLater(() -> {
                    showLoading(false);
                    showError("Ha ho kgonahala ho kena ka mosebeletsi");
                });
            }
        }).start();
    }

    @FXML
    private void handleSignup() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/sesothogame/views/signup.fxml"));
            Parent signupRoot = loader.load();

            // Get signup controller and pass database handler
            SignupController signupController = loader.getController();
            signupController.setDatabaseHandler(dbHandler);

            Scene signupScene = new Scene(signupRoot, 800, 600);

            // Try to load CSS
            try {
                signupScene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
            } catch (Exception e) {
                System.out.println("CSS not found for signup screen");
            }

            Stage signupStage = new Stage();
            signupStage.initStyle(StageStyle.UNDECORATED);
            signupStage.setScene(signupScene);
            signupStage.setTitle("Ngolisa - Sesotho Learning Game");
            signupStage.show();

            // Close login window
            ((Stage) mainPane.getScene().getWindow()).close();

        } catch (IOException e) {
            showError("Ha ho kgonahala ho bula signup screen");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleForgotPassword() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Lebitso la Phasewete le Lebaliloeng");
        alert.setHeaderText("Tlhokomeliso ea Phasewete");
        alert.setContentText("Ha ho phihlello ea phasewete hona joale. " +
                "Ka kopo buisana le mosebetsi ho ho fumana account ea hau.");
        alert.showAndWait();
    }

    private void loginSuccess(User user, boolean isGuest) {
        // Use the Main class to show the main screen
        String username = user.getDisplayName();
        Main.showMainScreen(isGuest, username);

        // Close login window
        Stage stage = (Stage) mainPane.getScene().getWindow();
        stage.close();
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
        errorLabel.setStyle("-fx-text-fill: #ff4444; -fx-font-weight: bold;");
    }

    private void showLoading(boolean show) {
        loadingIndicator.setVisible(show);
        loadingIndicator.setManaged(show);
        loginButton.setDisable(show);
        signupButton.setDisable(show);
        guestButton.setDisable(show);
        forgotPasswordLink.setDisable(show);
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