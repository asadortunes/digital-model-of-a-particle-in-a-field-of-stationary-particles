package sources.GUI.Controller;

public class NativePhysics {

    static {
        // Ищет libparticle_jni.so / particle_jni.dll / libparticle_jni.dylib
        System.loadLibrary("particle_jni");
    }

    /**
     * @param movingX   X движущейся частицы
     * @param movingY   Y движущейся частицы
     * @param staticX   X координаты стационарных частиц
     * @param staticY   Y координаты стационарных частиц
     * @param R0        равновесное расстояние
     * @param k         коэффициент силы
     * @param alpha     параметр экспоненты
     * @param lawType   0 — линейный, 1 — квадратичный, 2 — экспоненциальный
     * @return массив из 2 элементов [Fx, Fy]
     */
    public native double[] calculateForces(
            double movingX,
            double movingY,
            double[] staticX,
            double[] staticY,
            double R0,
            double k,
            double alpha,
            int lawType
    );
}