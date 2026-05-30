package org.example;

import Dao.*;
import Models.*;
import Utils.*;
import java.util.Date;
import java.sql.SQLException;

public class TestApp {
    public static void main(String[] args) {
        try {
            // Test CRUD Client
            System.out.println("=== TEST CLIENT ===");
            Client client = new Client("CLI001", "Eric NIVASON", "eric@example.com");
            ClientDao.create(client);
            System.out.println("Client créé avec succès!");

            // Test CRUD Voiture
            System.out.println("\n=== TEST VOITURE ===");
            Voiture voiture = new Voiture("VOIT001", "MITSUBISHI", 40000000, 5);
            VoitureDao.create(voiture);
            System.out.println("Voiture créée avec succès!");

            // Test CRUD Achat
            System.out.println("\n=== TEST ACHAT ===");
            Achat achat = new Achat("ACH001", "CLI001", "VOIT001", new Date(), 1);
            AchatDao.create(achat);
            System.out.println("Achat enregistré avec succès! Le stock devrait diminuer automatiquement.");

            // Test génération facture
            System.out.println("\n=== TEST FACTURE ===");
            FactureGenerator.generate(achat, client, voiture, "facture_ACH001.pdf");
            System.out.println("Facture générée: facture_ACH001.pdf");

        } catch (SQLException e) {
            System.err.println("Erreur SQL: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Erreur: " + e.getMessage());
            e.printStackTrace();
        }
    }
}