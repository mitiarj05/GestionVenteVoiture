package org.example;

import Dao.DataBaseConfig;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Main {
    public static void main(String[] args) {
        // Test de connexion
        try (Connection connection = DataBaseConfig.getConnection()) {
            if (connection != null) {
                System.out.println("Connexion établie avec succès!");

                // Exemple: Lister les clients
                String sql = "SELECT * FROM client";
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet result = statement.executeQuery();

                System.out.println("\nListe des clients:");
                while (result.next()) {
                    System.out.println(
                            result.getString("idcli") + " | " +
                                    result.getString("nom") + " | " +
                                    result.getString("mail")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de l'accès à la DB");
            e.printStackTrace();
        }
    }
}