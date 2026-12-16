package sources.GUI.View;

import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class View {
    public final Label variables = new Label("Переменные");
    public final Label L_r0 = new Label("R0");
    public final Label L_k = new Label("k");
    public final Label L_alpha = new Label("α");
    public final Label L_m = new Label("m");
    public final Label L_dt = new Label("dt");
    public final Label laws = new Label("Законы");
    public final Label particleControll = new Label("Управление частицами");
    public final Label visual = new Label("Визуал");
    public final Label trends = new Label("Тренды");

    public final Slider r0 = new Slider(0, 100, 50); // крит радиус
    public final Slider k = new Slider(0, 100, 50); // множитель интенсивности
    public final Slider alpha = new Slider(0, 100, 50); // скорость наростания силы
    public final Slider m = new Slider(0, 100, 50); // масса
    public final Slider dt = new Slider(0, 100, 50); // шаг интегрирования

    public final RadioButton linearLaw = new RadioButton("Линейный закон");
    public final RadioButton sqrLaw = new RadioButton("Квадратичный закон");
    public final RadioButton exponentialLaw = new RadioButton("Экспоненциальный закон");

    public final Button btn_create = new Button("Создать новую стац. частицу");
    public final Button btn_delete = new Button("Удалить частицу");
    public final Button btn_generate = new Button("Сгенерировать частицы");
    public final Button btn_clear = new Button("Очистить поле");

    public final CheckBox btn_showDirection = new CheckBox("Показывать вектора");
    public final CheckBox btn_showTrace = new CheckBox("Показывать след");
    public final CheckBox btn_showRadius = new CheckBox("Показывать радиус R0");

    public final Button btn_showPlots = new Button("Открыть графики");
    public final Button btn_startRecording = new Button("Начать запись");
    public final Button btn_stopRecording = new Button("Остановить запись");
    public final Button btn_uploadDataBase = new Button("Выгрузить тренды в БД");
    public final Button btn_loadDataBase = new Button("Загрузить из БД");

    public final Button btn_start = new Button("Начать симуляцию");
    public final Button btn_pause = new Button("Пауза");
    public final Button btn_stop = new Button("Завершить симуляцию");

    // второе окно
    public final Label labelCount = new Label("Сколько точек сгенерировать? (до 250)");
    public final TextField counts = new TextField();
    public final Button confirm = new Button("Генерировать");
    public final Button cancel = new Button("Отмена");

    VBox mainBox = new VBox();

    public View() {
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
        hbox_for_plotsUpload.getChildren().addAll(btn_showPlots, btn_uploadDataBase, btn_loadDataBase);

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

    public Scene buildGenerateWindow() {
        HBox request = new HBox();
        HBox textFieldCounts = new HBox();
        HBox boxButtons = new HBox(20);

        VBox mainBox = new VBox();

        request.getChildren().add(labelCount);
        request.setPadding(new Insets(0, 0, 10, 0));
        request.setAlignment(Pos.CENTER);

        textFieldCounts.getChildren().add(counts);
        textFieldCounts.setPadding(new Insets(10, 0, 20, 0));
        textFieldCounts.setAlignment(Pos.CENTER);

        boxButtons.getChildren().addAll(confirm, cancel);
        boxButtons.setPadding(new Insets(20, 0, 0, 0));
        boxButtons.setAlignment(Pos.CENTER);

        mainBox.getChildren().addAll(request, textFieldCounts, boxButtons);
        mainBox.setAlignment(Pos.CENTER);

        return new Scene(mainBox, 320, 240);
    }

    public VBox getMainPane() { return this.mainBox; }
}
