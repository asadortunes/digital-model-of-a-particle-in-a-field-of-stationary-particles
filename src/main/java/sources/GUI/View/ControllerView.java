package sources.GUI.View;

import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class ControllerView {
    private final Label variables = new Label("Переменные");
    private final Label L_r0 = new Label("R0");
    private final Label L_k = new Label("k");
    private final Label L_alpha = new Label("α");
    private final Label L_m = new Label("m");
    private final Label L_dt = new Label("dt");
    private final Label laws = new Label("Законы");
    private final Label particleControll = new Label("Управление частицами");
    private final Label visual = new Label("Визуал");
    private final Label trends = new Label("Тренды");

    private final Slider r0 = new Slider(0, 100, 50);
    private final Slider k = new Slider(0, 100, 50);
    private final Slider alpha = new Slider(0, 100, 50);
    private final Slider m = new Slider(0, 100, 50);
    private final Slider dt = new Slider(0, 100, 50);

    private final RadioButton linearLaw = new RadioButton("Линейный закон");
    private final RadioButton sqrLaw = new RadioButton("Квадратичный закон");
    private final RadioButton exponentialLaw = new RadioButton("Экспоненциальный закон");

    private final Button btn_create = new Button("Создать новую стац. частицу");
    private final Button btn_delete = new Button("Удалить частицу");
    private final Button btn_generate = new Button("Сгенерировать частицы");
    private final Button btn_clear = new Button("Очистить поле");

    private final CheckBox btn_showDirection = new CheckBox("Показывать вектора");
    private final CheckBox btn_showTrace = new CheckBox("Показывать след");
    private final CheckBox btn_showRadius = new CheckBox("Показывать радиус R0");

    private final Button btn_showPlots = new Button("Открыть графики");
    private final Button btn_startRecording = new Button("Начать запись");
    private final Button btn_stopRecording = new Button("Остановить запись");
    private final Button btn_uploadDataBase = new Button("Выгрузить тренды в БД");

    private final Button btn_start = new Button("Начать симуляцию");
    private final Button btn_pause = new Button("Пауза");
    private final Button btn_stop = new Button("Завершить симуляцию");

    VBox mainBox = new VBox();

    public ControllerView() {
        variables.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        laws.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        particleControll.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        visual.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        trends.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));

        r0.setOrientation(Orientation.VERTICAL);
        k.setOrientation(Orientation.VERTICAL);
        alpha.setOrientation(Orientation.VERTICAL);
        m.setOrientation(Orientation.VERTICAL);
        dt.setOrientation(Orientation.VERTICAL);

        HBox hbox_for_variables = new HBox();
        HBox hbox_for_sliders = new HBox(20);
        HBox hbox_for_slidersLabels = new HBox(25);

        HBox hbox_for_laws = new HBox();
        HBox hbox_for_linearLaw = new HBox();
        HBox hbox_for_sqrLaw = new HBox();
        HBox hbox_for_expLaw = new HBox();

        HBox hbox_for_particleController = new HBox();
        HBox hbox_for_createDelete = new HBox(10);
        HBox hbox_for_generateClear = new HBox(10);

        HBox hbox_for_visual = new HBox();
        HBox hbox_for_vector = new HBox();
        HBox hbox_for_trace = new HBox();
        HBox hbox_for_r0 = new HBox();

        HBox hbox_for_trends = new HBox();
        HBox hbox_for_startStopRecording = new HBox(10);
        HBox hbox_for_plotsUpload = new HBox(10);

        HBox hbox_for_startPauseStop = new HBox(20);

        hbox_for_variables.getChildren().add(variables);
        hbox_for_sliders.getChildren().addAll(r0, k, alpha, m ,dt);
        hbox_for_slidersLabels.getChildren().addAll(L_r0, L_k, L_alpha, L_m, L_dt);

        hbox_for_laws.getChildren().add(laws);
        hbox_for_linearLaw.getChildren().add(linearLaw);
        hbox_for_sqrLaw.getChildren().add(sqrLaw);
        hbox_for_expLaw.getChildren().add(exponentialLaw);

        hbox_for_particleController.getChildren().add(particleControll);
        hbox_for_createDelete.getChildren().addAll(btn_create, btn_delete);
        hbox_for_generateClear.getChildren().addAll(btn_generate, btn_clear);

        hbox_for_visual.getChildren().add(visual);
        hbox_for_vector.getChildren().add(btn_showDirection);
        hbox_for_trace.getChildren().add(btn_showTrace);
        hbox_for_r0.getChildren().add(btn_showRadius);

        hbox_for_trends.getChildren().add(trends);
        hbox_for_startStopRecording.getChildren().addAll(btn_startRecording, btn_stopRecording);
        hbox_for_plotsUpload.getChildren().addAll(btn_showPlots, btn_uploadDataBase);

        hbox_for_startPauseStop.getChildren().addAll(btn_start, btn_pause, btn_stop);

        hbox_for_laws.setPadding(new Insets(10, 0, 0, -10));
        hbox_for_linearLaw.setPadding(new Insets(5, 0, 0, 0));
        hbox_for_sqrLaw.setPadding(new Insets(5, 0, 0, 0));
        hbox_for_expLaw.setPadding(new Insets(5, 0, 0, 0));

        hbox_for_particleController.setPadding(new Insets(10, 0, 0, -10));
        hbox_for_createDelete.setPadding(new Insets(5, 0, 0, 0));
        hbox_for_generateClear.setPadding(new Insets(5, 0, 0, 0));

        hbox_for_visual.setPadding(new Insets(10, 0, 0, -10));
        hbox_for_vector.setPadding(new Insets(5, 0, 0, 0));
        hbox_for_trace.setPadding(new Insets(5, 0, 0, 0));
        hbox_for_r0.setPadding(new Insets(5, 0, 0, 0));

        hbox_for_trends.setPadding(new Insets(10, 0, 0, -10));
        hbox_for_startStopRecording.setPadding(new Insets(5, 0, 0, 0));
        hbox_for_plotsUpload.setPadding(new Insets(5, 0, 0, 0));

        hbox_for_startPauseStop.setPadding(new Insets(20, 0, 0, -10));

        mainBox.setPadding(new Insets(0, 30, 0, 30));
        mainBox.getChildren().addAll(hbox_for_variables, hbox_for_sliders, hbox_for_slidersLabels,
                hbox_for_laws, hbox_for_linearLaw, hbox_for_sqrLaw, hbox_for_expLaw,
                hbox_for_particleController, hbox_for_createDelete, hbox_for_generateClear,
                hbox_for_visual, hbox_for_vector, hbox_for_trace, hbox_for_r0, hbox_for_trends,
                hbox_for_startStopRecording, hbox_for_plotsUpload, hbox_for_startPauseStop);
    }

    public VBox getMainPane() { return this.mainBox; }
}
