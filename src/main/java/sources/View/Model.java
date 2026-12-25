package sources.GUI.View;

import javafx.geometry.Point2D;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.MouseButton;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.BiConsumer;

public class Model extends Canvas {
    private final List<Point2D> points = new ArrayList<>();
    private BiConsumer<Double, Double> onCanvasClicked;
    private final int WIDTH = 20;
    private final int HEIGTH = 20;
    private final Color STATIC_PARTICLE_COLOR = Color.BLUE;
    private final Color DYNAMIC_PARTICLE_COLOR = Color.RED;

    private double dynamicX = 350.0;
    private double dynamicY = 300.0;
    private double vx = 0.0;
    private double vy = 0.0;

    private double fx = 0.0, fy = 0.0;
    private double ax = 0.0, ay = 0.0;
    private double r0 = 50.0;

    private boolean showVectors = false;
    private boolean showTrace = false;
    private boolean showR0 = false;

    // след
    private final List<Point2D> trace = new ArrayList<>();
    private static final int MAX_TRACE_POINTS = 1000;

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

    public void deletePoint(double x, double y) {
        final double halfW = WIDTH  / 2.0;
        final double halfH = HEIGTH / 2.0;

        points.removeIf(point -> {
            double pointX = point.getX();
            double pointY = point.getY();
            return x >= pointX - halfW && x <= pointX + halfW
                    && y >= pointY - halfH && y <= pointY + halfH;
        });
    }

    public void clearPoints() {
        points.clear();
        render(points);
    }

    public void generateParticles(int counts) {
        Random randomX = new Random();
        Random randomY = new Random();

        for (int i = 1; i <= counts; i++) {
            points.add(new Point2D(randomX.nextDouble(50, getWidth() - 50),
                    randomY.nextDouble(50, getHeight())));
        }
    }

    public double getDynamicX() { return dynamicX; }
    public double getDynamicY() { return dynamicY; }
    public double getVx() { return vx; }
    public double getVy() { return vy; }

    public void setDynamicPosition(double x, double y) {
        this.dynamicX = x;
        this.dynamicY = y;
    }

    public void setVelocity(double vx, double vy) {
        this.vx = vx;
        this.vy = vy;
    }

    public void setForce(double fx, double fy) {
        this.fx = fx;
        this.fy = fy;
    }

    public void setAcceleration(double ax, double ay) {
        this.ax = ax;
        this.ay = ay;
    }

    public void setR0(double r0) {
        this.r0 = r0;
    }

    public void setShowVectors(boolean show) { this.showVectors = show; }
    public void setShowTrace(boolean show) { this.showTrace = show; }
    public void setShowR0(boolean show) { this.showR0 = show; }

    public boolean isShowTrace() { return showTrace; }

    public void addTracePoint() {
        if (trace.size() >= MAX_TRACE_POINTS) {
            trace.remove(0);
        }
        trace.add(new Point2D(dynamicX, dynamicY));
    }

    public void clearTrace() {
        trace.clear();
    }

    public void resetDynamic() {
        this.dynamicX = 350.0;
        this.dynamicY = 300.0;
        this.vx = 0.0;
        this.vy = 0.0;
        this.fx = 0.0;
        this.fy = 0.0;
        this.ax = 0.0;
        this.ay = 0.0;
        this.trace.clear();
    }

    public void render(List<Point2D> staticParticles) {
        GraphicsContext g = this.getGraphicsContext2D();

        g.setFill(Color.BLACK);
        g.fillRect(0, 0, getWidth(), getHeight());

        if (showTrace && trace.size() > 1) {
            g.setStroke(Color.rgb(255, 200, 0, 0.75));
            g.setLineWidth(1.5);
            g.beginPath();
            g.moveTo(trace.get(0).getX(), trace.get(0).getY());
            for (int i = 1; i < trace.size(); i++) {
                g.lineTo(trace.get(i).getX(), trace.get(i).getY());
            }
            g.stroke();
        }

        if (showR0 && r0 > 0) {
            g.setStroke(Color.CYAN);
            g.setLineWidth(1.2);
            g.setLineDashes(6, 6);
            for (Point2D p : staticParticles) {
                g.strokeOval(p.getX() - r0, p.getY() - r0, r0 * 2, r0 * 2);
            }
            g.setLineDashes();
        }

        g.setFill(STATIC_PARTICLE_COLOR);
        for (Point2D p : staticParticles) {
            g.fillOval(p.getX() - 10, p.getY() - 10, WIDTH, HEIGTH);
        }

        g.setFill(DYNAMIC_PARTICLE_COLOR);
        g.fillOval(dynamicX - 7.5, dynamicY - 7.5, 15, 15);

        if (showVectors) {
            // скорость — зелёный
            drawVector(g, dynamicX, dynamicY, vx, vy, 0.35, 18.0, 160.0, Color.LIME);

            // сила — оранжевый
            drawVector(g, dynamicX, dynamicY, fx, fy, 2.5, 18.0, 160.0, Color.ORANGE);

            // ускорение — пурпурный
            drawVector(g, dynamicX, dynamicY, ax, ay, 10.0, 15.0, 120.0, Color.MAGENTA);
        }
    }

    private void drawVector(GraphicsContext g,
                            double x0, double y0,
                            double rawDx, double rawDy,
                            double scale,
                            double minLen, double maxLen,
                            Color color) {
        double rawLen = Math.hypot(rawDx, rawDy);
        if (rawLen < 1e-9) return;

        double len = rawLen * scale;
        if (len < minLen) len = minLen;
        if (len > maxLen) len = maxLen;

        double ux = rawDx / rawLen;
        double uy = rawDy / rawLen;

        double startOffset = 9.0;
        double x1 = x0 + ux * startOffset;
        double y1 = y0 + uy * startOffset;
        double x2 = x1 + ux * len;
        double y2 = y1 + uy * len;

        g.setStroke(color);
        g.setLineWidth(2.5);
        g.strokeLine(x1, y1, x2, y2);

        double angle = Math.atan2(uy, ux);
        double headLen = Math.min(16.0, Math.max(9.0, len * 0.3));
        double a1 = angle - Math.toRadians(26);
        double a2 = angle + Math.toRadians(26);

        g.strokeLine(x2, y2, x2 - headLen * Math.cos(a1), y2 - headLen * Math.sin(a1));
        g.strokeLine(x2, y2, x2 - headLen * Math.cos(a2), y2 - headLen * Math.sin(a2));
    }
}