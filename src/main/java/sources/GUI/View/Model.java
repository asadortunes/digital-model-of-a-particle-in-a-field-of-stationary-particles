package sources.GUI.View;

import javafx.geometry.Point2D;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.MouseButton;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

public class Model extends Canvas {
    private final List<Point2D> points = new ArrayList<>();
    private BiConsumer<Double, Double> onCanvasClicked;

    public Model() {
        super(800, 600);

        points.add(new Point2D(200, 200));
        points.add(new Point2D(600, 400));

        this.setOnMouseClicked(event -> {
            if (event.getButton() == MouseButton.PRIMARY && onCanvasClicked != null) {
                onCanvasClicked.accept(event.getX(), event.getY());
            }
        });
    }

    public void setOnCanvasClicked(BiConsumer<Double, Double> listener) {
        this.onCanvasClicked = listener;
    }

    public List<Point2D> getPoints() { return this.points; }

    public void addPoint(double x, double y) {
        points.add(new Point2D(x, y));
    }

    public void render(List<Point2D> staticParticles) {
        GraphicsContext g = this.getGraphicsContext2D();

        g.setFill(Color.BLACK);
        g.fillRect(0, 0, getWidth(), getHeight());

        g.setFill(Color.BLUE);
        for (Point2D p : staticParticles) {
            g.fillOval(p.getX() - 10, p.getY() - 10, 20, 20);
        }

        g.setFill(Color.RED);
        g.fillOval(350 - 7.5, 300 - 7.5, 15, 15);

        if (!staticParticles.isEmpty()) {
            g.setStroke(Color.YELLOW);
            g.setLineWidth(2);
            Point2D first = staticParticles.get(0);
            g.strokeLine(350, 300, first.getX(), first.getY());
        }
    }
}