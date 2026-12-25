package Physics;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import sources.GUI.Controller.NativePhysics;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class NativePhysicsTest {

    private NativePhysics physics;

    @BeforeEach
    void setUp() {
        try {
            physics = new NativePhysics();
        } catch (UnsatisfiedLinkError e) {
            assumeTrue(false,
                    "Нативная библиотека particle_jni не найдена. " +
                            "Запустите с -Djava.library.path=...: " + e.getMessage());
        }
    }

    private double[] force(double mx, double my,
                           double[] sx, double[] sy,
                           double R0, double k, double alpha, int law) {
        return physics.calculateForces(mx, my, sx, sy, R0, k, alpha, law);
    }

    @Test
    void noStaticParticles_givesZeroForce() {
        for (int law = 0; law <= 2; law++) {
            double[] res = force(123, 456,
                    new double[0], new double[0],
                    50, 10, 0.5, law);

            assertEquals(0.0, res[0], 1e-9, "Fx при отсутствии частиц, law=" + law);
            assertEquals(0.0, res[1], 1e-9, "Fy при отсутствии частиц, law=" + law);
        }
    }

    @Test
    void atEquilibriumDistance_forceIsZeroForAllLaws() {
        double R0 = 50.0;

        for (int law = 0; law <= 2; law++) {
            double[] res = force(
                    R0, 0,
                    new double[]{0}, new double[]{0},
                    R0, 10, 0.5, law
            );

            assertEquals(0.0, res[0], 1e-6, "Fx при r=R0, law=" + law);
            assertEquals(0.0, res[1], 1e-6, "Fy при r=R0, law=" + law);
        }
    }

    @Test
    void insideR0_forceIsRepulsiveAwayFromStaticParticle() {
        double R0 = 50.0;
        double x = R0 - 10.0; // расстояние 40 < R0

        for (int law = 0; law <= 2; law++) {
            double[] res = force(
                    x, 0,
                    new double[]{0}, new double[]{0},
                    R0, 10, 0.5, law
            );

            assertTrue(res[0] > 0,
                    "Внутри R0 сила должна отталкивать от частицы в (0,0), law=" + law);
            assertEquals(0.0, res[1], 1e-6);
        }
    }

    @Test
    void outsideR0_forceIsAttractiveTowardStaticParticle() {
        double R0 = 50.0;
        double x = R0 + 10.0; // расстояние 60 > R0

        for (int law = 0; law <= 2; law++) {
            double[] res = force(
                    x, 0,
                    new double[]{0}, new double[]{0},
                    R0, 10, 0.5, law
            );

            assertTrue(res[0] < 0,
                    "Снаружи R0 сила должна притягивать к частице в (0,0), law=" + law);
            assertEquals(0.0, res[1], 1e-6);
        }
    }

    @Test
    void diagonalDirection_isCorrect() {
        double R0 = 50.0;
        double d = 10.0;

        double inside = (R0 - d) / Math.sqrt(2.0);
        double outside = (R0 + d) / Math.sqrt(2.0);

        for (int law = 0; law <= 2; law++) {
            double[] in = force(
                    inside, inside,
                    new double[]{0}, new double[]{0},
                    R0, 10, 0.5, law
            );

            assertTrue(in[0] > 0 && in[1] > 0,
                    "Внутри R0 сила должна быть направлена по +X,+Y, law=" + law);

            double[] out = force(
                    outside, outside,
                    new double[]{0}, new double[]{0},
                    R0, 10, 0.5, law
            );

            assertTrue(out[0] < 0 && out[1] < 0,
                    "Снаружи R0 сила должна быть направлена по -X,-Y, law=" + law);
        }
    }

    @Test
    void twoSymmetricStaticParticles_cancel() {
        double[] sx = {-100, 100};
        double[] sy = {0, 0};

        for (int law = 0; law <= 2; law++) {
            double[] res = force(
                    0, 0,
                    sx, sy,
                    50, 10, 0.5, law
            );

            assertEquals(0.0, res[0], 1e-6,
                    "Симметричные частицы должны компенсировать Fx, law=" + law);
            assertEquals(0.0, res[1], 1e-6,
                    "Симметричные частицы должны компенсировать Fy, law=" + law);
        }
    }

    @Test
    void simpleEulerStep_movesAwayInsideAndTowardOutside() {
        double R0 = 50;
        double k = 10;
        double alpha = 0.5;
        double mass = 1;
        double dt = 0.001;

        for (int law = 0; law <= 2; law++) {
            double x = 40;
            double vx = 0;

            for (int i = 0; i < 100; i++) {
                double[] f = force(
                        x, 0,
                        new double[]{0}, new double[]{0},
                        R0, k, alpha, law
                );
                vx += f[0] / mass * dt;
                x += vx * dt;
            }

            assertTrue(x > 40,
                    "Внутри R0 частица должна удаляться от стационарной, law=" + law);

            x = 60;
            vx = 0;

            for (int i = 0; i < 100; i++) {
                double[] f = force(
                        x, 0,
                        new double[]{0}, new double[]{0},
                        R0, k, alpha, law
                );
                vx += f[0] / mass * dt;
                x += vx * dt;
            }

            assertTrue(x < 60,
                    "Снаружи R0 частица должна притягиваться к стационарной, law=" + law);
        }
    }
}
