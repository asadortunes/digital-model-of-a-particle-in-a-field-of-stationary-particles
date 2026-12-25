package Model;

import javafx.application.Platform;
import javafx.geometry.Point2D;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import sources.GUI.View.Model;

import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class ModelTest {

    private static boolean fxAvailable;

    @BeforeAll
    static void initJavaFx() {
        try {
            CountDownLatch latch = new CountDownLatch(1);
            Platform.startup(latch::countDown);
            fxAvailable = latch.await(5, TimeUnit.SECONDS);
        } catch (IllegalStateException alreadyStarted) {
            fxAvailable = true;
        } catch (Throwable t) {
            fxAvailable = false;
        }
    }

    @BeforeEach
    void assumeFx() {
        assumeTrue(fxAvailable, "JavaFX toolkit недоступен в данной среде");
    }

    private static <T> T onFx(Callable<T> action) throws Exception {
        FutureTask<T> task = new FutureTask<>(action);
        Platform.runLater(task);
        return task.get(5, TimeUnit.SECONDS);
    }

    @Test
    void addDeleteClearPoints_work() throws Exception {
        Model model = onFx(Model::new);

        assertEquals(2, model.getPoints().size(),
                "В конструкторе Model создаются две стартовые частицы");

        onFx(() -> {
            model.addPoint(10, 10);
            return null;
        });
        assertEquals(3, model.getPoints().size());

        onFx(() -> {
            model.deletePoint(10, 10);
            return null;
        });
        assertEquals(2, model.getPoints().size());

        onFx(() -> {
            model.clearPoints();
            return null;
        });
        assertTrue(model.getPoints().isEmpty());
    }

    @Test
    void generateParticles_addsRequestedCountAndStaysInBounds() throws Exception {
        Model model = onFx(Model::new);
        onFx(() -> {
            model.clearPoints();
            model.generateParticles(5);
            return null;
        });

        assertEquals(5, model.getPoints().size());

        for (Point2D p : model.getPoints()) {
            assertTrue(p.getX() >= 50.0 && p.getX() <= model.getWidth() - 50.0,
                    "X сгенерированной частицы вне ожидаемого диапазона: " + p.getX());
            assertTrue(p.getY() >= 50.0 && p.getY() <= model.getHeight(),
                    "Y сгенерированной частицы вне ожидаемого диапазона: " + p.getY());
        }
    }

    @Test
    void resetDynamic_restoresInitialState() throws Exception {
        Model model = onFx(Model::new);

        onFx(() -> {
            model.setDynamicPosition(1, 2);
            model.setVelocity(3, 4);
            model.addTracePoint();
            model.resetDynamic();
            return null;
        });

        assertEquals(350.0, model.getDynamicX(), 1e-12);
        assertEquals(300.0, model.getDynamicY(), 1e-12);
        assertEquals(0.0, model.getVx(), 1e-12);
        assertEquals(0.0, model.getVy(), 1e-12);
    }
}