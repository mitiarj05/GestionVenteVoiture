package Views;

import Dao.UtilisateurDao;
import Models.User;
import Utils.EmailSender;
import javax.swing.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class MainWindow extends JFrame {
    private static VoiturePanel voiturePanel;
    private static VentePanel ventePanel;
    private UtilisateurDao utilisateurDao;
    private JTabbedPane tabs; // Ajout de la déclaration manquante

    public MainWindow() {
        try {
            // Initialisez la connexion à la base de données
            Connection connection = DriverManager.getConnection(
                    "jdbc:postgresql://localhost:5432/gestion_vente_voitures",
                    "postgres",
                    "mitiarj");

            this.utilisateurDao = new UtilisateurDao(connection);

            setTitle("Gestionnaire de Vente de Voitures");
            setSize(1000, 700);
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setLocationRelativeTo(null);

            showLoginScreen();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                    "Erreur de connexion à la base de données: " + e.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }
    private void showLoginScreen() {
        getContentPane().removeAll();
        add(new LoginPanel(utilisateurDao, this::showMainApp));
        revalidate();
        repaint();
    }

    private void showMainApp() {
        getContentPane().removeAll();

        // Barre de menus
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("Fichier");
        JMenuItem logoutItem = new JMenuItem("Déconnexion");
        logoutItem.addActionListener(e -> {
            EmailSender.setCurrentUser(null);
            showLoginScreen();
        });
        fileMenu.add(logoutItem);
        fileMenu.addSeparator();
        fileMenu.add(new JMenuItem("Quitter"));
        menuBar.add(fileMenu);

        // Menu utilisateur
        JMenu userMenu = new JMenu("Utilisateur");
        JMenuItem userInfoItem = new JMenuItem("Informations");
        userInfoItem.addActionListener(e -> {
            if (EmailSender.getCurrentUser() != null) {
                JOptionPane.showMessageDialog(this,
                        "Connecté en tant que: " + EmailSender.getCurrentUser().getEmail(),
                        "Informations utilisateur",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        });
        userMenu.add(userInfoItem);
        menuBar.add(userMenu);

        setJMenuBar(menuBar);

        // Onglets
        tabs = new JTabbedPane();
        tabs.addTab("Clients", new ClientPanel());
        voiturePanel = new VoiturePanel();
        tabs.addTab("Voitures", voiturePanel);
        ventePanel = new VentePanel();
        tabs.addTab("Ventes", ventePanel);

        add(tabs);
    }

    public static void refreshVoiturePanel() {
        if (voiturePanel != null) {
            voiturePanel.refreshTableData();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainWindow window = new MainWindow();
            window.setVisible(true);
        });
    }
}