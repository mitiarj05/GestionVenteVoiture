package Dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import Models.Achat;

public class AchatDao {
    public static void create(Achat achat) throws SQLException {
        String sql = "INSERT INTO achat (numachat, idcli, ldvoit, date, qte) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = DataBaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, achat.getNumachat());
            statement.setString(2, achat.getIdcli());
            statement.setString(3, achat.getLdvoit());
            statement.setDate(4, new java.sql.Date(achat.getDate().getTime()));
            statement.setInt(5, achat.getQte());
            statement.executeUpdate();
        }
    }

    public static List<Achat> readAll() throws SQLException {
        List<Achat> achats = new ArrayList<>();
        String sql = "SELECT * FROM achat";
        try (Connection connection = DataBaseConfig.getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(sql)) {
            while (result.next()) {
                achats.add(new Achat(
                        result.getString("numachat"),
                        result.getString("idcli"),
                        result.getString("ldvoit"),
                        result.getDate("date"),
                        result.getInt("qte")
                ));
            }
        }
        return achats;
    }

    public static List<Achat> getByDateRange(Date startDate, Date endDate) throws SQLException {
        List<Achat> achats = new ArrayList<>();
        String sql = "SELECT * FROM achat WHERE date BETWEEN ? AND ?";
        try (Connection connection = DataBaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setDate(1, new java.sql.Date(startDate.getTime()));
            statement.setDate(2, new java.sql.Date(endDate.getTime()));
            ResultSet result = statement.executeQuery();
            while (result.next()) {
                achats.add(new Achat(
                        result.getString("numachat"),
                        result.getString("idcli"),
                        result.getString("ldvoit"),
                        result.getDate("date"),
                        result.getInt("qte")
                ));
            }
        }
        return achats;
    }

    public static void delete(String numachat) throws SQLException {
        String sql = "DELETE FROM achat WHERE numachat = ?";
        try (Connection connection = DataBaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, numachat);
            statement.executeUpdate();
        }
    }
}