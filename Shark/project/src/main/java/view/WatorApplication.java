package view;

import java.util.Map;
import java.util.Random;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Duration;
import model.CellState;
import model.Population;
import model.Sea;

public final class WatorApplication extends Application {
    private static final int CELL_SIZE = 10;
    private static final int PANEL_WIDTH = 285;
    private static final int TURNS_PER_SECOND = 10;
    private static final Color WATER = Color.web("#0f1523");
    private static final Color TUNA = Color.web("#2dd4a0");
    private static final Color SHARK = Color.web("#f04452");
    private static final Map<CellState, Color> COLORS = Map.of(
            CellState.EMPTY, WATER, CellState.TUNA, TUNA, CellState.SHARK, SHARK);
    private final Canvas ocean = new Canvas();
    private final Label turn = new Label();
    private final Label tuna = new Label();
    private final Label sharks = new Label();
    private final Label empty = new Label();
    private final Label status = new Label("EN COURS");
    private final PopulationChart chart = new PopulationChart(TUNA, SHARK);
    private Sea sea;
    private Timeline clock;
    private boolean paused;

    @Override
    public void start(Stage stage) {
        Label title = new Label("Wa-Tor");
        title.setStyle("-fx-text-fill: #2dd4a0; -fx-font-size: 27px; -fx-font-weight: bold;");
        tuna.setStyle("-fx-text-fill: #2dd4a0; -fx-font-weight: bold;");
        sharks.setStyle("-fx-text-fill: #f04452; -fx-font-weight: bold;");
        status.setStyle("-fx-font-size: 11px; -fx-text-fill: #7d94a3;");
        Label controls = new Label("ESPACE   Pause / Reprendre\nECHAP    Quitter");
        controls.setStyle("-fx-font-size: 11px; -fx-text-fill: #7d94a3;");
        VBox panel = new VBox(12, title, turn, tuna, sharks, empty, chart, status, controls);
        panel.setPadding(new Insets(22, 16, 20, 16));
        panel.setMinWidth(PANEL_WIDTH);
        panel.setMaxWidth(PANEL_WIDTH);
        StackPane water = new StackPane(ocean);
        water.setAlignment(Pos.TOP_LEFT);
        BorderPane root = new BorderPane(water);
        root.setRight(panel);
        root.setStyle("-fx-background-color: #0f1523; -fx-font-family: 'Consolas'; -fx-font-size: 14px;"
                + " -fx-base: #0f1523; -fx-text-background-color: #a9c7cf;");
        Scene scene = new Scene(root, 1200, 780);
        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                stage.close();
                Platform.exit();
            } else if (event.getCode() == KeyCode.SPACE && clock != null) {
                paused = !paused;
                if (paused) { clock.pause(); } else { clock.play(); }
                status.setText(paused ? "EN PAUSE" : "EN COURS");
                event.consume();
            }
        });
        stage.setTitle("Wa-Tor");
        stage.setScene(scene);
        stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
        stage.setFullScreenExitHint("");
        stage.setFullScreen(true);
        stage.show();
        Platform.runLater(() -> {
            root.applyCss();
            root.layout();
            int columns = Math.max(1, (int) water.getWidth() / CELL_SIZE);
            int rows = Math.max(1, (int) water.getHeight() / CELL_SIZE);
            sea = Sea.populated(columns, rows, new Random());
            ocean.setWidth(columns * CELL_SIZE);
            ocean.setHeight(rows * CELL_SIZE);
            render();
            clock = new Timeline(new KeyFrame(Duration.seconds(1.0 / TURNS_PER_SECOND), event -> {
                sea.advance();
                render();
            }));
            clock.setCycleCount(Timeline.INDEFINITE);
            clock.play();
        });
    }

    private void render() {
        GraphicsContext graphics = ocean.getGraphicsContext2D();
        graphics.setFill(WATER);
        graphics.fillRect(0, 0, ocean.getWidth(), ocean.getHeight());
        for (int y = 0; y < sea.height(); y++) {
            for (int x = 0; x < sea.width(); x++) {
                graphics.setFill(COLORS.get(sea.stateAt(x, y)));
                graphics.fillRect(x * CELL_SIZE, y * CELL_SIZE, CELL_SIZE - 1, CELL_SIZE - 1);
            }
        }
        var history = sea.history();
        Population population = history.get(history.size() - 1);
        turn.setText("Tour : " + population.turn());
        tuna.setText("\u25a0 Thons : " + population.tuna());
        sharks.setText("\u25a0 Requins : " + population.sharks());
        empty.setText("Cases vides : " + population.empty());
        chart.render(history);
    }

    @Override
    public void stop() {
        if (clock != null) { clock.stop(); }
    }

    public static void main(String[] args) { launch(args); }
}
