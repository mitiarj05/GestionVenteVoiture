package Controllers;

import Dao.VoitureDao;
import Models.Voiture;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class VoitureController {
    private static VoitureController instance;
    private final List<Runnable> refreshCallbacks = new ArrayList<>();
    private final DefaultTableModel tableModel;

    // Constructeur privé pour le pattern Singleton
    private VoitureController() {
        String[] columns = {"ID", "Modèle", "Prix", "Stock"};
        this.tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        refreshData();
    }

    // Méthode statique pour obtenir l'instance unique
    public static synchronized VoitureController getInstance() {
        if (instance == null) {
            instance = new VoitureController();
        }
        return instance;
    }

    public void addRefreshCallback(Runnable callback) {
        refreshCallbacks.add(callback);
    }

    private void notifyRefresh() {
        SwingUtilities.invokeLater(() -> {
            for (Runnable callback : refreshCallbacks) {
                callback.run();
            }
        });
    }

    public DefaultTableModel getTableModel() {
        return tableModel;
    }

    private void refreshData() {
        SwingUtilities.invokeLater(() -> {
            tableModel.setRowCount(0);
            try {
                List<Voiture> voitures = VoitureDao.readAll();
                for (Voiture v : voitures) {
                    tableModel.addRow(new Object[]{
                            v.getIdvoit(),
                            v.getDesign(),
                            String.format("%,d Ar", v.getPrix()),
                            v.getNombre()
                    });
                }
                notifyRefresh();
            } catch (SQLException e) {
                showError("Erreur de chargement: " + e.getMessage());
            }
        });
    }

    public void refreshVoitureData() {
        refreshData();
    }

    public boolean ajouterVoiture(Voiture voiture) {
        try {
            VoitureDao.create(voiture);
            refreshData();
            return true;
        } catch (SQLException e) {
            showError("Erreur d'ajout: " + e.getMessage());
            return false;
        }
    }

    public boolean updateVoiture(Voiture voiture) {
        try {
            VoitureDao.update(voiture);
            refreshData();
            return true;
        } catch (SQLException e) {
            showError("Erreur de modification: " + e.getMessage());
            return false;
        }
    }

    public boolean supprimerVoiture(String id) {
        try {
            VoitureDao.delete(id);
            refreshData();
            return true;
        } catch (SQLException e) {
            showError("Erreur de suppression: " + e.getMessage());
            return false;
        }
    }

    public List<Voiture> rechercherVoitures(String keyword) {
        try {
            return VoitureDao.search(keyword);
        } catch (SQLException e) {
            showError("Erreur de recherche: " + e.getMessage());
            return null;
        }
    }

    public boolean diminuerStock(String idVoiture, int quantiteVendue) {
        try {
            VoitureDao.decreaseStock(idVoiture, quantiteVendue);
            refreshData();
            return true;
        } catch (SQLException e) {
            showError("Erreur lors de la mise à jour du stock : " + e.getMessage());
            return false;
        }
    }

    public Voiture getVoitureById(String idVoiture) {
        try {
            return VoitureDao.findById(idVoiture);
        } catch (SQLException e) {
            showError("Erreur lors de la récupération de la voiture: " + e.getMessage());
            return null;
        }
    }

    private void showError(String message) {
        SwingUtilities.invokeLater(() ->
                JOptionPane.showMessageDialog(null, message, "Erreur", JOptionPane.ERROR_MESSAGE)
        );
    }
}