package sources.GUI.Controller;

import javafx.geometry.Point2D;
import sources.GUI.View.View;
import sources.GUI.View.Model;

public class Controller {
    private Model modelView;
    private View controlView;
    private boolean isAddMode = false;
    private boolean isDeleteMode = false;

    public Controller(Model modelView, View controlView) {
        this.modelView = modelView;
        this.controlView = controlView;

        initHandlers();
        modelView.render(modelView.getPoints());
    }

    private void initHandlers() {
        controlView.btn_create.setOnAction(event -> {
            isAddMode = true;
            setStateControllerElements(true);
        });

        modelView.setOnCanvasClicked((x, y) -> {
            if (isAddMode) {
                modelView.addPoint(x, y);
                modelView.render(modelView.getPoints());

                isAddMode = false;
                setStateControllerElements(false);
            }
        });
    }

    public void setStateControllerElements(boolean state) {
        controlView.getMainPane().setDisable(state);
    }
}