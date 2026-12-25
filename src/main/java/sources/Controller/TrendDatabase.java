package sources.GUI.Controller;

import java.io.File;
import java.sql.*;
import java.util.*;

public class TrendDatabase {
    private static final String DB_URL = "jdbc:sqlite:trends.db";
    private static boolean initialized = false;

    static {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("SQLite JDBC драйвер не найден", e);
        }
    }

    private static synchronized void ensureInitialized() throws SQLException {
        if (initialized) return;

        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement st = conn.createStatement()) {

            st.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS trend_data (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                            "param_name TEXT NOT NULL, " +
                            "time REAL NOT NULL, " +
                            "value REAL NOT NULL)"
            );

            st.executeUpdate(
                    "CREATE INDEX IF NOT EXISTS idx_trend_data_param_time " +
                            "ON trend_data(param_name, time)"
            );
        }
        initialized = true;
    }

    public static int saveTrends(List<TrendSample> history, Set<String> params) throws SQLException {
        ensureInitialized();
        if (history == null || history.isEmpty() || params == null || params.isEmpty()) {
            return 0;
        }

        String sql = "INSERT INTO trend_data(param_name, time, value) VALUES (?, ?, ?)";
        int inserted = 0;

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            conn.setAutoCommit(false);

            for (TrendSample s : history) {
                if (params.contains("X")) {
                    ps.setString(1, "X");
                    ps.setDouble(2, s.time);
                    ps.setDouble(3, s.x);
                    ps.addBatch();
                    inserted++;
                }
                if (params.contains("Y")) {
                    ps.setString(1, "Y");
                    ps.setDouble(2, s.time);
                    ps.setDouble(3, s.y);
                    ps.addBatch();
                    inserted++;
                }
                if (params.contains("Скорость")) {
                    ps.setString(1, "Скорость");
                    ps.setDouble(2, s.time);
                    ps.setDouble(3, s.speed);
                    ps.addBatch();
                    inserted++;
                }
                if (params.contains("Сила")) {
                    ps.setString(1, "Сила");
                    ps.setDouble(2, s.time);
                    ps.setDouble(3, s.force);
                    ps.addBatch();
                    inserted++;
                }
                if (params.contains("Кин. энергия")) {
                    ps.setString(1, "Кин. энергия");
                    ps.setDouble(2, s.time);
                    ps.setDouble(3, s.energy);
                    ps.addBatch();
                    inserted++;
                }
                if (params.contains("r ближайшей")) {
                    ps.setString(1, "r ближайшей");
                    ps.setDouble(2, s.time);
                    ps.setDouble(3, s.minDist);
                    ps.addBatch();
                    inserted++;
                }
            }

            ps.executeBatch();
            conn.commit();
        }

        return inserted;
    }

    public static Map<String, List<double[]>> loadTrends(Set<String> params) throws SQLException {
        ensureInitialized();
        Map<String, List<double[]>> result = new LinkedHashMap<>();
        if (params == null || params.isEmpty()) return result;

        String sql = "SELECT param_name, time, value FROM trend_data ORDER BY param_name, time";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                String name = rs.getString("param_name");
                if (!params.contains(name)) continue;

                double time = rs.getDouble("time");
                double value = rs.getDouble("value");

                result.computeIfAbsent(name, k -> new ArrayList<>())
                        .add(new double[]{time, value});
            }
        }

        return result;
    }

    public static String getDatabasePath() {
        return new File("trends.db").getAbsolutePath();
    }
}
