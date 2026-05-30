package Controllers;

import Dao.VenteDao;
import Models.Achat;
import Models.Client;
import Models.Voiture;
import Utils.EmailSender;
import Utils.FactureGenerator;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.io.File;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.*;

public class VenteController {
    private final VenteDao dao = new VenteDao();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
    private final VoitureController voitureController = VoitureController.getInstance();

    public VenteController() {
    }

    public boolean confirmerVente(String numAchat) {
        try {
            Achat achat = dao.getAchatById(numAchat);
            if (achat == null) {
                showError("Vente non trouvée.");
                return false;
            }

            // Vérification du stock
            Voiture voiture = dao.getVoitureById(achat.getLdvoit());
            if (voiture == null) {
                showError("Voiture introuvable.");
                return false;
            }

            if (voiture.getNombre() < achat.getQte()) {
                dao.deleteAchat(numAchat);
                showError("Stock insuffisant. Vente annulée.");
                return false;
            }

            // Diminution du stock
            if (!voitureController.diminuerStock(achat.getLdvoit(), achat.getQte())) {
                dao.deleteAchat(numAchat);
                return false;
            }



            // Envoi automatique de la facture par email
            Client client = dao.getClientById(achat.getIdcli());
            String telephone = ClientController.getClientTelephone(client.getIdcli());
            client.setTelephone(telephone);
            if (client != null && client.getMail() != null && !client.getMail().isEmpty()) {
                String filePath = "facture_" + achat.getNumachat() + ".pdf";
                try {
                    FactureGenerator.generate(achat, client, voiture, filePath);

                    String subject = "Votre facture #" + achat.getNumachat();
                    String body = "Bonjour " + client.getNom() + ",\n\n"
                            + "Merci pour votre achat. Veuillez trouver ci-joint votre facture.\n\n"
                            + "Détails :\n"
                            + "- Voiture: " + voiture.getDesign() + "\n"
                            + "- Quantité: " + achat.getQte() + "\n"
                            + "- Date: " + new SimpleDateFormat("dd/MM/yyyy").format(achat.getDate()) + "\n\n"
                            + "Cordialement,\nVotre concessionnaire";

                    EmailSender.sendEmail(client.getMail(), subject, body, filePath);
                } catch (Exception e) {
                    System.err.println("Erreur génération/envoi facture: " + e.getMessage());
                } finally {
                    new File(filePath).delete(); // Suppression après envoi
                }
            }

            return true;
        } catch (SQLException e) {
            showError("Erreur confirmation: " + e.getMessage());
            return false;
        }
    }

    public DefaultTableModel getTableModel() {
        String[] columns = {"N° Vente", "Client", "Voiture", "Date", "Quantité"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        try {
            List<Achat> achats = dao.readAll();
            for (Achat a : achats) {
                model.addRow(new Object[]{
                        a.getNumachat(),
                        getClientInfo(a.getIdcli()),
                        getVoitureInfo(a.getLdvoit()),
                        dateFormat.format(a.getDate()),
                        a.getQte()
                });
            }
        } catch (SQLException e) {
            showError("Erreur de chargement: " + e.getMessage());
        }
        return model;
    }

    public DefaultTableModel getVentesByDate(Date startDate, Date endDate) throws SQLException {
        String[] columns = {"N° Vente", "Client", "Voiture", "Date", "Quantité"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        List<Achat> ventes = dao.getVentesBetweenDates(startDate, endDate);
        for (Achat a : ventes) {
            model.addRow(new Object[]{
                    a.getNumachat(),
                    getClientInfo(a.getIdcli()),
                    getVoitureInfo(a.getLdvoit()),
                    dateFormat.format(a.getDate()),
                    a.getQte()
            });
        }
        return model;
    }

    public List<Voiture> getVoituresNonVenduesOuAvecStockEntreDates(Date startDate, Date endDate) throws SQLException {
        return dao.getUnsoldOrInStockCarsBetweenDates(startDate, endDate);
    }



    public boolean supprimerAchat(String numAchat) {
        try {
            Achat achat = dao.getAchatById(numAchat);
            if (achat == null) {
                showError("La vente n'existe pas.");
                return false;
            }

            // Récupérer la voiture concernée
            Voiture voiture = dao.getVoitureById(achat.getLdvoit());
            if (voiture != null) {
                // Augmenter le stock de la quantité vendue
                voiture.setNombre(voiture.getNombre() + achat.getQte());
                // Mettre à jour la voiture dans la base
                dao.updateVoiture(voiture);
                // Rafraîchir les données des voitures
                VoitureController.getInstance().refreshVoitureData();
            }

            // Supprimer la vente
            return dao.deleteAchat(numAchat);
        } catch (SQLException e) {
            showError("Erreur de suppression : " + e.getMessage());
            return false;
        }
    }

    public boolean enregistrerVente(Achat achat) {
        try {
            dao.insertAchat(achat);
            return true;
        } catch (SQLException e) {
            showError("Erreur lors de l'enregistrement de la vente : " + e.getMessage());
            return false;
        }
    }

    public List<Client> getTousLesClients() {
        try {
            return dao.readAllClients();
        } catch (SQLException e) {
            showError("Erreur de chargement clients : " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public List<Voiture> getToutesLesVoitures() {
        try {
            return dao.readAllVoitures();
        } catch (SQLException e) {
            showError("Erreur de chargement voitures : " + e.getMessage());
            return Collections.emptyList();
        }
    }

    /* ------------------------------------*/

    // Ajouter ces méthodes à la classe VenteController

    /**
     * Modifie un achat existant dans la base de données
     * @param achat L'achat modifié
     * @return true si la modification a réussi
     */
    public boolean modifierAchat(Achat achat) {
        try {
            dao.updateAchat(achat);
            return true;
        } catch (SQLException e) {
            showError("Erreur lors de la modification de l'achat : " + e.getMessage());
            return false;
        }
    }

    /*----------------------------------------*/


    public Map<String, Double> getMonthlyRevenue() {
        try {
            Map<String, double[]> rawData = dao.getMonthlyCumulativeRevenueLast6Months();
            Map<String, Double> monthlyRevenue = new LinkedHashMap<>();
            for (Map.Entry<String, double[]> entry : rawData.entrySet()) {
                monthlyRevenue.put(entry.getKey(), entry.getValue()[0]);
            }
            return monthlyRevenue;
        } catch (SQLException e) {
            showError("Erreur lors du calcul des revenus mensuels : " + e.getMessage());
            return Collections.emptyMap();
        }
    }

    public Achat getAchatById(String numAchat) {
        try {
            return dao.getAchatById(numAchat);
        } catch (SQLException e) {
            showError("Erreur : " + e.getMessage());
            return null;
        }
    }

    public Client getClientById(String idcli) {
        try {
            return dao.getClientById(idcli);
        } catch (SQLException e) {
            showError("Erreur client : " + e.getMessage());
            return null;
        }
    }

    public Voiture getVoitureById(String idvoit) {
        try {
            return dao.getVoitureById(idvoit);
        } catch (SQLException e) {
            showError("Erreur voiture : " + e.getMessage());
            return null;
        }
    }

    private String getClientInfo(String clientId) {
        Client client = getClientById(clientId);
        return client != null ? client.getIdcli() + " - " + client.getNom() : clientId;
    }

    private String getVoitureInfo(String voitureId) {
        Voiture voiture = getVoitureById(voitureId);
        return voiture != null ? voiture.getIdvoit() + " - " + voiture.getDesign() : voitureId;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(null, message, "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}