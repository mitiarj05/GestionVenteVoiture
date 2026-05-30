package Views;

import Controllers.ClientController;
import Models.Client;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;

public class ClientPanel extends JPanel {
    private final ClientController controller = new ClientController();
    private JTable table;

    public ClientPanel() {
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(10, 10, 10, 10));
        setBackground(new Color(240, 240, 240));

        // Ajout du logo client en haut du panel
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        headerPanel.setBackground(new Color(240, 240, 240));
        headerPanel.setBorder(new EmptyBorder(0, 0, 10, 0));

        // Chargement de l'image
        ImageIcon clientIcon = new ImageIcon("D:/ENI/ENI L2/Java/Projet/Voiture/Voiture/src/main/java/icons/client1.png");
        // Redimensionnement de l'image si nécessaire
        Image image = clientIcon.getImage().getScaledInstance(40, 40, Image.SCALE_SMOOTH);
        clientIcon = new ImageIcon(image);

        JLabel iconLabel = new JLabel(clientIcon);
        JLabel titleLabel = new JLabel("Gestion des Clients");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(new Color(52, 73, 94));

        headerPanel.add(iconLabel);
        headerPanel.add(titleLabel);

        add(headerPanel, BorderLayout.NORTH);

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
        table.setRowHeight(30);
        table.setSelectionBackground(new Color(52, 152, 219));
        table.setSelectionForeground(Color.WHITE);
        table.setGridColor(new Color(220, 220, 220));
        table.setShowGrid(true);

        // Style de l'en-tête
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setBackground(new Color(52, 73, 94));
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(header.getWidth(), 35));

        // Centrer le texte dans les cellules
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        add(scrollPane, BorderLayout.CENTER);
    }

    private void initButtons() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBorder(new EmptyBorder(10, 0, 0, 0));
        buttonPanel.setBackground(new Color(240, 240, 240));

        // Style des boutons
        JButton addButton = createStyledButton("Ajouter", new Color(43, 168, 96));
        addButton.addActionListener(this::showAddDialog);

        JButton editButton = createStyledButton("Modifier", new Color(68, 103, 173,14));
        editButton.addActionListener(this::showEditDialog);

        JButton deleteButton = createStyledButton("Supprimer", new Color(189, 65, 54, 14));
        deleteButton.addActionListener(this::deleteClient);

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);

        add(buttonPanel, BorderLayout.SOUTH);
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bgColor.darker(), 1),
                BorderFactory.createEmptyBorder(8, 20, 8, 20)
        ));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Effet hover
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

    private void showAddDialog(ActionEvent e) {
        JDialog dialog = createStyledDialog("Nouveau Client");
        dialog.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField idField = createStyledTextField();
        JTextField nomField = createStyledTextField();
        JTextField emailField = createStyledTextField();
        JTextField telField = createStyledTextField();

        // Ligne 0: ID Client
        gbc.gridx = 0; gbc.gridy = 0;
        dialog.add(createStyledLabel("ID Client:"), gbc);
        gbc.gridx = 1;
        dialog.add(idField, gbc);

        // Ligne 1: Nom
        gbc.gridx = 0; gbc.gridy = 1;
        dialog.add(createStyledLabel("Nom:"), gbc);
        gbc.gridx = 1;
        dialog.add(nomField, gbc);

        // Ligne 2: Email
        gbc.gridx = 0; gbc.gridy = 2;
        dialog.add(createStyledLabel("Email:"), gbc);
        gbc.gridx = 1;
        dialog.add(emailField, gbc);

        // Ligne 3: Téléphone
        gbc.gridx = 0; gbc.gridy = 3;
        dialog.add(createStyledLabel("Téléphone (optionnel):"), gbc);
        gbc.gridx = 1;
        dialog.add(telField, gbc);

        // Ligne 4: Bouton Enregistrer
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton saveButton = createStyledButton("Enregistrer", new Color(46, 204, 113));
        dialog.add(saveButton, gbc);

        saveButton.addActionListener(ev -> {
            String id = idField.getText().trim();
            String nom = nomField.getText().trim();
            String email = emailField.getText().trim();

            if (id.isEmpty() || nom.isEmpty() || email.isEmpty()) {
                JOptionPane.showMessageDialog(dialog,
                        "Tous les champs obligatoires doivent être remplis.",
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            Client newClient = new Client(
                    id,
                    nom,
                    email,
                    telField.getText().trim().isEmpty() ? null : telField.getText().trim()
            );

            if (controller.addClient(newClient)) {
                table.setModel(controller.getTableModel());
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog,
                        "Échec de l'ajout du client.",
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
            showWarningMessage("Veuillez sélectionner un client à modifier");
            return;
        }

        String id = (String) table.getValueAt(selectedRow, 0);
        String nom = (String) table.getValueAt(selectedRow, 1);
        String email = (String) table.getValueAt(selectedRow, 2);
        String tel = (String) table.getValueAt(selectedRow, 3);

        JDialog dialog = createStyledDialog("Modifier Client");
        dialog.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField idField = createStyledTextField(id);
        idField.setEditable(false);
        JTextField nomField = createStyledTextField(nom);
        JTextField emailField = createStyledTextField(email);
        JTextField telField = createStyledTextField(tel != null ? tel : "");

        // ID
        gbc.gridx = 0; gbc.gridy = 0;
        dialog.add(createStyledLabel("ID Client:"), gbc);
        gbc.gridx = 1;
        dialog.add(idField, gbc);

        // Nom
        gbc.gridx = 0; gbc.gridy = 1;
        dialog.add(createStyledLabel("Nom:"), gbc);
        gbc.gridx = 1;
        dialog.add(nomField, gbc);

        // Email
        gbc.gridx = 0; gbc.gridy = 2;
        dialog.add(createStyledLabel("Email:"), gbc);
        gbc.gridx = 1;
        dialog.add(emailField, gbc);

        // Téléphone
        gbc.gridx = 0; gbc.gridy = 3;
        dialog.add(createStyledLabel("Téléphone:"), gbc);
        gbc.gridx = 1;
        dialog.add(telField, gbc);

        // Save button
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton saveButton = createStyledButton("Enregistrer", new Color(52, 152, 219));
        dialog.add(saveButton, gbc);

        saveButton.addActionListener(ev -> {
            if (nomField.getText().trim().isEmpty() || emailField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(dialog,
                        "Les champs nom et email sont obligatoires.",
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            Client updatedClient = new Client(
                    idField.getText().trim(),
                    nomField.getText().trim(),
                    emailField.getText().trim(),
                    telField.getText().trim().isEmpty() ? null : telField.getText().trim()
            );

            if (controller.updateClient(updatedClient)) {
                table.setModel(controller.getTableModel());
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog,
                        "Échec de la mise à jour du client.",
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void deleteClient(ActionEvent e) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            showWarningMessage("Veuillez sélectionner un client à supprimer");
            return;
        }

        String id = (String) table.getValueAt(selectedRow, 0);

        int response = JOptionPane.showConfirmDialog(this,
                "Êtes-vous sûr de vouloir supprimer ce client ?",
                "Confirmation de suppression",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (response == JOptionPane.YES_OPTION) {
            if (controller.deleteClient(id)) {
                table.setModel(controller.getTableModel());
                JOptionPane.showMessageDialog(this,
                        "Client supprimé avec succès",
                        "Succès",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Échec de la suppression du client",
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private JDialog createStyledDialog(String title) {
        JDialog dialog = new JDialog();
        dialog.setTitle(title);
        dialog.getContentPane().setBackground(Color.WHITE);
        return dialog;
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

    private JLabel createStyledLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        return label;
    }

    private void showWarningMessage(String message) {
        JOptionPane.showMessageDialog(this,
                message,
                "Avertissement",
                JOptionPane.WARNING_MESSAGE);
    }
}