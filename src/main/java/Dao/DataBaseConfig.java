package Dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DataBaseConfig {
    // Paramètres de connexion - à adapter selon votre installation
    private static final String URL = "jdbc:postgresql://localhost:5432/gestion_vente_voitures";
    private static final String USER = "postgres";
    private static final String PASSWORD = "mitiarj"; // Remplacez par votre mdp

    public static Connection getConnection() {
        try {
            // Chargement du driver PostgreSQL
            Class.forName("org.postgresql.Driver");

            // Établissement de la connexion
            Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("Connexion à la DB réussie !");
            return connection;

        } catch (ClassNotFoundException e) {
            System.err.println("Driver PostgreSQL non trouvé");
            e.printStackTrace();
            return null;
        } catch (SQLException e) {
            System.err.println("Échec de connexion à la DB");
            e.printStackTrace();
            return null;
        }
    }
}