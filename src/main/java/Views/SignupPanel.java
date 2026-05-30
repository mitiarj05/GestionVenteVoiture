package Views;

import Dao.UtilisateurDao;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.SQLException;

public class SignupPanel extends JPanel {
    private final UtilisateurDao utilisateurDao;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JTextField nameField;
    private Runnable onSignupSuccess;

    public SignupPanel(UtilisateurDao utilisateurDao, Runnable onSignupSuccess) {
        this.utilisateurDao = utilisateurDao;
        this.onSignupSuccess = onSignupSuccess;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // Titre
        JLabel title = new JLabel("Créer un compte", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(new Color(40, 40, 40));
        title.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        add(title, BorderLayout.NORTH);

        // Panel central pour les champs
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 60, 10, 60));

        nameField = createFieldWithLabel(formPanel, "Nom complet:");
        emailField = createFieldWithLabel(formPanel, "Email:");
        passwordField = new JPasswordField();
        addLabelAndComponent(formPanel, "Mot de passe:", passwordField);

        // Boutons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setBackground(Color.WHITE);

        JButton signupButton = createButton("S'inscrire", new Color(60, 120, 180));
        signupButton.addActionListener(this::handleSignup);
        buttonPanel.add(signupButton);

        JButton backButton = createButton("Retour", new Color(150, 150, 150));
        backButton.addActionListener(e -> onSignupSuccess.run());
        buttonPanel.add(backButton);

        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private JTextField createFieldWithLabel(JPanel parent, String label) {
        JTextField field = new JTextField(20);
        addLabelAndComponent(parent, label, field);
        return field;
    }

    private void addLabelAndComponent(JPanel parent, String labelText, JComponent component) {
        JLabel label = new JLabel(labelText);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        label.setBorder(BorderFactory.createEmptyBorder(10, 0, 5, 0));

        component.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        component.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        component.setAlignmentX(Component.LEFT_ALIGNMENT);

        parent.add(label);
        parent.add(component);
    }

    private JButton createButton(String text, Color background) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setForeground(Color.WHITE);
        button.setBackground(background);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        // Hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(background.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(background);
            }
        });

        return button;
    }

    private void handleSignup(ActionEvent e) {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        String name = nameField.getText().trim();

        if (email.isEmpty() || password.isEmpty() || name.isEmpty()) {
            showError("Tous les champs sont obligatoires");
            return;
        }

        if (!email.matches("^[\\w-.]+@([\\w-]+\\.)+[\\w-]{2,4}$")) {
            showError("Format d'email invalide");
            return;
        }

        if (password.length() < 8) {
            showError("Le mot de passe doit contenir au moins 8 caractères");
            return;
        }

        try {
            String userId = "USER" + System.currentTimeMillis();
            String role = "vendeur";

            boolean success = utilisateurDao.addUser(userId, email, password, name, role);
            if (success) {
                JOptionPane.showMessageDialog(this,
                        "Inscription réussie! Vous pouvez maintenant vous connecter.",
                        "Succès",
                        JOptionPane.INFORMATION_MESSAGE);
                onSignupSuccess.run();
            } else {
                showError("Échec de l'inscription");
            }
        } catch (SQLException ex) {
            String errorMsg = ex.getMessage().contains("email")
                    ? "Cet email est déjà utilisé"
                    : "Erreur de base de données";
            showError(errorMsg);
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}
