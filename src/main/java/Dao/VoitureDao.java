package Dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import Models.Voiture;

public class VoitureDao {

    // Ajouter une voiture dans la base de données
    public static void create(Voiture voiture) throws SQLException {
        String sql = "INSERT INTO voiture (idvoit, design, prix, nombre) VALUES (?, ?, ?, ?)";
        try (Connection connection = DataBaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, voiture.getIdvoit());
            statement.setString(2, voiture.getDesign());
            statement.setInt(3, voiture.getPrix());
            statement.setInt(4, voiture.getNombre());
            statement.executeUpdate();
        }
    }

    // Lire toutes les voitures
    public static List<Voiture> readAll() throws SQLException {
        List<Voiture> voitures = new ArrayList<>();
        String sql = "SELECT idvoit, design, prix, nombre FROM voiture ORDER BY idvoit";
        try (Connection connection = DataBaseConfig.getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(sql)) {
            while (result.next()) {
                voitures.add(new Voiture(
                        result.getString("idvoit"),
                        result.getString("design"),
                        result.getInt("prix"),
                        result.getInt("nombre")
                ));
            }
        }
        return voitures;
    }

    // Rechercher des voitures par mot-clé (id ou design)
    public static List<Voiture> search(String keyword) throws SQLException {
        List<Voiture> voitures = new ArrayList<>();
        String sql = "SELECT idvoit, design, prix, nombre FROM voiture WHERE idvoit LIKE ? OR design LIKE ? ORDER BY idvoit";
        try (Connection connection = DataBaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            String likeKeyword = "%" + keyword + "%";
            statement.setString(1, likeKeyword);
            statement.setString(2, likeKeyword);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    voitures.add(new Voiture(
                            result.getString("idvoit"),
                            result.getString("design"),
                            result.getInt("prix"),
                            result.getInt("nombre")
                    ));
                }
            }
        }
        return voitures;
    }

    // Mettre à jour une voiture
    public static void update(Voiture voiture) throws SQLException {
        String sql = "UPDATE voiture SET design = ?, prix = ?, nombre = ? WHERE idvoit = ?";
        try (Connection connection = DataBaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, voiture.getDesign());
            statement.setInt(2, voiture.getPrix());
            statement.setInt(3, voiture.getNombre());
            statement.setString(4, voiture.getIdvoit());
            statement.executeUpdate();
        }
    }

    public static void delete(String idvoit) throws SQLException {
        String deleteAchatSql = "DELETE FROM achat WHERE ldvoit = ?";
        String deleteVoitureSql = "DELETE FROM voiture WHERE idvoit = ?";

        try (Connection connection = DataBaseConfig.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement ps1 = connection.prepareStatement(deleteAchatSql);
                 PreparedStatement ps2 = connection.prepareStatement(deleteVoitureSql)) {

                // Supprimer les ventes liées
                ps1.setString(1, idvoit);
                ps1.executeUpdate();

                // Supprimer la voiture
                ps2.setString(1, idvoit);
                int affectedRows = ps2.executeUpdate();

                if (affectedRows == 0) {
                    throw new SQLException("Aucune voiture trouvée avec l'ID: " + idvoit);
                }

                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }


    // Récupérer une voiture par son ID
    public static Voiture findById(String id) throws SQLException {
        String sql = "SELECT idvoit, design, prix, nombre FROM voiture WHERE idvoit = ?";
        try (Connection connection = DataBaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, id);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return new Voiture(
                            result.getString("idvoit"),
                            result.getString("design"),
                            result.getInt("prix"),
                            result.getInt("nombre")
                    );
                }
            }
        }
        return null;
    }

    // Diminuer le stock d'une voiture de manière sécurisée
    public static void decreaseStock(String idvoit, int quantity) throws SQLException {
        String sql = "UPDATE voiture SET nombre = nombre - ? WHERE idvoit = ? AND nombre >= ?";
        try (Connection connection = DataBaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, quantity);
            statement.setString(2, idvoit);
            statement.setInt(3, quantity);
            int updated = statement.executeUpdate();
            if (updated == 0) {
                throw new SQLException("Stock insuffisant ou voiture inexistante.");
            }
        }
    }
}
