package Trends;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import sources.GUI.Controller.TrendDatabase;
import sources.GUI.Controller.TrendSample;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class TrendDatabaseTest {

    @BeforeEach
    void clearDatabase() throws Exception {
        // Форсируем инициализацию схемы
        TrendDatabase.saveTrends(Collections.emptyList(), Collections.emptySet());

        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:trends.db");
             Statement st = conn.createStatement()) {
            st.executeUpdate("DELETE FROM trend_data");
        }
    }

    @AfterAll
    static void removeDatabaseFile() {
        new File("trends.db").delete();
    }

    @Test
    void saveAndLoadSelectedParameters_roundTrip() throws Exception {
        List<TrendSample> history = Arrays.asList(
                new TrendSample(0.0, 1, 2, 3, 4, 5, 6),
                new TrendSample(1.0, 7, 8, 9, 10, 11, 12)
        );

        Set<String> params = new LinkedHashSet<>(
                Arrays.asList("X", "Скорость", "r ближайшей")
        );

        int saved = TrendDatabase.saveTrends(history, params);
        assertEquals(6, saved, "2 точки * 3 параметра");

        Map<String, List<double[]>> loaded = TrendDatabase.loadTrends(params);

        assertEquals(3, loaded.size());
        assertTrue(loaded.containsKey("X"));
        assertTrue(loaded.containsKey("Скорость"));
        assertTrue(loaded.containsKey("r ближайшей"));

        assertArrayEquals(new double[]{0.0, 1.0}, loaded.get("X").get(0), 1e-9);
        assertArrayEquals(new double[]{1.0, 7.0}, loaded.get("X").get(1), 1e-9);

        assertArrayEquals(new double[]{0.0, 3.0}, loaded.get("Скорость").get(0), 1e-9);
        assertArrayEquals(new double[]{1.0, 9.0}, loaded.get("Скорость").get(1), 1e-9);

        assertArrayEquals(new double[]{0.0, 6.0}, loaded.get("r ближайшей").get(0), 1e-9);
        assertArrayEquals(new double[]{1.0, 12.0}, loaded.get("r ближайшей").get(1), 1e-9);
    }

    @Test
    void loadReturnsOnlyRequestedParameters() throws Exception {
        TrendSample sample = new TrendSample(0.0, 1, 2, 3, 4, 5, 6);

        Set<String> all = new LinkedHashSet<>(Arrays.asList(
                "X", "Y", "Скорость", "Сила", "Кин. энергия", "r ближайшей"
        ));

        assertEquals(6, TrendDatabase.saveTrends(Collections.singletonList(sample), all));

        Map<String, List<double[]>> loaded =
                TrendDatabase.loadTrends(Collections.singleton("Y"));

        assertEquals(1, loaded.size());
        assertTrue(loaded.containsKey("Y"));
        assertArrayEquals(new double[]{0.0, 2.0}, loaded.get("Y").get(0), 1e-9);
    }

    @Test
    void emptyInputs_areHandled() throws Exception {
        assertEquals(0, TrendDatabase.saveTrends(
                Collections.emptyList(),
                Collections.singleton("X")
        ));

        assertTrue(TrendDatabase.loadTrends(Collections.emptySet()).isEmpty());
    }

    @Test
    void allSixParameters_canBeSavedAndLoaded() throws Exception {
        TrendSample sample = new TrendSample(0.0, 1, 2, 3, 4, 5, 6);

        Set<String> all = new LinkedHashSet<>(Arrays.asList(
                "X", "Y", "Скорость", "Сила", "Кин. энергия", "r ближайшей"
        ));

        assertEquals(6, TrendDatabase.saveTrends(Collections.singletonList(sample), all));

        Map<String, List<double[]>> loaded = TrendDatabase.loadTrends(all);

        assertEquals(6, loaded.size());
        assertArrayEquals(new double[]{0.0, 1.0}, loaded.get("X").get(0), 1e-9);
        assertArrayEquals(new double[]{0.0, 2.0}, loaded.get("Y").get(0), 1e-9);
        assertArrayEquals(new double[]{0.0, 3.0}, loaded.get("Скорость").get(0), 1e-9);
        assertArrayEquals(new double[]{0.0, 4.0}, loaded.get("Сила").get(0), 1e-9);
        assertArrayEquals(new double[]{0.0, 5.0}, loaded.get("Кин. энергия").get(0), 1e-9);
        assertArrayEquals(new double[]{0.0, 6.0}, loaded.get("r ближайшей").get(0), 1e-9);
    }
}
