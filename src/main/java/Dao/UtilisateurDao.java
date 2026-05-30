package Dao;

import Models.User;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UtilisateurDao {
    private final Connection connection;

    public UtilisateurDao(Connection connection) {
        this.connection = connection;
    }

    public User authenticate(String email, String password) throws SQLException {
        String sql = "SELECT * FROM Utilisateur WHERE email = ? AND mot_de_passe = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setQueryTimeout(5);
            stmt.setString(1, email);
            stmt.setString(2, password);

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new User(
                        rs.getString("id_utilisateur"), // Nouveau champ
                        rs.getString("email"),
                        rs.getString("mot_de_passe"),
                        rs.getString("nom"),
                        rs.getString("role") // Nouveau champ
                );
            }
        }
        return null;
    }

    public List<User> getAllUsers() throws SQLException {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM Utilisateur";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                users.add(new User(
                        rs.getString("id_utilisateur"), // Nouveau champ
                        rs.getString("email"),
                        rs.getString("mot_de_passe"),
                        rs.getString("nom"),
                        rs.getString("role") // Nouveau champ
                ));
            }
        }
        return users;
    }
    public boolean addUser(String id, String email, String password, String nom, String role) throws SQLException {
        String sql = "INSERT INTO utilisateur (id_utilisateur, email, mot_de_passe, nom, role) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, id);
            stmt.setString(2, email);
            stmt.setString(3, password);
            stmt.setString(4, nom);
            stmt.setString(5, role);

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        }
    }
}