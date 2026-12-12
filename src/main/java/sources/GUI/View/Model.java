package sources.GUI.View;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class Model extends Canvas {

    public Model() {
        super(800, 600);
        draw();
    }

    public void draw() {
        GraphicsContext g = this.getGraphicsContext2D();

        g.setFill(Color.BLACK);
        g.fillRect(0, 0, getWidth(), getHeight());

        g.setFill(Color.BLUE);
        g.fillOval(200, 200, 20, 20);
        g.fillOval(600, 400, 20, 20);
        g.fillOval(400, 100, 20, 20);

        g.setFill(Color.RED);
        g.fillOval(350, 300, 15, 15);

        g.setStroke(Color.YELLOW);
        g.setLineWidth(2);
        g.strokeLine(350, 300, 200, 200);
    }
}