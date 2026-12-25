package sources.GUI.Controller;

public class TrendSample {
    public final double time; // время симуляции
    public final double x; // X частицы
    public final double y; // Y частицы
    public final double speed; // модуль скорости
    public final double force; // модуль суммарной силы
    public final double energy; // кинетическая энергия
    public final double minDist; // расстояние до ближайшей стационарной частицы

    public TrendSample(double time, double x, double y, double speed,
                       double force, double energy, double minDist) {
        this.time = time;
        this.x = x;
        this.y = y;
        this.speed = speed;
        this.force = force;
        this.energy = energy;
        this.minDist = minDist;
    }
}
