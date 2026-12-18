package view;

import java.util.List;
import java.util.function.ToIntFunction;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import model.Population;
import model.Rules;

final class PopulationChart extends Canvas {
    private static final double LEFT = 53;
    private static final double TOP = 14;
    private static final double PLOT_WIDTH = 185;
    private static final double PLOT_HEIGHT = 300;
    private final Color tuna;
    private final Color sharks;

    PopulationChart(Color tuna, Color sharks) {
        super(253, 350);
        this.tuna = tuna;
        this.sharks = sharks;
    }

    void render(List<Population> history) {
        GraphicsContext g = getGraphicsContext2D();
        g.clearRect(0, 0, getWidth(), getHeight());
        g.setFont(Font.font("Consolas", 10));
        int peak = history.stream().mapToInt(p -> Math.max(p.tuna(), p.sharks())).max().orElse(1);
        double maximum = Math.max(100, Math.ceil(peak / 100.0) * 100);
        g.setLineWidth(0.5);
        for (int i = 0; i <= 6; i++) {
            double y = TOP + PLOT_HEIGHT * i / 6;
            g.setStroke(Color.web("#3d5967"));
            g.setLineDashes(2, 3);
            g.strokeLine(LEFT, y, LEFT + PLOT_WIDTH, y);
            g.setFill(Color.web("#a9c7cf"));
            g.setTextAlign(TextAlignment.RIGHT);
            g.fillText(String.format("%.0f", maximum * (6 - i) / 6), LEFT - 8, y + 3);
        }
        g.setTextAlign(TextAlignment.LEFT);
        g.setLineDashes();
        g.setStroke(Color.web("#a9c7cf"));
        g.strokeLine(LEFT, TOP, LEFT, TOP + PLOT_HEIGHT);
        g.strokeLine(LEFT, TOP + PLOT_HEIGHT, LEFT + PLOT_WIDTH, TOP + PLOT_HEIGHT);
        long firstTurn = history.isEmpty() ? 0 : history.get(0).turn();
        for (int i = 0; i <= 3; i++) {
            g.fillText(Long.toString(firstTurn + (long) i * Rules.historyLength() / 3),
                    LEFT + PLOT_WIDTH * i / 3 - 4, TOP + PLOT_HEIGHT + 17);
        }
        g.fillText("Tour", LEFT + PLOT_WIDTH / 2 - 12, getHeight() - 3);
        g.save();
        g.translate(10, TOP + PLOT_HEIGHT / 2 + 25);
        g.rotate(-90);
        g.fillText("Population", 0, 0);
        g.restore();
        curve(g, history, Population::tuna, tuna, maximum);
        curve(g, history, Population::sharks, sharks, maximum);
    }

    private void curve(GraphicsContext g, List<Population> history,
                       ToIntFunction<Population> value, Color color, double maximum) {
        g.setStroke(color);
        g.setLineWidth(1.3);
        g.beginPath();
        for (int i = 0; i < history.size(); i++) {
            double x = LEFT + PLOT_WIDTH * i / (Rules.historyLength() - 1);
            double y = TOP + PLOT_HEIGHT * (1 - value.applyAsInt(history.get(i)) / maximum);
            if (i == 0) { g.moveTo(x, y); } else { g.lineTo(x, y); }
        }
        g.stroke();
    }
}
