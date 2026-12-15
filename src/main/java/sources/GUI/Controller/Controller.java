package sources.GUI.Controller;

import javafx.animation.AnimationTimer;
import javafx.geometry.Point2D;
import javafx.scene.control.Alert;
import javafx.scene.control.ToggleGroup;
import javafx.stage.Modality;
import javafx.stage.Stage;
import sources.GUI.View.Model;
import sources.GUI.View.Plots;
import sources.GUI.View.View;

import java.util.ArrayList;
import java.util.List;

public class Controller {
    private final Model modelView;
    private final View controlView;
    private final Stage primaryStage;

    private boolean isAddMode = false;
    private boolean isDeleteMode = false;
    private boolean isRunning = false;

    private static final double MAX_SPEED = 2500.0;
    private static final int SUBSTEPS = 4;
    private static final double TIME_SCALE = 2.0;

    private long lastNow = 0;
    private double simTimeSec = 0.0;

    private final NativePhysics nativePhysics = new NativePhysics();
    private AnimationTimer timer;
    private ToggleGroup lawGroup;

    // тренды
    private final List<TrendSample> trendHistory = new ArrayList<>();
    private final List<Plots> plotsWindows = new ArrayList<>();
    private boolean isRecording = false;
    private long recordIntervalMs = 100;
    private double lastRecordSimTimeSec = -1.0;
    private static final int MAX_TREND_POINTS = 10000;

    public Controller(Model modelView, View controlView, Stage primaryStage) {
        this.modelView = modelView;
        this.controlView = controlView;
        this.primaryStage = primaryStage;

        lawGroup = new ToggleGroup();
        controlView.linearLaw.setToggleGroup(lawGroup);
        controlView.sqrLaw.setToggleGroup(lawGroup);
        controlView.exponentialLaw.setToggleGroup(lawGroup);
        controlView.linearLaw.setSelected(true);

        initHandlers();
        initSimulationTimer();
        modelView.render(modelView.getPoints());
    }

    private void initHandlers() {
        controlView.btn_create.setOnAction(event -> {
            isAddMode = true;
            setStateControllerElements(true);
        });

        controlView.btn_delete.setOnAction(event -> {
            isDeleteMode = true;
            setStateControllerElements(true);
        });

        controlView.btn_clear.setOnAction(event -> {
            modelView.clearPoints();
            modelView.render(modelView.getPoints());
        });

        controlView.btn_generate.setOnAction(actionEvent ->
                requestGenerateCount(primaryStage));

        modelView.setOnCanvasClicked((x, y) -> {
            if (isAddMode) {
                modelView.addPoint(x, y);
                modelView.render(modelView.getPoints());
                isAddMode = false;
                setStateControllerElements(false);
            }
            if (isDeleteMode) {
                modelView.deletePoint(x, y);
                modelView.render(modelView.getPoints());
                isDeleteMode = false;
                setStateControllerElements(false);
            }
        });

        controlView.btn_showDirection.selectedProperty().addListener((obs, oldV, newV) -> {
            modelView.setShowVectors(newV);
            modelView.render(modelView.getPoints());
        });

        controlView.btn_showTrace.selectedProperty().addListener((obs, oldV, newV) -> {
            modelView.setShowTrace(newV);
            modelView.render(modelView.getPoints());
        });

        controlView.btn_showRadius.selectedProperty().addListener((obs, oldV, newV) -> {
            modelView.setShowR0(newV);
            modelView.render(modelView.getPoints());
        });

        controlView.btn_start.setOnAction(event -> {
            if (!isRunning) {
                isRunning = true;
                lastNow = 0;
                timer.start();
                controlView.btn_start.setDisable(isRunning);
            }
        });

        controlView.btn_pause.setOnAction(event -> {
            if (isRunning) {
                isRunning = false;
                timer.stop();
                controlView.btn_start.setDisable(isRunning);
            }
        });

        controlView.btn_stop.setOnAction(event -> {
            if (isRunning) {
                timer.stop();
                isRunning = false;
                controlView.btn_start.setDisable(isRunning);
            }
            modelView.resetDynamic();
            simTimeSec = 0.0;
            lastRecordSimTimeSec = -1.0;
            trendHistory.clear();
            notifyPlots();
            modelView.render(modelView.getPoints());
        });

        lawGroup.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> {
            modelView.setVelocity(0.0, 0.0);
        });

        controlView.btn_showPlots.setOnAction(event -> {
            Plots plots = new Plots(this);
            plotsWindows.add(plots);
            plots.show();
        });

        controlView.btn_startRecording.setOnAction(event -> {
            isRecording = true;
            lastRecordSimTimeSec = -1.0;
            controlView.btn_startRecording.setDisable(isRecording);
        });

        controlView.btn_stopRecording.setOnAction(event -> {
            isRecording = false;
            controlView.btn_startRecording.setDisable(isRecording);
        });
    }

    private int getSelectedLawType() {
        if (controlView.sqrLaw.isSelected()) return 1;
        if (controlView.exponentialLaw.isSelected()) return 2;
        return 0; // линейный
    }

    private void initSimulationTimer() {
        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                List<Point2D> points = modelView.getPoints();
                int n = points.size();

                double[] staticX = new double[n];
                double[] staticY = new double[n];
                for (int i = 0; i < n; i++) {
                    staticX[i] = points.get(i).getX();
                    staticY[i] = points.get(i).getY();
                }

                double R0 = controlView.r0.getValue();
                double k = controlView.k.getValue();
                double alpha = controlView.alpha.getValue();
                double mass = Math.max(0.5, controlView.m.getValue() / 10.0);

                double realDt = (lastNow == 0) ? 0.016 : (now - lastNow) / 1_000_000_000.0;
                lastNow = now;
                realDt = Math.max(0.001, Math.min(realDt, 0.05));

                double timeFactor = controlView.dt.getValue() / 50.0;
                double dt = Math.min(realDt * timeFactor * TIME_SCALE, 0.064);
                int lawType = getSelectedLawType();

                double x = modelView.getDynamicX();
                double y = modelView.getDynamicY();
                double vx = modelView.getVx();
                double vy = modelView.getVy();

                double subDt = dt / SUBSTEPS;
                double lastFx = 0.0, lastFy = 0.0;
                double lastAx = 0.0, lastAy = 0.0;

                for (int s = 0; s < SUBSTEPS; s++) {
                    double[] force = nativePhysics.calculateForces(
                            x, y,
                            staticX, staticY,
                            R0, k, alpha, lawType
                    );

                    double ax = force[0] / mass;
                    double ay = force[1] / mass;

                    vx += ax * subDt;
                    vy += ay * subDt;

                    double speed = Math.hypot(vx, vy);
                    if (speed > MAX_SPEED) {
                        vx = vx / speed * MAX_SPEED;
                        vy = vy / speed * MAX_SPEED;
                    }

                    x += vx * subDt;
                    y += vy * subDt;

                    lastFx = force[0];
                    lastFy = force[1];
                    lastAx = ax;
                    lastAy = ay;
                }

                double margin = 10.0;
                if (x < margin) { x = margin; vx = -vx; }
                if (x > modelView.getWidth() - margin) { x = modelView.getWidth() - margin; vx = -vx; }
                if (y < margin) { y = margin; vy = -vy; }
                if (y > modelView.getHeight() - margin) { y = modelView.getHeight() - margin; vy = -vy; }

                simTimeSec += dt;

                modelView.setDynamicPosition(x, y);
                modelView.setVelocity(vx, vy);
                modelView.setForce(lastFx, lastFy);
                modelView.setAcceleration(lastAx, lastAy);
                modelView.setR0(R0);

                modelView.addTracePoint();
                modelView.render(points);

                if (isRecording) {
                    double intervalSec = recordIntervalMs / 1000.0;
                    if (lastRecordSimTimeSec < 0 ||
                            (simTimeSec - lastRecordSimTimeSec) >= intervalSec) {
                        lastRecordSimTimeSec = simTimeSec;

                        double speed = Math.hypot(vx, vy);
                        double forceMag = Math.hypot(lastFx, lastFy);
                        double energy = 0.5 * mass * speed * speed;

                        double minDist = Double.POSITIVE_INFINITY;
                        for (int i = 0; i < n; i++) {
                            double d = Math.hypot(x - staticX[i], y - staticY[i]);
                            if (d < minDist) minDist = d;
                        }
                        if (n == 0) minDist = 0.0;

                        trendHistory.add(new TrendSample(
                                simTimeSec, x, y, speed, forceMag, energy, minDist
                        ));

                        if (trendHistory.size() > MAX_TREND_POINTS) {
                            trendHistory.remove(0);
                        }

                        notifyPlots();
                    }
                }
            }
        };
    }

    public List<TrendSample> getTrendHistory() {
        return trendHistory;
    }

    public void clearTrends() {
        trendHistory.clear();
        notifyPlots();
    }

    public void setRecordIntervalMs(long ms) {
        this.recordIntervalMs = Math.max(20, ms);
    }

    public void removePlotsWindow(Plots plots) {
        plotsWindows.remove(plots);
    }

    private void notifyPlots() {
        for (Plots p : plotsWindows) {
            p.onTrendsUpdated(trendHistory);
        }
    }

    public void requestGenerateCount(Stage owner) {
        Stage generateStage = new Stage();
        generateStage.initOwner(owner);
        generateStage.initModality(Modality.WINDOW_MODAL);
        generateStage.setResizable(false);
        generateStage.setTitle("Генерация точек");
        generateStage.setScene(controlView.buildGenerateWindow());

        controlView.confirm.setOnAction(event -> {
            String generateText = controlView.counts.getText().trim();

            if (generateText.isEmpty()) {
                Alert err = new Alert(Alert.AlertType.WARNING);
                err.setTitle("Пустое значение");
                err.setHeaderText("Введённое значение пустое!");
                err.showAndWait();
                return;
            }

            try {
                int generateCounts = Integer.parseInt(generateText);
                if (generateCounts <= 0) {
                    Alert err = new Alert(Alert.AlertType.WARNING);
                    err.setTitle("Невозможное значение");
                    err.setHeaderText("Введённое значение равно или меньше нуля.");
                    err.showAndWait();
                    return;
                }
                if (generateCounts > 250) {
                    Alert err = new Alert(Alert.AlertType.WARNING);
                    err.setTitle("Невозможное значение");
                    err.setHeaderText("Введённое значение превысило максимально допустимое.");
                    err.showAndWait();
                    return;
                }
                modelView.generateParticles(generateCounts);
                modelView.render(modelView.getPoints());
            } catch (NumberFormatException e) {
                Alert err = new Alert(Alert.AlertType.ERROR);
                err.setTitle("Ошибка типа");
                err.setHeaderText(e.getMessage());
                err.showAndWait();
            }
        });

        controlView.cancel.setOnAction(event -> generateStage.close());

        generateStage.showAndWait();
    }

    public void setStateControllerElements(boolean state) {
        controlView.getMainPane().setDisable(state);
    }
}