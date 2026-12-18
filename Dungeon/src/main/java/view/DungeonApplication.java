package view;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import model.Direction;
import model.Game;
import model.Hero;
import model.Item;
import model.Monster;
import model.Position;
import model.Rules;

/** Keyboard adapter and Canvas renderer; all game decisions belong to model.Game. */
public final class DungeonApplication extends Application {
    private static final Color BACKGROUND = Color.web("#100f18");
    private static final Color FLOOR = Color.web("#28232f");
    private static final Color WALL = Color.web("#89857d");
    private static final Color PINK = Color.web("#e663b4");
    private static final Color GOLD = Color.web("#f5d785");
    private final Game game = new Game();
    private final Canvas canvas = new Canvas();

    @Override
    public void start(Stage stage) {
        Pane root = new Pane(canvas);
        root.setStyle("-fx-background-color: #100f18;");
        Scene scene = new Scene(root, 1100, 700);
        root.widthProperty().addListener((observable, oldValue, value) -> {
            canvas.setWidth(value.doubleValue());
            draw();
        });
        root.heightProperty().addListener((observable, oldValue, value) -> {
            canvas.setHeight(value.doubleValue());
            draw();
        });
        scene.setOnKeyPressed(event -> {
            switch (event.getCode()) {
                case UP -> game.move(Direction.UP);
                case RIGHT -> game.move(Direction.RIGHT);
                case DOWN -> game.move(Direction.DOWN);
                case LEFT -> game.move(Direction.LEFT);
                case SPACE -> game.waitTurn();
                case R -> game.restart();
                case ESCAPE -> stage.close();
                default -> { return; }
            }
            event.consume();
            draw();
        });
        stage.setTitle("Donjon");
        stage.setScene(scene);
        stage.setFullScreenExitHint("");
        stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
        stage.setFullScreen(true);
        stage.show();
        draw();
    }

    private void draw() {
        double width = canvas.getWidth(), height = canvas.getHeight();
        if (width <= 0 || height <= 0) return;
        GraphicsContext g = canvas.getGraphicsContext2D();
        g.setFill(BACKGROUND);
        g.fillRect(0, 0, width, height);
        double margin = Math.min(20, Math.min(width, height) * 0.025);
        double panelWidth = Math.min(270, width * 0.29);
        double boardWidth = Math.max(0, width - panelWidth - margin * 3);
        double cell = Math.min(boardWidth / game.getWidth(),
                (height - margin * 2) / game.getHeight());
        double x = margin + (boardWidth - cell * game.getWidth()) / 2;
        double y = (height - cell * game.getHeight()) / 2;
        g.save();
        g.translate(x, y);
        g.scale(cell, cell);
        for (int row = 0; row < game.getHeight(); row++) {
            for (int column = 0; column < game.getWidth(); column++) {
                Position position = new Position(column, row);
                paint(g, game.getTile(position).getSymbol(), position);
                Item item = game.getItem(position);
                if (item != null) paint(g, item.getSymbol(), position);
            }
        }
        for (Monster monster : game.getMonsters()) {
            paint(g, monster.getSymbol(), monster.getPosition());
        }
        paint(g, 'H', game.getHero().getPosition());
        g.restore();
        g.save();
        g.translate(width - panelWidth - margin, margin);
        // Scale the entire panel, including text, so small windows never clip it.
        double scale = Math.min(panelWidth / 230, (height - margin * 2) / 440);
        g.scale(scale, scale);
        panel(g);
        g.restore();
    }

    private void panel(GraphicsContext g) {
        Hero hero = game.getHero();
        g.setFill(Color.web("#111525"));
        g.fillRect(0, 0, 230, 440);
        g.setFont(Font.font("System", 24));
        text(g, "DONJON", 30, GOLD);
        g.setFont(Font.font("System", 14));
        text(g, "Tour : " + game.getTurn(), 66, Color.WHITE);
        text(g, "Vies : " + hero.getHealth() + " / " + Rules.maxHealth(), 92, PINK);
        text(g, "Cl\u00e9s : " + hero.getKeys(), 118, GOLD);
        text(g, "Or : " + hero.getGold(), 144, GOLD);
        text(g, "Monstres vaincus : " + game.getDefeatedMonsters(), 182, Color.WHITE);
        text(g, "Monstres restants : " + game.getMonsters().size(), 208, Color.WHITE);
        text(g, game.getStatus().getMessage(), 250, GOLD);
        g.setStroke(Color.web("#777184"));
        g.setLineWidth(1);
        g.strokeLine(10, 274, 220, 274);
        text(g, "Fl\u00e8ches : d\u00e9placer, attaquer", 304, Color.LIGHTGRAY);
        text(g, "Espace : attendre un tour", 330, Color.LIGHTGRAY);
        text(g, "R : recommencer", 356, Color.LIGHTGRAY);
        text(g, "\u00c9chap : quitter", 382, Color.LIGHTGRAY);
        g.setFont(Font.font("System", 12));
        text(g, "Trouvez la sortie verte.", 420, Color.web("#85bd94"));
    }

    private void text(GraphicsContext g, String value, double y, Color color) {
        g.setFill(color);
        g.fillText(value, 10, y, 210);
    }

    private void paint(GraphicsContext g, char symbol, Position position) {
        g.save();
        g.translate(position.column(), position.row());
        g.setLineWidth(0.035);
        // Symbols select artwork only, never movement, combat or item behavior.
        switch (symbol) {
            case '.', '#', 'D', '/', 'E' -> {
                g.setFill(symbol == '#' ? WALL : FLOOR);
                g.fillRect(0, 0, 1, 1);
                if (symbol == '#') {
                    g.setStroke(Color.web("#625f5c"));
                    g.strokeRect(0, 0, 1, 1);
                    g.strokeLine(0, 0.5, 1, 0.5);
                    g.strokeLine(0.5, 0, 0.5, 0.5);
                    g.strokeLine(0.25, 0.5, 0.25, 1);
                    g.strokeLine(0.8, 0.5, 0.8, 1);
                } else if (symbol == 'D' || symbol == '/') {
                    g.setFill(Color.web("#978674"));
                    g.fillRect(0.12, 0.08, symbol == 'D' ? 0.76 : 0.16, 0.84);
                    g.setFill(GOLD);
                    g.fillRect(0.66, 0.45, 0.1, 0.12);
                } else if (symbol == 'E') {
                    g.setFill(Color.web("#466e58"));
                    g.fillRect(0.18, 0.18, 0.64, 0.64);
                    g.setFill(Color.web("#91d5a4"));
                    g.fillPolygon(new double[]{0.3, 0.57, 0.57, 0.8, 0.57, 0.57, 0.3},
                            new double[]{0.43, 0.43, 0.28, 0.5, 0.72, 0.57, 0.57}, 7);
                }
            }
            case 'H' -> {
                g.setFill(PINK);
                g.fillPolygon(new double[]{0.5, 0.16, 0.84}, new double[]{0.14, 0.84, 0.84}, 3);
                eyes(g, 0.57);
            }
            case 'g' -> {
                g.setFill(Color.web("#83b879"));
                g.fillPolygon(new double[]{0.12, 0.4, 0.6, 0.88, 0.76, 0.24},
                        new double[]{0.25, 0.35, 0.35, 0.25, 0.7, 0.7}, 6);
                g.fillOval(0.22, 0.22, 0.56, 0.62);
                eyes(g, 0.43);
                g.setFill(Color.web("#30442d"));
                g.fillRect(0.4, 0.66, 0.2, 0.055);
            }
            case 'f' -> {
                g.setFill(Color.web("#bba6d8"));
                g.fillOval(0.2, 0.16, 0.6, 0.65);
                g.fillPolygon(new double[]{0.2, 0.2, 0.32, 0.44, 0.56, 0.68, 0.8, 0.8},
                        new double[]{0.46, 0.85, 0.75, 0.85, 0.75, 0.85, 0.75, 0.46}, 8);
                eyes(g, 0.4);
            }
            case 'G' -> {
                g.setFill(Color.web("#b79b55"));
                g.fillOval(0.26, 0.26, 0.48, 0.48);
                g.setFill(GOLD);
                g.fillOval(0.32, 0.29, 0.35, 0.37);
            }
            case 'K' -> {
                g.setStroke(GOLD);
                g.setLineWidth(0.09);
                g.strokeOval(0.23, 0.25, 0.25, 0.25);
                g.strokeLine(0.45, 0.47, 0.74, 0.76);
                g.strokeLine(0.59, 0.63, 0.71, 0.51);
            }
            case 'P' -> {
                g.setFill(Color.web("#d9badd"));
                g.fillRect(0.44, 0.17, 0.12, 0.23);
                g.setFill(PINK);
                g.fillOval(0.28, 0.37, 0.44, 0.47);
            }
            default -> { }
        }
        g.restore();
    }

    private void eyes(GraphicsContext g, double y) {
        g.setFill(Color.web("#fff3ff"));
        g.fillOval(0.34, y, 0.1, 0.1);
        g.fillOval(0.57, y, 0.1, 0.1);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
