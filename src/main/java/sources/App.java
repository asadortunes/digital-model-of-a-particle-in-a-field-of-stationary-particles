package sources;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import sources.GUI.View.ControllerView;
import sources.GUI.View.Model;

public class App extends Application {
    @Override
    public void start(Stage primaryStage) {
        Model model = new Model();
        ControllerView view = new ControllerView();

        StackPane root = new StackPane(view.getMainPane());
        Scene scene = new Scene(root, 800, 600);

        primaryStage.setTitle("Цифровая модель частицы в поле стационарных частиц");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
