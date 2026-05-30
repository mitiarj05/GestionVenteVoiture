package Views;

import Controllers.VenteController;
import Controllers.VoitureController;
import Controllers.ClientController;
import Models.Achat;
import Models.Client;
import Models.Voiture;
import Utils.FactureGenerator;
import Utils.EmailSender;
import Models.User;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.awt.Desktop;
import java.awt.event.ActionEvent;
import java.io.File;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.labels.ItemLabelAnchor;
import org.jfree.chart.labels.ItemLabelPosition;
import org.jfree.chart.labels.StandardCategoryItemLabelGenerator;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import org.jfree.chart.ui.TextAnchor;
import org.jfree.chart.axis.CategoryLabelPositions;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.stream.Collectors;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import Dao.VenteDao;

public class VentePanel extends JPanel {
    private final VenteController controller = new VenteController();
    private final VoitureController voitureController = VoitureController.getInstance();
    private JTable table;
    private JSpinner startDateSpinner;
    private JSpinner endDateSpinner;

    public VentePanel() {
        voitureController.addRefreshCallback(this::reloadTable);
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(15, 15, 15, 15));
        setBackground(new Color(245, 245, 245));

        // Ajout du logo vente et titre en haut du panel
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        headerPanel.setBackground(new Color(245, 245, 245));
        headerPanel.setBorder(new EmptyBorder(0, 0, 10, 0));

        // Chargement de l'image
        ImageIcon venteIcon = new ImageIcon("D:/ENI/ENI L2/Java/Projet/Voiture/Voiture/src/main/java/icons/vente1.png");
        // Redimensionnement de l'image si nécessaire
        Image image = venteIcon.getImage().getScaledInstance(40, 40, Image.SCALE_SMOOTH);
        venteIcon = new ImageIcon(image);

        JLabel iconLabel = new JLabel(venteIcon);
        JLabel titleLabel = new JLabel("Gestion des Ventes");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(new Color(52, 73, 94));

        headerPanel.add(iconLabel);
        headerPanel.add(titleLabel);

        add(headerPanel, BorderLayout.NORTH);

        initFilterPanel();
        initTable();
        initButtons();
    }

    private void initTable() {
        table = new JTable(controller.getTableModel()) {
            @Override
            public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
                Component c = super.prepareRenderer(renderer, row, column);
                if (!isRowSelected(row)) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 248, 248));
                }
                c.setForeground(Color.BLACK);
                return c;
            }
        };

        // Style du tableau
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setRowHeight(35);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(new Color(52, 152, 219));
        table.setSelectionForeground(Color.WHITE);
        table.setGridColor(new Color(230, 230, 230));
        table.setShowGrid(true);
        table.setIntercellSpacing(new Dimension(0, 1));

        // Style de l'en-tête
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setBackground(new Color(52, 73, 94));
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(header.getWidth(), 40));

        // Centrer le texte dans les cellules
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setViewportBorder(BorderFactory.createEmptyBorder());
        add(scrollPane, BorderLayout.CENTER);
    }

    private void initFilterPanel() {
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        filterPanel.setBackground(new Color(245, 245, 245));
        filterPanel.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 1, 0, new Color(220, 220, 220)),
                new EmptyBorder(0, 0, 10, 0)
        ));

        // Configuration des spinners de date
        startDateSpinner = new JSpinner(new SpinnerDateModel());
        startDateSpinner.setEditor(new JSpinner.DateEditor(startDateSpinner, "dd/MM/yyyy"));
        styleSpinner(startDateSpinner);

        endDateSpinner = new JSpinner(new SpinnerDateModel());
        endDateSpinner.setEditor(new JSpinner.DateEditor(endDateSpinner, "dd/MM/yyyy"));
        styleSpinner(endDateSpinner);

        // Boutons de filtrage
        JButton filterButton = createStyledButton("Voitures vendues", new Color(68, 103, 173), 14);
        filterButton.addActionListener(e -> filterByDate());

        JButton filterUnsoldButton = createStyledButton("Voitures non vendues", new Color(68, 103, 173), 14);
        filterUnsoldButton.addActionListener(e -> filterUnsoldCarsByDate());

        JButton resetButton = createStyledButton("Réinitialiser", new Color(179, 56, 45), 14);
        resetButton.addActionListener(e -> resetFilter());

        filterPanel.add(createStyledLabel("Du:"));
        filterPanel.add(startDateSpinner);
        filterPanel.add(createStyledLabel("Au:"));
        filterPanel.add(endDateSpinner);
        filterPanel.add(filterButton);
        filterPanel.add(filterUnsoldButton);
        filterPanel.add(resetButton);

        add(filterPanel, BorderLayout.NORTH);
    }

    private void styleSpinner(JSpinner spinner) {
        JSpinner.DefaultEditor editor = (JSpinner.DefaultEditor) spinner.getEditor();
        editor.getTextField().setFont(new Font("Segoe UI", Font.PLAIN, 14));
        editor.getTextField().setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
    }

    private void initButtons() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(new Color(245, 245, 245));

        // Boutons principaux
        JButton newSaleButton = createStyledButton("Nouvelle Vente", new Color(25, 140, 73), 14);
        newSaleButton.addActionListener(this::showSaleDialog);

        JButton editButton = createStyledButton("Modifier", new Color(68, 103, 173), 14);
        editButton.addActionListener(e -> editSelectedSale());

        JButton deleteButton = createStyledButton("Supprimer", new Color(189, 65, 54), 14);
        deleteButton.addActionListener(this::deleteSelectedSale);

        JButton printButton = createStyledButton("Imprimer", new Color(68, 103, 173), 14);
        printButton.addActionListener(this::printInvoice);

        JButton emailButton = createStyledButton("Envoyer Email", new Color(68, 103, 173), 14);
        emailButton.addActionListener(e -> sendInvoiceByEmail());

        JButton revenueButton = createStyledButton("Recette 6 mois", new Color(68, 103, 173), 14);
        revenueButton.addActionListener(e -> showMonthlyRevenue());

        buttonPanel.add(newSaleButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(printButton);
        buttonPanel.add(emailButton);
        buttonPanel.add(revenueButton);

        add(buttonPanel, BorderLayout.SOUTH);
    }

    private JButton createStyledButton(String text, Color bgColor, int fontSize) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, fontSize));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bgColor.darker(), 1),
                BorderFactory.createEmptyBorder(8, 20, 8, 20)
        ));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor.brighter());
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });

        return button;
    }

    private JLabel createStyledLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        return label;
    }

    private void reloadTable() {
        SwingUtilities.invokeLater(() -> table.setModel(controller.getTableModel()));
    }

    private void showMonthlyRevenue() {
        try {
            Map<String, Double> revenueMap = controller.getMonthlyRevenue();

            // Tri des données par date (du plus ancien au plus récent)
            List<Map.Entry<String, Double>> sortedEntries = revenueMap.entrySet().stream()
                    .sorted(Map.Entry.comparingByKey())
                    .collect(Collectors.toList());

            // Création du dataset (limité aux 6 derniers mois)
            DefaultCategoryDataset dataset = new DefaultCategoryDataset();
            sortedEntries.stream()
                    .skip(Math.max(0, sortedEntries.size() - 6)) // Prendre les 6 derniers
                    .forEach(entry -> dataset.addValue(entry.getValue(), "Recette", entry.getKey()));

            // Création du graphique avec des paramètres améliorés
            JFreeChart chart = ChartFactory.createBarChart(
                    null, // Pas de titre principal (nous l'ajouterons dans le panneau)
                    null, // Libellé de l'axe X (nous le personnaliserons)
                    "Montant (Ar)",
                    dataset,
                    PlotOrientation.VERTICAL,
                    false, // Pas de légende (inutile pour un seul jeu de données)
                    true,  // Tooltips
                    false
            );

            // Personnalisation avancée du graphique
            chart.setBackgroundPaint(Color.WHITE);

            CategoryPlot plot = chart.getCategoryPlot();
            plot.setBackgroundPaint(Color.WHITE);
            plot.setRangeGridlinePaint(new Color(220, 220, 220));
            plot.setDomainGridlinePaint(new Color(220, 220, 220));
            plot.setOutlineVisible(false);

            // Personnalisation des barres
            BarRenderer renderer = (BarRenderer) plot.getRenderer();
            renderer.setSeriesPaint(0, new Color(75, 123, 236)); // Couleur bleue moderne
            renderer.setShadowVisible(false);
            renderer.setBarPainter(new StandardBarPainter());
            renderer.setDrawBarOutline(false);
            renderer.setDefaultItemLabelsVisible(true);
            renderer.setDefaultItemLabelGenerator(new StandardCategoryItemLabelGenerator("{2}",
                    new DecimalFormat("#,##0.00 Ar")));
            renderer.setDefaultItemLabelFont(new Font("SansSerif", Font.PLAIN, 10));
            renderer.setDefaultItemLabelPaint(Color.DARK_GRAY);
            renderer.setDefaultPositiveItemLabelPosition(new ItemLabelPosition(
                    ItemLabelAnchor.OUTSIDE12, TextAnchor.TOP_CENTER));

            // Personnalisation des axes
            CategoryAxis domainAxis = plot.getDomainAxis();
            domainAxis.setCategoryLabelPositions(CategoryLabelPositions.UP_45); // Étiquettes inclinées
            domainAxis.setTickLabelFont(new Font("SansSerif", Font.PLAIN, 10));

            if (plot.getRangeAxis() instanceof NumberAxis) {
                NumberAxis rangeAxis = (NumberAxis) plot.getRangeAxis();
                rangeAxis.setTickLabelFont(new Font("SansSerif", Font.PLAIN, 10));
                rangeAxis.setNumberFormatOverride(new DecimalFormat("#,##0.00 Ar"));
                // Définir la valeur minimale à 0
                rangeAxis.setLowerBound(0);  // <-- Ajoutez cette ligne

                // Optionnel: définir une marge en haut
            }

            // Création du panneau de graphique avec des marges
            ChartPanel chartPanel = new ChartPanel(chart) {
                @Override
                public Dimension getPreferredSize() {
                    return new Dimension(600, 400);
                }
            };
            chartPanel.setBackground(Color.WHITE);
            chartPanel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createEmptyBorder(15, 15, 15, 15),
                    BorderFactory.createLineBorder(new Color(230, 230, 230))
            ));

            // Création de la fenêtre de dialogue
            JDialog dialog = new JDialog();
            dialog.setTitle("Statistiques des recettes mensuelles");
            dialog.setLayout(new BorderLayout());

            // En-tête avec titre
            JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            headerPanel.setBorder(new EmptyBorder(10, 15, 10, 15));
            headerPanel.setBackground(Color.WHITE);

            JLabel titleLabel = new JLabel("Recettes des 6 derniers mois");
            titleLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
            titleLabel.setForeground(new Color(60, 60, 60));
            headerPanel.add(titleLabel);

            // Panel principal avec tableau et graphique
            JPanel mainPanel = new JPanel(new BorderLayout(15, 0));
            mainPanel.setBorder(new EmptyBorder(0, 15, 15, 15));
            mainPanel.setBackground(Color.WHITE);

            // Tableau des données sous forme de JTable pour plus de professionnalisme
            String[] columnNames = {"Mois", "Montant"};
            DefaultTableModel model = new DefaultTableModel(columnNames, 0);

            NumberFormat format = NumberFormat.getNumberInstance();
            format.setMinimumFractionDigits(2);
            format.setMaximumFractionDigits(2);

            for (Map.Entry<String, Double> entry : sortedEntries) {
                model.addRow(new Object[]{
                        entry.getKey(),
                        String.format("%,.2f Ar", entry.getValue())
                });
            }

            JTable table = new JTable(model);
            table.setFont(new Font("SansSerif", Font.PLAIN, 12));
            table.setRowHeight(25);
            table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
            table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable table, Object value,
                                                               boolean isSelected, boolean hasFocus, int row, int column) {
                    Component c = super.getTableCellRendererComponent(table, value,
                            isSelected, hasFocus, row, column);
                    if (column == 1) {
                        ((JLabel)c).setHorizontalAlignment(SwingConstants.RIGHT);
                    }
                    return c;
                }
            });

            JScrollPane tableScrollPane = new JScrollPane(table);
            tableScrollPane.setPreferredSize(new Dimension(250, 0));
            tableScrollPane.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createEmptyBorder(0, 0, 0, 0),
                    BorderFactory.createLineBorder(new Color(230, 230, 230))
            ));

            // Ajout des composants
            mainPanel.add(tableScrollPane, BorderLayout.WEST);
            mainPanel.add(chartPanel, BorderLayout.CENTER);

            dialog.add(headerPanel, BorderLayout.NORTH);
            dialog.add(mainPanel, BorderLayout.CENTER);

            dialog.pack();
            dialog.setLocationRelativeTo(this);
            dialog.setMinimumSize(new Dimension(900, 500));
            dialog.setVisible(true);

        } catch (Exception ex) {
            showError("Erreur lors de la récupération des statistiques : " + ex.getMessage());
            ex.printStackTrace();
        }
    }
    private void sendInvoiceByEmail() {
        User currentUser = EmailSender.getCurrentUser();
        if (currentUser == null) {
            showError("Veuillez vous connecter pour envoyer des emails");
            return;
        }

        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Veuillez sélectionner une vente");
            return;
        }

        String numAchat = (String) table.getValueAt(selectedRow, 0);

        Frame parentFrame = (Frame) SwingUtilities.getWindowAncestor(this);
        JDialog loadingDialog = createLoadingDialog(parentFrame, "Envoi de l'email en cours...");

        new Thread(() -> {
            try {
                SwingUtilities.invokeLater(() -> loadingDialog.setVisible(true));

                Achat achat = controller.getAchatById(numAchat);
                if (achat == null) {
                    throw new Exception("Vente non trouvée");
                }

                Client client = controller.getClientById(achat.getIdcli());
                String telephone = ClientController.getClientTelephone(client.getIdcli());
                client.setTelephone(telephone);
                if (client == null || client.getMail() == null || client.getMail().isEmpty()) {
                    throw new Exception("Le client n'a pas d'email valide enregistré");
                }

                Voiture voiture = controller.getVoitureById(achat.getLdvoit());
                String fileName = "facture_" + numAchat + ".pdf";
                FactureGenerator.generate(achat, client, voiture, fileName);

                String subject = "Facture #" + numAchat + " - Votre achat chez nous";
                String body = buildEmailBody(client, achat, voiture);
                body += "\n\nEnvoyé par: " + currentUser.getNom() + " (" + currentUser.getEmail() + ")";

                EmailSender.sendEmail(client.getMail(), subject, body, fileName);

                SwingUtilities.invokeLater(() -> showSuccess("Facture envoyée à " + client.getMail() + " depuis " + currentUser.getEmail()));

                new File(fileName).delete();
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> showError("Erreur d'envoi : " + ex.getMessage()));
            } finally {
                SwingUtilities.invokeLater(loadingDialog::dispose);
            }
        }).start();
    }

    private String buildEmailBody(Client client, Achat achat, Voiture voiture) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
        return String.format(
                "Bonjour %s,\n\n" +
                        "Merci pour votre achat. Voici le récapitulatif :\n\n" +
                        "• Référence : %s\n" +
                        "• Date : %s\n" +
                        "• Véhicule : %s\n" +
                        "• Quantité : %d\n" +
                        "• Téléphone : %s\n\n" +
                        "Veuillez trouver la facture en pièce jointe.\n\n" +
                        "Cordialement,\nVotre concessionnaire",
                client.getNom(),
                achat.getNumachat(),
                dateFormat.format(achat.getDate()),
                voiture.getDesign(),
                achat.getQte(),
                client.getTelephone() != null ? client.getTelephone() : "Non renseigné"
        );
    }

    private void deleteSelectedSale(ActionEvent e) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Veuillez sélectionner une vente à supprimer");
            return;
        }

        String numAchat = (String) table.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Confirmez-vous la suppression de la vente " + numAchat + "?\n" +
                        "Cette action est irréversible et mettra à jour le stock.",
                "Confirmation",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                if (controller.supprimerAchat(numAchat)) {
                    reloadTable();
                    MainWindow.refreshVoiturePanel();
                    showSuccess("Vente supprimée avec succès");
                }
            } catch (Exception ex) {
                showError("Erreur lors de la suppression : " + ex.getMessage());
            }
        }
    }

    private void editSelectedSale() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Veuillez sélectionner une vente à modifier");
            return;
        }

        String numAchat = (String) table.getValueAt(selectedRow, 0);

        try {
            Achat achat = controller.getAchatById(numAchat);
            if (achat == null) {
                showError("Vente non trouvée");
                return;
            }

            JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Modifier Vente", true);
            dialog.setLayout(new BorderLayout());
            dialog.setMinimumSize(new Dimension(500, 400));
            dialog.getContentPane().setBackground(Color.WHITE);

            JPanel formPanel = new JPanel(new GridBagLayout());
            formPanel.setBackground(Color.WHITE);
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(10, 10, 10, 10);
            gbc.anchor = GridBagConstraints.WEST;
            gbc.fill = GridBagConstraints.HORIZONTAL;

            // Champs
            JTextField saleIdField = createStyledTextField(achat.getNumachat());
            saleIdField.setEditable(false);

            JComboBox<String> clientCombo = new JComboBox<>();
            clientCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            for (Client client : controller.getTousLesClients()) {
                String item = client.getIdcli() + " - " + client.getNom();
                clientCombo.addItem(item);
                if (client.getIdcli().equals(achat.getIdcli())) clientCombo.setSelectedItem(item);
            }

            JComboBox<String> voitureCombo = new JComboBox<>();
            voitureCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            for (Voiture voiture : controller.getToutesLesVoitures()) {
                String item = voiture.getIdvoit() + " - " + voiture.getDesign() + " (Stock: " + voiture.getNombre() + ")";
                voitureCombo.addItem(item);
                if (voiture.getIdvoit().equals(achat.getLdvoit())) voitureCombo.setSelectedItem(item);
            }

            JTextField quantityField = createStyledTextField(String.valueOf(achat.getQte()));
            JLabel stockWarningLabel = new JLabel("");
            stockWarningLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));

            JSpinner dateSpinner = new JSpinner(new SpinnerDateModel());
            dateSpinner.setEditor(new JSpinner.DateEditor(dateSpinner, "dd/MM/yyyy"));
            dateSpinner.setValue(achat.getDate());
            styleSpinner(dateSpinner);

            // Listener pour vérifier le stock en temps réel
            ActionListener stockChecker = e -> updateStockWarning(voitureCombo, quantityField, stockWarningLabel, achat);
            voitureCombo.addActionListener(stockChecker);
            quantityField.addKeyListener(new KeyAdapter() {
                @Override
                public void keyReleased(KeyEvent e) {
                    updateStockWarning(voitureCombo, quantityField, stockWarningLabel, achat);
                }
            });

            addFormRow(formPanel, gbc, "N° Vente:", saleIdField);
            addFormRow(formPanel, gbc, "Client:", clientCombo);
            addFormRow(formPanel, gbc, "Voiture:", voitureCombo);
            addFormRow(formPanel, gbc, "Quantité:", quantityField);

            // Ajouter le label d'avertissement
            gbc.gridx = 1;
            gbc.gridy++;
            formPanel.add(stockWarningLabel, gbc);

            addFormRow(formPanel, gbc, "Date:", dateSpinner);

            // Vérification initiale du stock
            updateStockWarning(voitureCombo, quantityField, stockWarningLabel, achat);

            // Bouton enregistrer
            JButton saveButton = createStyledButton("Mettre à jour", new Color(68, 103, 173), 14);
            saveButton.addActionListener(ev -> {
                try {
                    int qte = validateQuantity(quantityField.getText().trim());
                    String clientId = validateSelection(clientCombo, "client");
                    String voitureId = validateSelection(voitureCombo, "voiture");
                    Date date = ((SpinnerDateModel) dateSpinner.getModel()).getDate();

                    // Vérification du stock avant modification
                    if (!verifierStockPourModification(achat, voitureId, qte)) {
                        return;
                    }

                    // Confirmation de la modification
                    String message = "<html><body style='width: 300px;'>" +
                            "<h3>Confirmez-vous cette modification?</h3>" +
                            "<p><b>Ancienne configuration:</b><br>" +
                            "• Client: " + achat.getIdcli() + "<br>" +
                            "• Voiture: " + achat.getLdvoit() + "<br>" +
                            "• Quantité: " + achat.getQte() + "</p>" +
                            "<p><b>Nouvelle configuration:</b><br>" +
                            "• Client: " + clientId + "<br>" +
                            "• Voiture: " + voitureId + "<br>" +
                            "• Quantité: " + qte + "</p></body></html>";

                    int confirm = JOptionPane.showConfirmDialog(dialog, message,
                            "Confirmation de modification", JOptionPane.YES_NO_OPTION);

                    if (confirm == JOptionPane.YES_OPTION) {
                        // Effectuer la modification avec gestion du stock
                        if (modifierVenteAvecStock(achat, clientId, voitureId, qte, date)) {
                            reloadTable();
                            MainWindow.refreshVoiturePanel();
                            dialog.dispose();
                            showSuccess("Vente modifiée avec succès");
                        }
                    }

                } catch (Exception ex) {
                    showError("Erreur : " + ex.getMessage());
                }
            });

            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            buttonPanel.setBackground(Color.WHITE);
            buttonPanel.add(saveButton);

            dialog.add(formPanel, BorderLayout.CENTER);
            dialog.add(buttonPanel, BorderLayout.SOUTH);
            dialog.pack();
            dialog.setLocationRelativeTo(this);
            dialog.setVisible(true);

        } catch (Exception ex) {
            showError("Erreur de modification : " + ex.getMessage());
        }
    }

    private void updateStockWarning(JComboBox<String> voitureCombo, JTextField quantityField,
                                    JLabel warningLabel, Achat achatOriginal) {
        try {
            String selectedVoiture = (String) voitureCombo.getSelectedItem();
            String quantityText = quantityField.getText().trim();

            if (selectedVoiture == null || quantityText.isEmpty()) {
                warningLabel.setText("");
                return;
            }

            String voitureId = selectedVoiture.split(" - ")[0];
            int newQuantity = Integer.parseInt(quantityText);

            Voiture voiture = controller.getVoitureById(voitureId);
            if (voiture == null) {
                warningLabel.setText("Voiture non trouvée");
                return;
            }

            int stockDisponible = voiture.getNombre();

            // Si on change de voiture
            if (!voitureId.equals(achatOriginal.getLdvoit())) {
                if (stockDisponible < newQuantity) {
                    warningLabel.setText("⚠ Stock insuffisant ! Disponible: " + stockDisponible);
                    warningLabel.setForeground(Color.RED);
                } else {
                    warningLabel.setText("✓ Stock suffisant (" + stockDisponible + " disponibles)");
                    warningLabel.setForeground(new Color(0, 100, 0));
                }
            } else {
                // Même voiture, vérifier si la nouvelle quantité est possible
                int stockAvecAncienneVente = stockDisponible + achatOriginal.getQte();
                if (stockAvecAncienneVente < newQuantity) {
                    warningLabel.setText("⚠ Stock insuffisant ! Max possible: " + stockAvecAncienneVente);
                    warningLabel.setForeground(Color.RED);
                } else {
                    warningLabel.setText("✓ Modification possible");
                    warningLabel.setForeground(new Color(0, 100, 0));
                }
            }

        } catch (NumberFormatException e) {
            warningLabel.setText("Quantité invalide");
            warningLabel.setForeground(Color.RED);
        } catch (Exception e) {
            warningLabel.setText("Erreur de vérification");
            warningLabel.setForeground(Color.RED);
        }
    }

    private boolean verifierStockPourModification(Achat achatOriginal, String nouvelleVoitureId, int nouvelleQuantite) {
        try {
            Voiture nouvelleVoiture = controller.getVoitureById(nouvelleVoitureId);
            if (nouvelleVoiture == null) {
                showError("Voiture non trouvée");
                return false;
            }

            // Si on change de voiture
            if (!nouvelleVoitureId.equals(achatOriginal.getLdvoit())) {
                if (nouvelleVoiture.getNombre() < nouvelleQuantite) {
                    showError("Stock insuffisant pour la nouvelle voiture.\n" +
                            "Stock disponible: " + nouvelleVoiture.getNombre() +
                            "\nQuantité demandée: " + nouvelleQuantite);
                    return false;
                }
            } else {
                // Même voiture, vérifier avec le stock libéré par l'ancienne vente
                int stockTotal = nouvelleVoiture.getNombre() + achatOriginal.getQte();
                if (stockTotal < nouvelleQuantite) {
                    showError("Stock insuffisant.\n" +
                            "Stock maximum possible: " + stockTotal +
                            "\nQuantité demandée: " + nouvelleQuantite);
                    return false;
                }
            }
            return true;
        } catch (Exception e) {
            showError("Erreur de vérification du stock: " + e.getMessage());
            return false;
        }
    }

    private boolean modifierVenteAvecStock(Achat achatOriginal, String nouveauClientId,
                                           String nouvelleVoitureId, int nouvelleQuantite, Date nouvelleDate) {
        try {
            // 1. Restaurer le stock de l'ancienne voiture
            Voiture ancienneVoiture = controller.getVoitureById(achatOriginal.getLdvoit());
            if (ancienneVoiture != null) {
                ancienneVoiture.setNombre(ancienneVoiture.getNombre() + achatOriginal.getQte());
                // Mise à jour via le VenteDao
                VenteDao venteDao = new VenteDao();
                venteDao.updateVoiture(ancienneVoiture);
            }

            // 2. Réduire le stock de la nouvelle voiture
            Voiture nouvelleVoiture = controller.getVoitureById(nouvelleVoitureId);
            if (nouvelleVoiture != null) {
                if (nouvelleVoiture.getNombre() < nouvelleQuantite) {
                    // Restaurer l'ancienne voiture si échec
                    if (ancienneVoiture != null) {
                        ancienneVoiture.setNombre(ancienneVoiture.getNombre() - achatOriginal.getQte());
                        VenteDao venteDao = new VenteDao();
                        venteDao.updateVoiture(ancienneVoiture);
                    }
                    showError("Stock insuffisant pour la nouvelle voiture");
                    return false;
                }

                nouvelleVoiture.setNombre(nouvelleVoiture.getNombre() - nouvelleQuantite);
                VenteDao venteDao = new VenteDao();
                venteDao.updateVoiture(nouvelleVoiture);
            }

            // 3. Mettre à jour l'achat
            achatOriginal.setIdcli(nouveauClientId);
            achatOriginal.setLdvoit(nouvelleVoitureId);
            achatOriginal.setQte(nouvelleQuantite);
            achatOriginal.setDate(nouvelleDate);

            // 4. Sauvegarder les modifications
            if (controller.modifierAchat(achatOriginal)) {
                // 5. Rafraîchir les données
                VoitureController.getInstance().refreshVoitureData();
                return true;
            } else {
                // En cas d'échec, restaurer les stocks
                if (ancienneVoiture != null) {
                    ancienneVoiture.setNombre(ancienneVoiture.getNombre() - achatOriginal.getQte());
                    VenteDao venteDao = new VenteDao();
                    venteDao.updateVoiture(ancienneVoiture);
                }
                if (nouvelleVoiture != null) {
                    nouvelleVoiture.setNombre(nouvelleVoiture.getNombre() + nouvelleQuantite);
                    VenteDao venteDao = new VenteDao();
                    venteDao.updateVoiture(nouvelleVoiture);
                }
                return false;
            }

        } catch (Exception e) {
            showError("Erreur lors de la modification: " + e.getMessage());
            return false;
        }
    }

    private JDialog createLoadingDialog(Frame parent, String message) {
        JDialog dialog = new JDialog(parent, "Chargement", true);
        dialog.setUndecorated(true);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
        panel.setBackground(Color.WHITE);

        JLabel label = new JLabel(message, SwingConstants.CENTER);
        label.setForeground(new Color(0, 102, 204)); // Bleu doux
        label.setFont(new Font("Arial", Font.PLAIN, 13)); // Plus petit

        panel.add(label, BorderLayout.CENTER);
        dialog.getContentPane().add(panel);

        dialog.setSize(180, 60); // Plus petite fenêtre
        dialog.setLocationRelativeTo(parent);

        return dialog;
    }

    private void showSaleDialog(ActionEvent e) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Nouvelle Vente", true);
        dialog.setLayout(new BorderLayout());
        dialog.setMinimumSize(new Dimension(500, 400));
        dialog.getContentPane().setBackground(Color.WHITE);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        try {
            // Champ ID vente
            JTextField saleIdField = createStyledTextField(generateNextSaleId());
            saleIdField.setEditable(false);

            // Combo clients
            JComboBox<String> clientCombo = new JComboBox<>();
            clientCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            for (Client client : controller.getTousLesClients()) {
                clientCombo.addItem(client.getIdcli() + " - " + client.getNom());
            }

            // Combo voitures
            JComboBox<String> voitureCombo = new JComboBox<>();
            voitureCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            for (Voiture voiture : controller.getToutesLesVoitures()) {
                voitureCombo.addItem(voiture.getIdvoit() + " - " + voiture.getDesign() + " (Stock: " + voiture.getNombre() + ")");
            }

            // Champ quantité
            JTextField quantityField = createStyledTextField("1");
            JLabel stockLabel = new JLabel("");
            stockLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));

            // Champ date
            JSpinner dateSpinner = new JSpinner(new SpinnerDateModel());
            dateSpinner.setEditor(new JSpinner.DateEditor(dateSpinner, "dd/MM/yyyy"));
            dateSpinner.setValue(new Date());
            styleSpinner(dateSpinner);

            // Case à cocher pour l'email
            JCheckBox sendEmailCheckbox = new JCheckBox("Envoyer la facture par email");
            sendEmailCheckbox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            sendEmailCheckbox.setBackground(Color.WHITE);

            // Listener pour vérifier le stock en temps réel
            ActionListener stockChecker = e1 -> {
                try {
                    String selectedVoiture = (String) voitureCombo.getSelectedItem();
                    String quantityText = quantityField.getText().trim();

                    if (selectedVoiture == null || quantityText.isEmpty()) {
                        stockLabel.setText("");
                        return;
                    }

                    String voitureId = selectedVoiture.split(" - ")[0];
                    int quantity = Integer.parseInt(quantityText);

                    Voiture voiture = controller.getVoitureById(voitureId);
                    if (voiture == null) {
                        stockLabel.setText("Voiture non trouvée");
                        stockLabel.setForeground(Color.RED);
                        return;
                    }

                    if (voiture.getNombre() < quantity) {
                        stockLabel.setText("⚠ Stock insuffisant ! Disponible: " + voiture.getNombre());
                        stockLabel.setForeground(Color.RED);
                    } else {
                        stockLabel.setText("✓ Stock suffisant (" + voiture.getNombre() + " disponibles)");
                        stockLabel.setForeground(new Color(0, 100, 0));
                    }
                } catch (NumberFormatException ex) {
                    stockLabel.setText("Quantité invalide");
                    stockLabel.setForeground(Color.RED);
                } catch (Exception ex) {
                    stockLabel.setText("Erreur de vérification");
                    stockLabel.setForeground(Color.RED);
                }
            };

            voitureCombo.addActionListener(stockChecker);
            quantityField.addKeyListener(new KeyAdapter() {
                @Override
                public void keyReleased(KeyEvent e) {
                    stockChecker.actionPerformed(null);
                }
            });

            // Construction du formulaire
            addFormRow(formPanel, gbc, "N° Vente:", saleIdField);
            addFormRow(formPanel, gbc, "Client:", clientCombo);
            addFormRow(formPanel, gbc, "Voiture:", voitureCombo);
            addFormRow(formPanel, gbc, "Quantité:", quantityField);

            // Ajouter le label d'avertissement de stock
            gbc.gridx = 1;
            gbc.gridy++;
            formPanel.add(stockLabel, gbc);

            addFormRow(formPanel, gbc, "Date:", dateSpinner);
            gbc.gridwidth = 2;
            formPanel.add(sendEmailCheckbox, gbc);

            // Bouton de sauvegarde
            JButton saveButton = createStyledButton("Enregistrer", new Color(25, 140, 73), 14);
            saveButton.addActionListener(ev -> processSale(
                    dialog, saleIdField, clientCombo, voitureCombo,
                    quantityField, dateSpinner, sendEmailCheckbox));

            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            buttonPanel.setBackground(Color.WHITE);
            buttonPanel.add(saveButton);

            dialog.add(formPanel, BorderLayout.CENTER);
            dialog.add(buttonPanel, BorderLayout.SOUTH);
            dialog.pack();
            dialog.setLocationRelativeTo(this);
            dialog.setVisible(true);

        } catch (Exception ex) {
            showError("Erreur de chargement des données : " + ex.getMessage());
        }
    }

    private JTextField createStyledTextField() {
        JTextField textField = new JTextField(20);
        textField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        textField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        return textField;
    }

    private JTextField createStyledTextField(String text) {
        JTextField textField = createStyledTextField();
        textField.setText(text);
        return textField;
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, String label, JComponent field) {
        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 1;
        panel.add(createStyledLabel(label), gbc);

        gbc.gridx = 1;
        panel.add(field, gbc);
    }

    private void processSale(JDialog dialog, JTextField saleIdField,
                             JComboBox<String> clientCombo, JComboBox<String> voitureCombo,
                             JTextField quantityField, JSpinner dateSpinner,
                             JCheckBox sendEmailCheckbox) {

        Frame parentFrame = (Frame) SwingUtilities.getWindowAncestor(this);
        JDialog loadingDialog = createLoadingDialog(parentFrame, "Veuillez patienter...");

        // Affiche la boîte de chargement sur le thread de l'interface
        SwingUtilities.invokeLater(() -> loadingDialog.setVisible(true));

        // Lancer l'action principale dans un autre thread pour ne pas bloquer l'interface
        new Thread(() -> {
            try {
                int qte = validateQuantity(quantityField.getText().trim());
                String clientId = validateSelection(clientCombo, "client");
                String voitureId = validateSelection(voitureCombo, "voiture");
                Date date = ((SpinnerDateModel) dateSpinner.getModel()).getDate();

                Achat achat = new Achat(saleIdField.getText(), clientId, voitureId, date, qte);

                if (controller.enregistrerVente(achat)) {
                    boolean confirmed = confirmSale(dialog, achat, sendEmailCheckbox.isSelected());

                    if (confirmed) {
                        if (controller.confirmerVente(achat.getNumachat())) {
                            SwingUtilities.invokeLater(() -> handleSuccessfulSale(dialog, achat, sendEmailCheckbox.isSelected()));
                        } else {
                            controller.supprimerAchat(achat.getNumachat());
                            throw new Exception("Échec de la confirmation");
                        }
                    } else {
                        controller.supprimerAchat(achat.getNumachat());
                    }
                }
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> showError("Erreur : " + ex.getMessage()));
            } finally {
                // Ferme la boîte de chargement à la fin de l'opération
                SwingUtilities.invokeLater(loadingDialog::dispose);
            }
        }).start();
    }

    private int validateQuantity(String qteText) throws Exception {
        try {
            int qte = Integer.parseInt(qteText);
            if (qte <= 0) throw new Exception("La quantité doit être positive");
            return qte;
        } catch (NumberFormatException e) {
            throw new Exception("Quantité invalide");
        }
    }

    private String validateSelection(JComboBox<String> combo, String fieldName) throws Exception {
        String selected = (String) combo.getSelectedItem();
        if (selected == null || selected.isEmpty()) {
            throw new Exception("Veuillez sélectionner une " + fieldName);
        }
        return selected.split(" - ")[0];
    }

    private boolean confirmSale(JDialog dialog, Achat achat, boolean sendEmail) {
        String message = "Confirmez-vous cette vente?\n\n" +
                "Client: " + achat.getIdcli() + "\n" +
                "Voiture: " + achat.getLdvoit() + "\n" +
                "Quantité: " + achat.getQte();

        if (sendEmail) {
            Client client = controller.getClientById(achat.getIdcli());
            if (client != null && client.getMail() != null && !client.getMail().isEmpty()) {
                message += "\n\nLa facture sera envoyée à: " + client.getMail();
            }
        }

        return JOptionPane.showConfirmDialog(dialog, message,
                "Confirmation",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    private void handleSuccessfulSale(JDialog dialog, Achat achat, boolean sendEmail) {
        try {
            if (sendEmail) {
                Client client = controller.getClientById(achat.getIdcli());
                String telephone = ClientController.getClientTelephone(client.getIdcli());
                client.setTelephone(telephone);
                if (client != null && client.getMail() != null && !client.getMail().isEmpty()) {
                    String fileName = "facture_" + achat.getNumachat() + ".pdf";
                    Voiture voiture = controller.getVoitureById(achat.getLdvoit());

                    FactureGenerator.generate(achat, client, voiture, fileName);
                    EmailSender.sendEmail(
                            client.getMail(),
                            "Votre facture #" + achat.getNumachat(),
                            buildEmailBody(client, achat, voiture),
                            fileName
                    );
                    new File(fileName).delete();
                }
            }

            reloadTable();
            MainWindow.refreshVoiturePanel();
            dialog.dispose();
            showSuccess("Vente enregistrée avec succès");

        } catch (Exception ex) {
            showError("Vente enregistrée mais échec d'envoi de l'email : " + ex.getMessage());
        }
    }

    private void filterByDate() {
        try {
            Date startDate = ((SpinnerDateModel) startDateSpinner.getModel()).getDate();
            Date endDate = ((SpinnerDateModel) endDateSpinner.getModel()).getDate();

            Calendar cal = Calendar.getInstance();
            cal.setTime(endDate);
            cal.set(Calendar.HOUR_OF_DAY, 23);
            cal.set(Calendar.MINUTE, 59);
            cal.set(Calendar.SECOND, 59);
            endDate = cal.getTime();

            if (startDate.after(endDate)) {
                throw new Exception("La date de début doit être avant la date de fin");
            }

            table.setModel(controller.getVentesByDate(startDate, endDate));
        } catch (Exception ex) {
            showError("Erreur de filtrage : " + ex.getMessage());
        }
    }

    private void filterUnsoldCarsByDate() {
        try {
            Date startDate = ((SpinnerDateModel) startDateSpinner.getModel()).getDate();
            Date endDate = ((SpinnerDateModel) endDateSpinner.getModel()).getDate();

            Calendar cal = Calendar.getInstance();
            cal.setTime(endDate);
            cal.set(Calendar.HOUR_OF_DAY, 23);
            cal.set(Calendar.MINUTE, 59);
            cal.set(Calendar.SECOND, 59);
            endDate = cal.getTime();

            if (startDate.after(endDate)) {
                throw new Exception("La date de début doit être avant la date de fin");
            }

            // Appel de la méthode qui retourne les voitures non vendues ou avec stock > 0
            List<Voiture> unsoldOrInStockCars = controller.getVoituresNonVenduesOuAvecStockEntreDates(startDate, endDate);
            displayUnsoldCars(unsoldOrInStockCars);

        } catch (Exception ex) {
            showError("Erreur de filtrage : " + ex.getMessage());
        }
    }


    private void displayUnsoldCars(List<Voiture> unsoldCars) {
        String[] columns = {"ID", "Modèle", "Prix", "Stock"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        for (Voiture v : unsoldCars) {
            model.addRow(new Object[]{
                    v.getIdvoit(),
                    v.getDesign(),
                    String.format("%,d Ar", v.getPrix()),
                    v.getNombre()
            });
        }

        table.setModel(model);
    }

    private void resetFilter() {
        reloadTable();
    }

    private String generateNextSaleId() {
        try {
            DefaultTableModel model = (DefaultTableModel) table.getModel();
            int rowCount = model.getRowCount();
            return rowCount == 0 ? "ACH001" :
                    "ACH" + String.format("%03d",
                            Integer.parseInt(model.getValueAt(rowCount-1, 0).toString().substring(3)) + 1);
        } catch (Exception e) {
            return "ACH001";
        }
    }

    private void printInvoice(ActionEvent e) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("Veuillez sélectionner une vente");
            return;
        }

        String numAchat = (String) table.getValueAt(selectedRow, 0);

        try {
            Achat achat = controller.getAchatById(numAchat);
            Client client = controller.getClientById(achat.getIdcli());
            String telephone = ClientController.getClientTelephone(client.getIdcli());
            client.setTelephone(telephone);
            Voiture voiture = controller.getVoitureById(achat.getLdvoit());

            String fileName = "facture_" + numAchat + ".pdf";
            FactureGenerator.generate(achat, client, voiture, fileName);

            File facture = new File(fileName);
            if (!facture.exists()) {
                throw new Exception("Erreur de génération de la facture");
            }

            // Ouvrir le PDF directement sans proposer l'envoi par email
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(facture);
            } else {
                showWarning("Impossible d'ouvrir le PDF automatiquement");
            }

            // Supprimer le fichier après un délai (optionnel)
            new Thread(() -> {
                try {
                    Thread.sleep(30000); // 30 secondes
                    facture.delete();
                } catch (InterruptedException ex) {
                    ex.printStackTrace();
                }
            }).start();

        } catch (Exception ex) {
            showError("Erreur : " + ex.getMessage());
        }
    }

    private void sendEmailWithInvoice(Achat achat, Client client, Voiture voiture, String fileName) {
        try {
            String subject = "Facture #" + achat.getNumachat() + " - Votre achat";
            String body = buildEmailBody(client, achat, voiture);

            EmailSender.sendEmail(client.getMail(), subject, body, fileName);
            showSuccess("Facture envoyée à " + client.getMail());

        } catch (Exception ex) {
            showError("Échec d'envoi : " + ex.getMessage());
        } finally {
            new File(fileName).delete();
        }
    }

    // Méthodes utilitaires pour les messages
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "Avertissement", JOptionPane.WARNING_MESSAGE);
    }

    private void showSuccess(String message) {
        JOptionPane.showMessageDialog(this, message, "Succès", JOptionPane.INFORMATION_MESSAGE);
    }

}