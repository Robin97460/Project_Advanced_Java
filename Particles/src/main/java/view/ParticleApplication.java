package view;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Screen;
import javafx.stage.Stage;
import model.Particle;
import model.Simulation;

import java.util.random.RandomGenerator;

public final class ParticleApplication extends Application {
    private static final double STEP = 1.0 / 120;
    private Simulation simulation;
    private Canvas canvas;
    private AnimationTimer timer;
    private boolean paused;
    private double worldWidth;
    private double worldHeight;

    @Override
    public void start(Stage stage) {
        worldWidth = Screen.getPrimary().getBounds().getWidth();
        worldHeight = Screen.getPrimary().getBounds().getHeight();
        simulation = Simulation.random(worldWidth, worldHeight, RandomGenerator.getDefault());
        canvas = new Canvas(worldWidth, worldHeight);
        StackPane root = new StackPane(canvas);
        root.setStyle("-fx-background-color: white;");
        Scene scene = new Scene(root, worldWidth, worldHeight, Color.WHITE);
        canvas.widthProperty().bind(root.widthProperty());
        canvas.heightProperty().bind(root.heightProperty());
        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.SPACE) {
                paused = !paused;
            } else if (event.getCode() == KeyCode.ESCAPE) {
                Platform.exit();
            }
        });
        stage.setTitle("Particules");
        stage.setScene(scene);
        stage.setFullScreenExitHint("");
        stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
        stage.setFullScreen(true);
        stage.show();
        timer = new AnimationTimer() {
            private long previous;
            private double accumulated;

            @Override
            public void handle(long now) {
                if (previous != 0 && !paused) {
                    // Bound catch-up work after a suspended or blocked window.
                    accumulated += Math.min((now - previous) / 1_000_000_000.0, 0.1);
                    while (accumulated >= STEP) {
                        simulation.step(STEP);
                        accumulated -= STEP;
                    }
                } else {
                    accumulated = 0;
                }
                previous = now;
                draw();
            }
        };
        timer.start();
    }

    private void draw() {
        GraphicsContext graphics = canvas.getGraphicsContext2D();
        graphics.setFill(Color.WHITE);
        graphics.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
        graphics.save();
        graphics.scale(canvas.getWidth() / worldWidth, canvas.getHeight() / worldHeight);
        double radius = Particle.radius();
        simulation.particles().forEach(p -> {
            graphics.setFill(Color.rgb(p.color().red(), p.color().green(), p.color().blue()));
            graphics.fillOval(p.x() - radius, p.y() - radius, 2 * radius, 2 * radius);
        });
        graphics.restore();
    }

    @Override
    public void stop() {
        if (timer != null) {
            timer.stop();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
