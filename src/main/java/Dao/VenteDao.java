package Dao;

import Models.Achat;
import Models.Client;
import Models.Voiture;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class VenteDao {
    private final Connection connection;

    public VenteDao() {
        this.connection = DataBaseConfig.getConnection();
        if (this.connection == null) {
            throw new RuntimeException("Erreur de connexion à la base de données via DataBaseConfig");
        }
    }

    // --- ACHAT ---

    public List<Achat> readAll() throws SQLException {
        List<Achat> achats = new ArrayList<>();
        String sql = "SELECT numachat, idcli, ldvoit, date, qte FROM achat ORDER BY numachat";
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                achats.add(mapAchat(rs));
            }
        }
        return achats;
    }

    public List<Achat> getVentesBetweenDates(java.util.Date startDate, java.util.Date endDate) throws SQLException {
        List<Achat> ventes = new ArrayList<>();
        String sql = "SELECT numachat, idcli, ldvoit, date, qte FROM achat WHERE date BETWEEN ? AND ? ORDER BY date";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setDate(1, new java.sql.Date(startDate.getTime()));
            ps.setDate(2, new java.sql.Date(endDate.getTime()));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ventes.add(mapAchat(rs));
                }
            }
        }
        return ventes;
    }

    public Achat getAchatById(String numAchat) throws SQLException {
        String sql = "SELECT numachat, idcli, ldvoit, date, qte FROM achat WHERE numachat = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, numAchat);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapAchat(rs);
                }
                return null;
            }
        }
    }

    public void insertAchat(Achat achat) throws SQLException {
        String sql = "INSERT INTO achat (numachat, idcli, ldvoit, date, qte) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, achat.getNumachat());
            ps.setString(2, achat.getIdcli());
            ps.setString(3, achat.getLdvoit());
            ps.setDate(4, new java.sql.Date(achat.getDate().getTime()));
            ps.setInt(5, achat.getQte());
            ps.executeUpdate();
        }
    }

    public boolean deleteAchat(String numAchat) throws SQLException {
        String sql = "DELETE FROM achat WHERE numachat = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, numAchat);
            return ps.executeUpdate() > 0;
        }
    }

    // --- VOITURE ---

    public List<Voiture> readAllVoitures() throws SQLException {
        List<Voiture> voitures = new ArrayList<>();
        String sql = "SELECT idvoit, design, prix, nombre FROM voiture ORDER BY idvoit";
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                voitures.add(mapVoiture(rs));
            }
        }
        return voitures;
    }

    public Voiture getVoitureById(String idVoit) throws SQLException {
        String sql = "SELECT idvoit, design, prix, nombre FROM voiture WHERE idvoit = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, idVoit);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapVoiture(rs);
                }
                return null;
            }
        }
    }

    public void updateVoiture(Voiture voiture) throws SQLException {
        String sql = "UPDATE voiture SET design = ?, prix = ?, nombre = ? WHERE idvoit = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, voiture.getDesign());
            ps.setInt(2, voiture.getPrix());
            ps.setInt(3, voiture.getNombre());
            ps.setString(4, voiture.getIdvoit());
            ps.executeUpdate();
        }
    }

    /**
     * Voitures non vendues entre deux dates
     */
    public List<Voiture> getUnsoldCarsBetweenDates(java.util.Date startDate, java.util.Date endDate) throws SQLException {
        List<Voiture> unsold = new ArrayList<>();
        String sql =
                "SELECT v.idvoit, v.design, v.prix, v.nombre " +
                        "FROM voiture v " +
                        "WHERE v.idvoit NOT IN (" +
                        "  SELECT DISTINCT ldvoit FROM achat WHERE date BETWEEN ? AND ?" +
                        ") ORDER BY v.idvoit";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setDate(1, new java.sql.Date(startDate.getTime()));
            ps.setDate(2, new java.sql.Date(endDate.getTime()));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    unsold.add(mapVoiture(rs));
                }
            }
        }
        return unsold;
    }

    // --- CLIENT ---

    public List<Client> readAllClients() throws SQLException {
        List<Client> clients = new ArrayList<>();
        String sql = "SELECT idcli, nom, mail FROM client ORDER BY idcli";
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clients.add(mapClient(rs));
            }
        }
        return clients;
    }

    public Client getClientById(String idCli) throws SQLException {
        String sql = "SELECT idcli, nom, mail FROM client WHERE idcli = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, idCli);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapClient(rs);
                }
                return null;
            }
        }
    }

    // --- RECETTE MENSUELLE CUMULÉE (6 DERNIERS MOIS) ---

    /**
     * Retourne la recette mensuelle totale et cumulée sur les 6 derniers mois
     * @return Map<String, double[]> où la clé est le mois (YYYY-MM),
     *         et la valeur un tableau [recetteMensuelle, recetteCumulee]
     */
    public Map<String, double[]> getMonthlyCumulativeRevenueLast6Months() throws SQLException {
        Map<String, double[]> revenueMap = new LinkedHashMap<>();
        String sql =
                "SELECT " +
                        "  to_char(date_trunc('month', a.date), 'YYYY-MM') AS mois, " +
                        "  SUM(a.qte * v.prix) AS recette_mensuelle, " +
                        "  SUM(SUM(a.qte * v.prix)) OVER (ORDER BY date_trunc('month', a.date)) AS recette_cumulee " +
                        "FROM achat a " +
                        "JOIN voiture v ON a.ldvoit = v.idvoit " +
                        "WHERE a.date >= date_trunc('month', current_date) - INTERVAL '5 months' " +
                        "GROUP BY date_trunc('month', a.date) " +
                        "ORDER BY mois";

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String mois = rs.getString("mois");
                double mensuelle = rs.getDouble("recette_mensuelle");
                double cumulee = rs.getDouble("recette_cumulee");
                revenueMap.put(mois, new double[]{mensuelle, cumulee});
            }
        }
        return revenueMap;
    }

    // --- MAPPING ---

    private Achat mapAchat(ResultSet rs) throws SQLException {
        return new Achat(
                rs.getString("numachat"),
                rs.getString("idcli"),
                rs.getString("ldvoit"),
                new java.util.Date(rs.getDate("date").getTime()),
                rs.getInt("qte")
        );
    }

    private Voiture mapVoiture(ResultSet rs) throws SQLException {
        return new Voiture(
                rs.getString("idvoit"),
                rs.getString("design"),
                rs.getInt("prix"),
                rs.getInt("nombre")
        );
    }

    private Client mapClient(ResultSet rs) throws SQLException {
        return new Client(
                rs.getString("idcli"),
                rs.getString("nom"),
                rs.getString("mail"),
                null
        );
    }

    // Ajouter cette méthode à la classe VenteDao

    /**
     * Met à jour un achat existant
     * @param achat L'achat à mettre à jour
     * @throws SQLException En cas d'erreur SQL
     */
    public void updateAchat(Achat achat) throws SQLException {
        String sql = "UPDATE achat SET idcli = ?, ldvoit = ?, date = ?, qte = ? WHERE numachat = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, achat.getIdcli());
            ps.setString(2, achat.getLdvoit());
            ps.setDate(3, new java.sql.Date(achat.getDate().getTime()));
            ps.setInt(4, achat.getQte());
            ps.setString(5, achat.getNumachat());

            int rowsAffected = ps.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Aucun achat trouvé avec le numéro: " + achat.getNumachat());
            }
        }
    }

    /**
     * Retourne la liste des voitures qui ne sont pas vendues entre deux dates
     * OU qui ont encore du stock (> 0).
     */
    public List<Voiture> getUnsoldOrInStockCarsBetweenDates(java.util.Date startDate, java.util.Date endDate) throws SQLException {
        List<Voiture> result = new ArrayList<>();

        String sql =
                "SELECT DISTINCT v.idvoit, v.design, v.prix, v.nombre " +
                        "FROM voiture v " +
                        "LEFT JOIN achat a ON v.idvoit = a.ldvoit AND a.date BETWEEN ? AND ? " +
                        "WHERE a.ldvoit IS NULL OR v.nombre > 0 " +  // voiture non vendue dans la période OU avec stock > 0
                        "ORDER BY v.idvoit";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setDate(1, new java.sql.Date(startDate.getTime()));
            ps.setDate(2, new java.sql.Date(endDate.getTime()));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapVoiture(rs));
                }
            }
        }
        return result;
    }


}
