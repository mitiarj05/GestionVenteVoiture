package Views;

import Dao.UtilisateurDao;
import Models.User;
import Utils.EmailSender;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.util.prefs.Preferences;

public class LoginPanel extends JPanel {
    private final UtilisateurDao utilisateurDao;
    private JTextField emailField;
    private JPasswordField passwordField;
    private Runnable onLoginSuccess;

    private Preferences prefs = Preferences.userRoot().node(this.getClass().getName());
    private static final String LAST_EMAIL_KEY = "lastEmail";

    public LoginPanel(UtilisateurDao utilisateurDao, Runnable onLoginSuccess) {
        this.utilisateurDao = utilisateurDao;
        this.onLoginSuccess = onLoginSuccess;
        initUI();
    }

    private void initUI() {
        setLayout(new GridBagLayout());
        setBackground(new Color(240, 245, 250)); // Fond bleuté très clair

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 20, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(420, 480));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 230, 240), 1),
                BorderFactory.createEmptyBorder(40, 40, 40, 40)
        ));
        card.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Logo de l'application
        JLabel logoLabel = createLogoLabel();

        JLabel title = new JLabel("Connexion à votre espace");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(new Color(33, 37, 41));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 30, 0));

        emailField = new JTextField(20);
        styleTextField(emailField, "Adresse email");

        // Charger le dernier email enregistré
        String lastEmail = prefs.get(LAST_EMAIL_KEY, "");
        emailField.setText(lastEmail);

        passwordField = new JPasswordField(20);
        styleTextField(passwordField, "Mot de passe");

        JButton loginButton = createStyledButton("Se connecter", new Color(25, 118, 210), new Color(21, 101, 192));
        loginButton.addActionListener(this::handleLogin);

        JButton signupButton = createFlatLink("Pas encore de compte ? S'inscrire");
        signupButton.addActionListener(this::handleSignup);

        JButton forgotPassword = createFlatLink("Mot de passe oublié ?");
        forgotPassword.addActionListener(e -> JOptionPane.showMessageDialog(
                this,
                "Un email de réinitialisation vous sera envoyé",
                "Réinitialisation du mot de passe",
                JOptionPane.INFORMATION_MESSAGE
        ));

        // Ajout des composants dans l'ordre
        card.add(logoLabel);
        card.add(title);
        card.add(Box.createVerticalStrut(10));
        card.add(emailField);
        card.add(Box.createVerticalStrut(20));
        card.add(passwordField);
        card.add(Box.createVerticalStrut(30));
        card.add(loginButton);
        card.add(Box.createVerticalStrut(15));
        card.add(forgotPassword);
        card.add(Box.createVerticalStrut(10));
        card.add(signupButton);

        add(card, gbc);

        // Activation de la connexion avec la touche Entrée
        passwordField.addActionListener(e -> handleLogin(null));
    }

    private JLabel createLogoLabel() {
        JLabel logoLabel = new JLabel();
        try {
            // Charge l'image depuis le dossier resources/icons
            ImageIcon originalIcon = new ImageIcon(getClass().getResource("/icons/user.png"));
            if (originalIcon.getImage() == null) {
                throw new Exception("Image not found");
            }
            Image scaledImage = originalIcon.getImage().getScaledInstance(40, 40, Image.SCALE_SMOOTH);
            logoLabel.setIcon(new ImageIcon(scaledImage));
        } catch (Exception e) {
            // Fallback textuel si l'image n'est pas trouvée
            logoLabel.setText("VOITURE");
            logoLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
            logoLabel.setForeground(new Color(25, 118, 210));
            logoLabel.setHorizontalAlignment(SwingConstants.CENTER);
            System.err.println("Logo non trouvé: " + e.getMessage());
        }
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        logoLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        return logoLabel;
    }

    private void styleTextField(JTextField field, String placeholder) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 1, 1, 1, new Color(220, 230, 240)),
                BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));
        field.setBackground(new Color(250, 252, 255));
        field.setForeground(new Color(60, 60, 60));
        field.setCaretColor(new Color(25, 118, 210));

        if (field instanceof JPasswordField) {
            ((JPasswordField) field).setEchoChar('•');
        }
    }

    private JButton createStyledButton(String text, Color baseColor, Color hoverColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 15));
        button.setForeground(Color.WHITE);
        button.setBackground(baseColor);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createRaisedBevelBorder(),
                BorderFactory.createEmptyBorder(12, 30, 12, 30)
        ));
        button.setMaximumSize(new Dimension(250, 50));

        // Effet de survol avec animation
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(hoverColor);
                button.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLoweredBevelBorder(),
                        BorderFactory.createEmptyBorder(12, 30, 12, 30)
                ));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(baseColor);
                button.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createRaisedBevelBorder(),
                        BorderFactory.createEmptyBorder(12, 30, 12, 30)
                ));
            }
        });

        return button;
    }

    private JButton createFlatLink(String text) {
        JButton link = new JButton(text);
        link.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        link.setBorderPainted(false);
        link.setContentAreaFilled(false);
        link.setFocusPainted(false);
        link.setForeground(new Color(100, 100, 100));
        link.setCursor(new Cursor(Cursor.HAND_CURSOR));
        link.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Effet de survol avec underline
        link.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                link.setForeground(new Color(25, 118, 210));
                link.setText("<html><u>" + text + "</u></html>");
            }

            @Override
            public void mouseExited(MouseEvent e) {
                link.setForeground(new Color(100, 100, 100));
                link.setText(text);
            }
        });

        return link;
    }

    private void handleLogin(ActionEvent e) {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (email.isEmpty() || password.isEmpty()) {
            showErrorMessage("Email et mot de passe sont requis", "Erreur");
            return;
        }

        try {
            User user = utilisateurDao.authenticate(email, password);
            if (user != null) {
                if (!"vendeur".equals(user.getRole())) {
                    showErrorMessage("Seuls les vendeurs peuvent se connecter", "Accès refusé");
                    return;
                }

                // Enregistrer le dernier email connecté
                prefs.put(LAST_EMAIL_KEY, email);

                EmailSender.setCurrentUser(user);
                onLoginSuccess.run();
            } else {
                showErrorMessage("Email ou mot de passe incorrect", "Erreur");
            }
        } catch (SQLException ex) {
            showErrorMessage("Erreur de connexion à la base de données", "Erreur");
            ex.printStackTrace();
        }
    }

    private void showErrorMessage(String message, String title) {
        JOptionPane.showMessageDialog(this,
                message,
                title,
                JOptionPane.ERROR_MESSAGE);
    }

    private void handleSignup(ActionEvent e) {
        removeAll();
        add(new SignupPanel(utilisateurDao, () -> {
            removeAll();
            initUI();
            revalidate();
            repaint();
        }));
        revalidate();
        repaint();
    }
}