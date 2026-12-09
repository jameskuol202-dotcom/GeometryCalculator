package model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class HistoryRepository {

    private static final String URL = "jdbc:mysql://localhost:3306/geometry_db?serverTimezone=Asia/Jakarta";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void save(CalculationRecord record) throws SQLException {
        Shape shape = record.getShape();
        String sql = "INSERT INTO calculation_history (calc_time, shape_name, area_value, perimeter_value, description) " +
                     "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, record.getTime());
            stmt.setString(2, shape.getName());
            stmt.setString(3, shape.formatValue(shape.area()));
            stmt.setString(4, shape.formatValue(shape.perimeter()));
            stmt.setString(5, record.describe());
            stmt.executeUpdate();
        }
    }

    public static List<String[]> findAll() throws SQLException {
        String sql = "SELECT calc_time, shape_name, area_value, perimeter_value FROM calculation_history ORDER BY id DESC";
        List<String[]> rows = new ArrayList<>();

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                rows.add(new String[]{
                        rs.getString("calc_time"),
                        rs.getString("shape_name"),
                        rs.getString("area_value"),
                        rs.getString("perimeter_value")
                });
            }
        }
        return rows;
    }

    public static void clearAll() throws SQLException {
        String sql = "DELETE FROM calculation_history";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.executeUpdate();
        }
    }
}
