package com.sesothogame;

import com.sesothogame.controllers.MainController;
import com.sesothogame.controllers.LoginController;
import javafx.animation.*;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.*;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.*;
import javafx.scene.shape.*;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Main extends Application {
    private static final Random random = new Random();
    private static List<Animation> animations = new ArrayList<>();
    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws Exception {
        primaryStage = stage;

        // Start with login screen
        showLoginScreen();

        // Start background animations (they'll be stopped when switching scenes)
        startAnimations();
    }

    public static void showLoginScreen() {
        try {
            // Load login screen
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("/com/sesothogame/views/login.fxml"));
            Parent loginRoot = loader.load();

            // Get login controller and set primary stage
            LoginController loginController = loader.getController();
            loginController.setPrimaryStage(primaryStage);

            // Create scene with login screen
            Scene loginScene = new Scene(loginRoot, 800, 600);
            loginScene.getStylesheets().add(Main.class.getResource("/css/styles.css").toExternalForm());

            // Configure stage
            primaryStage.setTitle("Sesotho Learning Game - Login");
            primaryStage.setScene(loginScene);

            // Set application icon
            try {
                primaryStage.getIcons().add(new javafx.scene.image.Image(
                        Main.class.getResourceAsStream("/com/sesothogame/images/logo.png")
                ));
            } catch (Exception e) {
                System.out.println("Icon not found, using default.");
            }

            primaryStage.show();

        } catch (Exception e) {
            e.printStackTrace();
            // Fallback to main screen if login fails
            showMainScreen(true, null); // Guest mode
        }
    }

    public static void showMainScreen(boolean isGuest, String username) {
        try {
            // Stop any existing animations
            stopAnimations();

            // Load main FXML file
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("/com/sesothogame/views/MainView.fxml"));
            Parent root = loader.load();

            // Get controller and pass stage
            MainController controller = loader.getController();
            controller.setStage(primaryStage);
            controller.setGuestMode(isGuest);
            if (username != null) {
                controller.setUsername(username);
            }

            // Create main container with animated background
            StackPane mainContainer = new StackPane();

            // 1. Add animated background (bottom layer)
            Pane backgroundLayer = createAnimatedBackground();
            mainContainer.getChildren().add(backgroundLayer);

            // 2. Add your FXML content (top layer)
            mainContainer.getChildren().add(root);

            // Create a ScrollPane that wraps everything
            ScrollPane scrollPane = new ScrollPane(mainContainer);
            scrollPane.setFitToWidth(true);
            scrollPane.setFitToHeight(true);
            scrollPane.setPannable(true); // Enable scrolling with mouse drag
            scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
            scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
            scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

            // Create scene
            Scene scene = new Scene(scrollPane, 1300, 700);

            // Load your CSS file
            scene.getStylesheets().add(Main.class.getResource("/css/styles.css").toExternalForm());

            // Configure stage
            primaryStage.setTitle("Sesotho Learning Game" +
                    (username != null ? " - Welcome, " + username : " - Guest Mode"));
            primaryStage.setScene(scene);
            primaryStage.show();

            // Start animations
            startAnimations();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static Pane createAnimatedBackground() {
        Pane bgPane = new Pane();
        bgPane.setPickOnBounds(false); // This allows mouse events to pass through to UI

        // Make background larger to accommodate scrolling
        int backgroundWidth = 2000;  // Wider than screen
        int backgroundHeight = 2000; // Taller than screen

        // Create gradient background
        Rectangle gradientBg = new Rectangle(backgroundWidth, backgroundHeight);
        gradientBg.setFill(createBeautifulGradient());
        bgPane.getChildren().add(gradientBg);

        // Add floating shapes
        addFloatingShapes(bgPane);

        // Add particle effects
        addParticles(bgPane);

        // Add some decorative elements
        addDecorativeElements(bgPane);

        return bgPane;
    }

    private static LinearGradient createBeautifulGradient() {
        return new LinearGradient(
                0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#0c2461")),
                new Stop(0.3, Color.web("#1e3799")),
                new Stop(0.6, Color.web("#4a69bd")),
                new Stop(1.0, Color.web("#6a89cc"))
        );
    }

    private static void addFloatingShapes(Pane pane) {
        // Create floating geometric shapes
        for (int i = 0; i < 25; i++) {
            Shape shape = createFloatingShape();
            shape.setFill(Color.TRANSPARENT);
            shape.setStroke(createPastelColor());
            shape.setStrokeWidth(1.5);
            shape.setOpacity(0.4);

            // Position randomly but spread out over larger area for scrolling
            double x = random.nextDouble() * 1800;
            double y = random.nextDouble() * 1200;
            shape.setTranslateX(x);
            shape.setTranslateY(y);

            // Make shapes non-interactive
            shape.setMouseTransparent(true);

            // Add animations
            addShapeAnimations(shape);

            pane.getChildren().add(shape);
        }
    }

    private static Shape createFloatingShape() {
        int type = random.nextInt(6);
        double size = 30 + random.nextDouble() * 70;

        switch (type) {
            case 0: // Circle
                return new Circle(size);
            case 1: // Rectangle
                return new Rectangle(size, size);
            case 2: // Triangle
                Polygon triangle = new Polygon();
                triangle.getPoints().addAll(
                        0.0, -size,
                        size * 0.866, size * 0.5,
                        -size * 0.866, size * 0.5
                );
                return triangle;
            case 3: // Star
                return createStar(size / 2);
            case 4: // Hexagon
                Polygon hexagon = new Polygon();
                for (int i = 0; i < 6; i++) {
                    double angle = (i * 60) * Math.PI / 180;
                    hexagon.getPoints().addAll(
                            Math.cos(angle) * size,
                            Math.sin(angle) * size
                    );
                }
                return hexagon;

            default:
                return new Circle(40);
        }
    }

    private static Polygon createStar(double radius) {
        Polygon star = new Polygon();
        for (int i = 0; i < 10; i++) {
            double angle = (i * 36) * Math.PI / 180;
            double r = (i % 2 == 0) ? radius : radius * 0.4;
            star.getPoints().addAll(
                    Math.cos(angle) * r,
                    Math.sin(angle) * r
            );
        }
        return star;
    }

    private static Color createPastelColor() {
        Color[] colors = {
                Color.rgb(173, 216, 230, 0.4), // Light blue
                Color.rgb(221, 160, 221, 0.4), // Plum
                Color.rgb(152, 251, 152, 0.4), // Pale green
                Color.rgb(255, 228, 196, 0.4), // Bisque
                Color.rgb(176, 224, 230, 0.4), // Powder blue
                Color.rgb(255, 182, 193, 0.4)  // Light pink
        };
        return colors[random.nextInt(colors.length)];
    }

    private static void addShapeAnimations(Shape shape) {
        // Slow rotation
        RotateTransition rotate = new RotateTransition(Duration.seconds(60 + random.nextDouble() * 120), shape);
        rotate.setByAngle(360);
        rotate.setCycleCount(Animation.INDEFINITE);
        rotate.setInterpolator(Interpolator.LINEAR);

        // Floating movement
        TranslateTransition floatAnim = new TranslateTransition(
                Duration.seconds(20 + random.nextDouble() * 40), shape);
        floatAnim.setByX(random.nextDouble() * 200 - 100);
        floatAnim.setByY(random.nextDouble() * 200 - 100);
        floatAnim.setCycleCount(Animation.INDEFINITE);
        floatAnim.setAutoReverse(true);

        // Gentle pulsing
        FadeTransition pulse = new FadeTransition(Duration.seconds(5 + random.nextDouble() * 10), shape);
        pulse.setFromValue(0.3);
        pulse.setToValue(0.7);
        pulse.setCycleCount(Animation.INDEFINITE);
        pulse.setAutoReverse(true);

        animations.add(rotate);
        animations.add(floatAnim);
        animations.add(pulse);
    }

    private static void addParticles(Pane pane) {
        // Add twinkling stars
        for (int i = 0; i < 150; i++) {
            Circle star = new Circle(0.5 + random.nextDouble() * 2);
            star.setFill(Color.WHITE);
            star.setOpacity(0.1 + random.nextDouble() * 0.9);

            // Spread stars over larger area for scrolling
            star.setTranslateX(random.nextDouble() * 2000);
            star.setTranslateY(random.nextDouble() * 1200);
            star.setMouseTransparent(true);

            // Twinkling effect
            FadeTransition twinkle = new FadeTransition(Duration.seconds(1 + random.nextDouble() * 4), star);
            twinkle.setFromValue(star.getOpacity() * 0.3);
            twinkle.setToValue(star.getOpacity());
            twinkle.setCycleCount(Animation.INDEFINITE);
            twinkle.setAutoReverse(true);

            animations.add(twinkle);
            pane.getChildren().add(star);
        }

        // Add falling particles
        Timeline particleEmitter = new Timeline(
                new KeyFrame(Duration.seconds(0.3), event -> {
                    Circle particle = new Circle(1 + random.nextDouble() * 3);
                    particle.setFill(createParticleColor());
                    particle.setEffect(new Glow(0.7));

                    // Start particles from top of larger area
                    particle.setTranslateX(random.nextDouble() * 2000);
                    particle.setTranslateY(-10);
                    particle.setMouseTransparent(true);

                    // Falling animation over larger distance
                    TranslateTransition fall = new TranslateTransition(
                            Duration.seconds(4 + random.nextDouble() * 6), particle);
                    fall.setByX(random.nextDouble() * 100 - 50);
                    fall.setByY(1400);

                    // Fade out
                    FadeTransition fade = new FadeTransition(
                            Duration.seconds(3 + random.nextDouble() * 3), particle);
                    fade.setFromValue(1.0);
                    fade.setToValue(0.0);

                    // Remove when done
                    fall.setOnFinished(e -> pane.getChildren().remove(particle));

                    // Play both animations together
                    ParallelTransition parallel = new ParallelTransition(particle, fall, fade);
                    parallel.play();

                    pane.getChildren().add(particle);
                })
        );
        particleEmitter.setCycleCount(Animation.INDEFINITE);
        particleEmitter.play();
        animations.add(particleEmitter);
    }

    private static Color createParticleColor() {
        Color[] colors = {
                Color.rgb(100, 200, 255, 0.8), // Light blue
                Color.rgb(255, 200, 100, 0.8), // Gold
                Color.rgb(200, 255, 100, 0.8), // Lime
                Color.rgb(255, 100, 200, 0.8), // Pink
                Color.rgb(200, 100, 255, 0.8)  // Purple
        };
        return colors[random.nextInt(colors.length)];
    }

    private static void addDecorativeElements(Pane pane) {
        // Add some larger decorative elements
        for (int i = 0; i < 5; i++) {
            Circle orb = new Circle(50 + random.nextDouble() * 100);
            RadialGradient gradient = new RadialGradient(
                    0, 0, 0.3, 0.3, 0.5, true, CycleMethod.NO_CYCLE,
                    new Stop(0, Color.rgb(255, 255, 255, 0.2)),
                    new Stop(0.7, Color.rgb(200, 200, 255, 0.1)),
                    new Stop(1, Color.TRANSPARENT)
            );
            orb.setFill(gradient);
            orb.setEffect(new Bloom(0.3));
            orb.setMouseTransparent(true);

            // Position in corners and edges of larger area
            switch (i) {
                case 0: orb.setTranslateX(100); orb.setTranslateY(100); break;
                case 1: orb.setTranslateX(1800); orb.setTranslateY(100); break;
                case 2: orb.setTranslateX(100); orb.setTranslateY(1100); break;
                case 3: orb.setTranslateX(1800); orb.setTranslateY(1100); break;
                case 4: orb.setTranslateX(950); orb.setTranslateY(600); break;
            }

            // Gentle floating
            TranslateTransition floatAnim = new TranslateTransition(
                    Duration.seconds(15 + random.nextDouble() * 10), orb);
            floatAnim.setByY(-20);
            floatAnim.setCycleCount(Animation.INDEFINITE);
            floatAnim.setAutoReverse(true);

            // Gentle pulsing
            ScaleTransition pulse = new ScaleTransition(Duration.seconds(8), orb);
            pulse.setByX(0.1);
            pulse.setByY(0.1);
            pulse.setCycleCount(Animation.INDEFINITE);
            pulse.setAutoReverse(true);

            animations.add(floatAnim);
            animations.add(pulse);
            pane.getChildren().add(orb);
        }
    }

    private static void startAnimations() {
        for (Animation animation : animations) {
            animation.play();
        }

        // Add a master timeline for coordinated effects
        Timeline masterTimeline = new Timeline(
                new KeyFrame(Duration.seconds(45), event -> {
                    // You can add coordinated effects here if needed
                })
        );
        masterTimeline.setCycleCount(Animation.INDEFINITE);
        masterTimeline.play();
        animations.add(masterTimeline);
    }

    private static void stopAnimations() {
        // Clean up animations
        for (Animation animation : animations) {
            if (animation != null) {
                animation.stop();
            }
        }
        animations.clear();
    }

    @Override
    public void stop() {
        // Clean up animations
        stopAnimations();
        System.out.println("Application closed. Animations stopped.");
    }

    public static void main(String[] args) {
        // Performance optimizations
        System.setProperty("javafx.animation.fullspeed", "true");

        launch(args);
    }
}