package Controllers;

import Dao.ClientDao;
import Models.Client;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.SQLException;
import java.util.List;
import java.util.*;
import java.util.HashMap;
import java.util.Map;

public class ClientController {
    private final ClientDao dao = new ClientDao();
    private static final Map<String, String> telephoneMap = new HashMap<>();
    public DefaultTableModel getTableModel() {
        String[] columns = {"ID", "Nom", "Email", "Telephone"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        try {
            List<Client> clients = dao.readAll();
            for (Client c : clients) {
                String tel = telephoneMap.get(c.getIdcli());
                model.addRow(new Object[]{c.getIdcli(), c.getNom(), c.getMail(),tel});
            }
        } catch (SQLException e) {
            showError("Erreur de chargement: " + e.getMessage());
        }
        return model;
    }

    public boolean updateClient(Client client) {
        try {
            dao.update(client);
            if (client.getTelephone() != null && !client.getTelephone().isEmpty()) {
                telephoneMap.put(client.getIdcli(), client.getTelephone());
            } else {
                telephoneMap.remove(client.getIdcli());
            }
            return true;
        } catch (SQLException e) {
            showError("Erreur de modification: " + e.getMessage());
            return false;
        }
    }
    public boolean addClient(Client client) {
        try {
            dao.create(client);
            if (client.getTelephone() != null && !client.getTelephone().isEmpty()) {
                telephoneMap.put(client.getIdcli(), client.getTelephone());
            }
            return true;
        } catch (SQLException e) {
            showError("Erreur d'ajout: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteClient(String idcli) {
        try {
            dao.delete(idcli);
            telephoneMap.remove(idcli);
            return true;
        } catch (SQLException e) {
            showError("Erreur de suppression: " + e.getMessage());
            return false;
        }
    }
    public static String getClientTelephone(String clientId) {
        return telephoneMap.get(clientId);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(null, message, "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}