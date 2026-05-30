package Views;

import Controllers.VoitureController;
import Models.Voiture;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.SQLException;
import java.util.List;

public class VoiturePanel extends JPanel {
    private final VoitureController controller = VoitureController.getInstance();
    private JTable table;
    private DefaultTableModel tableModel;

    public VoiturePanel() {
        controller.addRefreshCallback(this::refreshTableData);
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(15, 15, 15, 15));
        setBackground(new Color(245, 245, 245));

        // Ajout du logo voiture et titre en haut du panel
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        headerPanel.setBackground(new Color(245, 245, 245));
        headerPanel.setBorder(new EmptyBorder(0, 0, 10, 0));

        // Chargement de l'image
        ImageIcon voitureIcon = new ImageIcon("D:/ENI/ENI L2/Java/Projet/Voiture/Voiture/src/main/java/icons/voiture.png");
        // Redimensionnement de l'image si nécessaire
        Image image = voitureIcon.getImage().getScaledInstance(40, 40, Image.SCALE_SMOOTH);
        voitureIcon = new ImageIcon(image);

        JLabel iconLabel = new JLabel(voitureIcon);
        JLabel titleLabel = new JLabel("Gestion des Voitures");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(new Color(52, 73, 94));

        headerPanel.add(iconLabel);
        headerPanel.add(titleLabel);

        // Panel pour le header et la recherche
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(245, 245, 245));
        topPanel.add(headerPanel, BorderLayout.NORTH);

        // Ajout de la recherche en dessous du titre
        JPanel searchPanel = createSearchPanel();
        topPanel.add(searchPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        initTable();
        initButtons();
    }

    private JPanel createSearchPanel() {
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        searchPanel.setBackground(new Color(245, 245, 245));
        searchPanel.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 1, 0, new Color(220, 220, 220)),
                new EmptyBorder(5, 0, 10, 0)
        ));

        JTextField searchField = new JTextField(20);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));

        JButton searchButton = createStyledButton("Rechercher", new Color(68, 103, 173), 14);
        searchButton.addActionListener(e -> {
            String keyword = searchField.getText().trim();
            if (!keyword.isEmpty()) {
                searchVoitures(keyword);
            } else {
                refreshTableData();
            }
        });

        searchPanel.add(createStyledLabel("Rechercher (ID/Modèle):"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);

        return searchPanel;
    }

    private void initTable() {
        tableModel = controller.getTableModel();
        table = new JTable(tableModel) {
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

    public void refreshTableData() {
        table.setModel(controller.getTableModel());
        table.revalidate();
        table.repaint();
    }

    private void initButtons() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBorder(new EmptyBorder(10, 0, 0, 0));
        buttonPanel.setBackground(new Color(245, 245, 245));

        JButton addButton = createStyledButton("Ajouter", new Color(25, 140, 73), 14);
        addButton.addActionListener(this::showAddDialog);

        JButton editButton = createStyledButton("Modifier", new Color(68, 103, 173), 14);
        editButton.addActionListener(this::showEditDialog);

        JButton deleteButton = createStyledButton("Supprimer", new Color(189, 65, 54), 14);
        deleteButton.addActionListener(this::deleteVoiture);

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);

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

    private void searchVoitures(String keyword) {
        try {
            List<Voiture> resultats = controller.rechercherVoitures(keyword);
            if (resultats.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Aucune voiture trouvée",
                        "Information",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                afficherResultatsRecherche(resultats);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Erreur de recherche: " + ex.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void afficherResultatsRecherche(List<Voiture> voitures) {
        String[] columns = {"ID", "Modèle", "Prix", "Stock"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        for (Voiture v : voitures) {
            model.addRow(new Object[]{
                    v.getIdvoit(),
                    v.getDesign(),
                    String.format("%,d Ar", v.getPrix()),
                    v.getNombre()
            });
        }
        table.setModel(model);
    }

    private void showAddDialog(ActionEvent e) {
        JDialog dialog = new JDialog();
        dialog.setTitle("Nouvelle Voiture");
        dialog.getContentPane().setBackground(Color.WHITE);
        dialog.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField idField = createStyledTextField();
        JTextField modelField = createStyledTextField();
        JTextField priceField = createStyledTextField();
        JTextField stockField = createStyledTextField();

        // ID Voiture
        gbc.gridx = 0; gbc.gridy = 0;
        dialog.add(createStyledLabel("ID Voiture:"), gbc);
        gbc.gridx = 1;
        dialog.add(idField, gbc);

        // Modèle
        gbc.gridx = 0; gbc.gridy = 1;
        dialog.add(createStyledLabel("Modèle:"), gbc);
        gbc.gridx = 1;
        dialog.add(modelField, gbc);

        // Prix
        gbc.gridx = 0; gbc.gridy = 2;
        dialog.add(createStyledLabel("Prix (Ar):"), gbc);
        gbc.gridx = 1;
        dialog.add(priceField, gbc);

        // Stock
        gbc.gridx = 0; gbc.gridy = 3;
        dialog.add(createStyledLabel("Stock:"), gbc);
        gbc.gridx = 1;
        dialog.add(stockField, gbc);

        // Bouton Enregistrer
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton saveButton = createStyledButton("Enregistrer", new Color(25, 140, 73), 14);
        dialog.add(saveButton, gbc);

        saveButton.addActionListener(ev -> {
            try {
                Voiture newVoiture = new Voiture(
                        idField.getText(),
                        modelField.getText(),
                        Integer.parseInt(priceField.getText()),
                        Integer.parseInt(stockField.getText())
                );

                if (controller.ajouterVoiture(newVoiture)) {
                    refreshTableData();
                    dialog.dispose();
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog,
                        "Prix et stock doivent être des nombres",
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void showEditDialog(ActionEvent e) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            showWarningMessage("Veuillez sélectionner une voiture à modifier");
            return;
        }

        String id = (String) table.getValueAt(selectedRow, 0);
        String modele = (String) table.getValueAt(selectedRow, 1);
        int prix = Integer.parseInt(table.getValueAt(selectedRow, 2).toString().replaceAll("[^0-9]", ""));
        int stock = Integer.parseInt(table.getValueAt(selectedRow, 3).toString());

        JDialog dialog = new JDialog();
        dialog.setTitle("Modifier Voiture");
        dialog.getContentPane().setBackground(Color.WHITE);
        dialog.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField idField = createStyledTextField(id);
        idField.setEditable(false);
        JTextField modeleField = createStyledTextField(modele);
        JTextField prixField = createStyledTextField(String.valueOf(prix));
        JTextField stockField = createStyledTextField(String.valueOf(stock));

        // ID Voiture
        gbc.gridx = 0; gbc.gridy = 0;
        dialog.add(createStyledLabel("ID Voiture:"), gbc);
        gbc.gridx = 1;
        dialog.add(idField, gbc);

        // Modèle
        gbc.gridx = 0; gbc.gridy = 1;
        dialog.add(createStyledLabel("Modèle:"), gbc);
        gbc.gridx = 1;
        dialog.add(modeleField, gbc);

        // Prix
        gbc.gridx = 0; gbc.gridy = 2;
        dialog.add(createStyledLabel("Prix (Ar):"), gbc);
        gbc.gridx = 1;
        dialog.add(prixField, gbc);

        // Stock
        gbc.gridx = 0; gbc.gridy = 3;
        dialog.add(createStyledLabel("Stock:"), gbc);
        gbc.gridx = 1;
        dialog.add(stockField, gbc);

        // Bouton Enregistrer
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton saveButton = createStyledButton("Enregistrer", new Color(68, 103, 173), 14);
        dialog.add(saveButton, gbc);

        saveButton.addActionListener(ev -> {
            try {
                Voiture updatedVoiture = new Voiture(
                        idField.getText(),
                        modeleField.getText(),
                        Integer.parseInt(prixField.getText()),
                        Integer.parseInt(stockField.getText())
                );

                if (controller.updateVoiture(updatedVoiture)) {
                    refreshTableData();
                    dialog.dispose();
                    JOptionPane.showMessageDialog(dialog,
                            "Voiture modifiée avec succès",
                            "Succès",
                            JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog,
                        "Prix et stock doivent être des nombres valides",
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void deleteVoiture(ActionEvent e) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            showWarningMessage("Veuillez sélectionner une voiture à supprimer");
            return;
        }

        int response = JOptionPane.showConfirmDialog(
                this,
                "Êtes-vous sûr de vouloir supprimer cette voiture ?",
                "Confirmation de suppression",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (response == JOptionPane.YES_OPTION) {
            String id = (String) table.getValueAt(selectedRow, 0);
            if (controller.supprimerVoiture(id)) {
                refreshTableData();
                JOptionPane.showMessageDialog(this,
                        "Voiture supprimée avec succès",
                        "Succès",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Erreur lors de la suppression de la voiture",
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE);
            }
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

    private void showWarningMessage(String message) {
        JOptionPane.showMessageDialog(this,
                message,
                "Avertissement",
                JOptionPane.WARNING_MESSAGE);
    }
}