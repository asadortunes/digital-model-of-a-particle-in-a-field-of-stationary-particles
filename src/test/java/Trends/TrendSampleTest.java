package Trends;

import org.junit.jupiter.api.Test;

import sources.GUI.Controller.TrendSample;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TrendSampleTest {

    @Test
    void constructorStoresAllFields() {
        TrendSample s = new TrendSample(
                1.5,   // time
                10.0,  // x
                20.0,  // y
                30.0,  // speed
                40.0,  // force
                50.0,  // energy
                60.0   // minDist
        );

        assertEquals(1.5, s.time, 1e-12);
        assertEquals(10.0, s.x, 1e-12);
        assertEquals(20.0, s.y, 1e-12);
        assertEquals(30.0, s.speed, 1e-12);
        assertEquals(40.0, s.force, 1e-12);
        assertEquals(50.0, s.energy, 1e-12);
        assertEquals(60.0, s.minDist, 1e-12);
    }
}
