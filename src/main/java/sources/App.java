package sources;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import sources.GUI.Controller.Controller;
import sources.GUI.View.View;
import sources.GUI.View.Model;

public class App extends Application {

    @Override
    public void start(Stage primaryStage) {
        View controllerView = new View();

        Scene controlScene = new Scene(controllerView.getMainPane(), 420, 700);

        primaryStage.setTitle("Панель управления");
        primaryStage.setScene(controlScene);
        primaryStage.show();


        Model modelView = new Model();

        StackPane modelRoot = new StackPane(modelView);
        Scene modelScene = new Scene(modelRoot, 800, 600);

        Stage modelStage = new Stage();
        modelStage.setTitle("Физическая модель");
        modelStage.setScene(modelScene);
        modelStage.show();

        Controller controller = new Controller(modelView, controllerView, primaryStage);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
