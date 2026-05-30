package Dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

public class StatistiquesDao {
    public static Map<String, Integer> getRecetteParMois() throws SQLException {
        Map<String, Integer> recettes = new HashMap<>();
        String sql = "SELECT TO_CHAR(date, 'YYYY-MM') AS mois, SUM(v.prix * a.qte) AS total " +
                "FROM achat a JOIN voiture v ON a.ldvoit = v.idvoit " +
                "WHERE date >= CURRENT_DATE - INTERVAL '6 months' " +
                "GROUP BY mois ORDER BY mois DESC";

        try (Connection connection = DataBaseConfig.getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(sql)) {
            while (result.next()) {
                recettes.put(result.getString("mois"), result.getInt("total"));
            }
        }
        return recettes;
    }

    public static List<String> getVoituresNonVendues(Date startDate, Date endDate) throws SQLException {
        List<String> voitures = new ArrayList<>();
        String sql = "SELECT v.design FROM voiture v " +
                "WHERE NOT EXISTS (SELECT 1 FROM achat a " +
                "WHERE a.ldvoit = v.idvoit AND a.date BETWEEN ? AND ?)";

        try (Connection connection = DataBaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setDate(1, new java.sql.Date(startDate.getTime()));
            statement.setDate(2, new java.sql.Date(endDate.getTime()));
            ResultSet result = statement.executeQuery();
            while (result.next()) {
                voitures.add(result.getString("design"));
            }
        }
        return voitures;
    }
}