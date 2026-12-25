package sources.GUI.View;

import javafx.geometry.Insets;
import javafx.geometry.Pos;

import javafx.scene.Scene;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import javafx.stage.Stage;

import sources.GUI.Controller.Controller;
import sources.GUI.Controller.TrendSample;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Plots {
    private final Controller controller;
    private final Stage stage;

    private final LineChart<Number, Number> chart;
    private final NumberAxis xAxis = new NumberAxis();
    private final NumberAxis yAxis = new NumberAxis();

    private final CheckBox cbX = new CheckBox("X");
    private final CheckBox cbY = new CheckBox("Y");
    private final CheckBox cbSpeed = new CheckBox("Скорость");
    private final CheckBox cbForce = new CheckBox("Сила");
    private final CheckBox cbEnergy = new CheckBox("Кин. энергия");
    private final CheckBox cbMinDist = new CheckBox("r ближайшей");

    private final Spinner<Integer> intervalSpinner = new Spinner<>(20, 2000, 100, 20);
    private final Spinner<Integer> nSpinner = new Spinner<>(20, 2000, 200, 20);
    private final CheckBox cbNormalize = new CheckBox("Нормировать (0..1)");

    private final Label infoLabel = new Label("Нет данных");
    private final Button btnClear = new Button("Очистить тренды");

    public Plots(Controller controller) {
        this.controller = controller;
        this.stage = new Stage();

        stage.setTitle("Тренды модели (графики)");
        stage.setOnCloseRequest(e -> controller.removePlotsWindow(this));

        xAxis.setLabel("Время, с");
        yAxis.setLabel("Значение");
        yAxis.setForceZeroInRange(false);

        chart = new LineChart<>(xAxis, yAxis);
        chart.setAnimated(false);
        chart.setCreateSymbols(false);
        chart.setTitle("Временные тренды параметров");

        cbSpeed.setSelected(true);
        cbEnergy.setSelected(true);

        intervalSpinner.valueProperty().addListener((obs, oldV, newV) ->
                controller.setRecordIntervalMs(newV));

        nSpinner.valueProperty().addListener((obs, oldV, newV) -> refreshChart());
        cbNormalize.selectedProperty().addListener((obs, oldV, newV) -> refreshChart());

        for (CheckBox cb : new CheckBox[]{cbX, cbY, cbSpeed, cbForce, cbEnergy, cbMinDist}) {
            cb.selectedProperty().addListener((obs, oldV, newV) -> refreshChart());
        }

        btnClear.setOnAction(e -> controller.clearTrends());

        FlowPane paramPane = new FlowPane(15, 5,
                cbX, cbY, cbSpeed, cbForce, cbEnergy, cbMinDist);
        paramPane.setPadding(new Insets(8));
        paramPane.setAlignment(Pos.CENTER_LEFT);

        HBox settingsPane = new HBox(15,
                new Label("N последних точек:"), nSpinner,
                new Label("Интервал опроса (мс):"), intervalSpinner,
                cbNormalize
        );
        settingsPane.setPadding(new Insets(8));
        settingsPane.setAlignment(Pos.CENTER_LEFT);

        HBox bottomPane = new HBox(15, infoLabel, btnClear);
        bottomPane.setPadding(new Insets(8));
        bottomPane.setAlignment(Pos.CENTER_LEFT);

        VBox root = new VBox(paramPane, settingsPane, chart, bottomPane);
        VBox.setVgrow(chart, Priority.ALWAYS);

        Scene scene = new Scene(root, 900, 600);
        stage.setScene(scene);
    }

    public void show() {
        stage.show();
        refreshChart();
    }

    public Stage getStage() {
        return stage;
    }

    public void onTrendsUpdated(List<TrendSample> history) {
        refreshChart(history);
    }

    private void refreshChart() {
        refreshChart(controller.getTrendHistory());
    }

    private void refreshChart(List<TrendSample> allHistory) {
        if (!javafx.application.Platform.isFxApplicationThread()) {
            javafx.application.Platform.runLater(() -> refreshChart(allHistory));
            return;
        }

        int n = nSpinner.getValue();
        int from = Math.max(0, allHistory.size() - n);
        List<TrendSample> window = allHistory.subList(from, allHistory.size());

        chart.getData().clear();

        if (window.isEmpty()) {
            infoLabel.setText("Нет записанных данных. Нажмите «Начать запись» на панели управления.");
            return;
        }

        double t0 = window.get(0).time;
        double recordingTime = allHistory.get(allHistory.size() - 1).time
                - allHistory.get(0).time;

        boolean norm = cbNormalize.isSelected();

        if (cbX.isSelected()) {
            addSeries("X", window, t0, norm, s -> s.x);
        }
        if (cbY.isSelected()) {
            addSeries("Y", window, t0, norm, s -> s.y);
        }
        if (cbSpeed.isSelected()) {
            addSeries("Скорость", window, t0, norm, s -> s.speed);
        }
        if (cbForce.isSelected()) {
            addSeries("Сила", window, t0, norm, s -> s.force);
        }
        if (cbEnergy.isSelected()) {
            addSeries("Кин. энергия", window, t0, norm, s -> s.energy);
        }
        if (cbMinDist.isSelected()) {
            addSeries("r ближайшей", window, t0, norm, s -> s.minDist);
        }

        TrendSample last = window.get(window.size() - 1);
        infoLabel.setText(String.format(
                "Всего точек: %d | Время записи: %.2f с | Окно: последние %d | Последнее: X=%.1f, Y=%.1f, V=%.1f, F=%.1f, E=%.1f, r=%.1f",
                allHistory.size(), recordingTime, window.size(),
                last.x, last.y, last.speed, last.force, last.energy, last.minDist
        ));
    }

    private interface ValueExtractor {
        double extract(TrendSample s);
    }

    private void addSeries(String name, List<TrendSample> window, double t0,
                           boolean normalize, ValueExtractor extractor) {
        XYChart.Series<Number, Number> series = new XYChart.Series<>();
        series.setName(name);

        double minVal = Double.POSITIVE_INFINITY;
        double maxVal = Double.NEGATIVE_INFINITY;

        if (normalize) {
            for (TrendSample s : window) {
                double v = extractor.extract(s);
                if (v < minVal) minVal = v;
                if (v > maxVal) maxVal = v;
            }
        }

        double span = maxVal - minVal;

        for (TrendSample s : window) {
            double t = s.time - t0;
            double val = extractor.extract(s);

            if (normalize) {
                val = (span > 1e-12) ? (val - minVal) / span : 0.5;
            }
            series.getData().add(new XYChart.Data<>(t, val));
        }
        chart.getData().add(series);
    }

    public List<TrendSample> getLastNPoints(int n) {
        List<TrendSample> all = controller.getTrendHistory();
        int from = Math.max(0, all.size() - n);
        return new ArrayList<>(all.subList(from, all.size()));
    }

    public double getRecordingTime() {
        List<TrendSample> all = controller.getTrendHistory();
        if (all.size() < 2) return 0.0;
        return all.get(all.size() - 1).time - all.get(0).time;
    }

    public static void showLoadedTrends(Map<String, List<double[]>> data) {
        Stage stage = new Stage();
        stage.setTitle("Загруженные тренды из БД");

        NumberAxis xAxis = new NumberAxis();
        xAxis.setLabel("Время, с");
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Значение");
        yAxis.setForceZeroInRange(false);

        LineChart<Number, Number> chart = new LineChart<>(xAxis, yAxis);
        chart.setAnimated(false);
        chart.setCreateSymbols(false);
        chart.setTitle("Тренды, загруженные из SQLite");

        for (Map.Entry<String, List<double[]>> e : data.entrySet()) {
            XYChart.Series<Number, Number> series = new XYChart.Series<>();
            series.setName(e.getKey());
            for (double[] pair : e.getValue()) {
                series.getData().add(new XYChart.Data<>(pair[0], pair[1]));
            }
            chart.getData().add(series);
        }

        Scene scene = new Scene(chart, 900, 600);
        stage.setScene(scene);
        stage.show();
    }
}
