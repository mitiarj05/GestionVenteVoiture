package Dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import Models.Client;

public class ClientDao {
    public static void create(Client client) throws SQLException {
        String sql = "INSERT INTO client (idcli, nom, mail) VALUES (?, ?, ?)";
        try (Connection connection = DataBaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, client.getIdcli());
            statement.setString(2, client.getNom());
            statement.setString(3, client.getMail());
            statement.executeUpdate();
        }
    }

    public static List<Client> readAll() throws SQLException {
        List<Client> clients = new ArrayList<>();
        String sql = "SELECT * FROM client";
        try (Connection connection = DataBaseConfig.getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(sql)) {
            while (result.next()) {
                clients.add(new Client(
                        result.getString("idcli"),
                        result.getString("nom"),
                        result.getString("mail")
                ));
            }
        }
        return clients;
    }

    public static void update(Client client) throws SQLException {
        String sql = "UPDATE client SET nom = ?, mail = ? WHERE idcli = ?";
        try (Connection connection = DataBaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, client.getNom());
            statement.setString(2, client.getMail());
            statement.setString(3, client.getIdcli());
            statement.executeUpdate();
        }
    }

    public static void delete(String idcli) throws SQLException {
        String sql = "DELETE FROM client WHERE idcli = ?";
        try (Connection connection = DataBaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, idcli);
            statement.executeUpdate();
        }
    }

}