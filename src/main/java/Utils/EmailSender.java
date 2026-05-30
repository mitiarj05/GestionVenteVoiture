package Utils;

import Models.User;
import javax.mail.*;
import javax.mail.internet.*;
import java.util.Properties;

public class EmailSender {
    private static User currentUser;
    private static final String SMTP_USERNAME = "mitiarj05@gmail.com"; // Compte SMTP principal
    private static final String APP_PASSWORD = "rnag ckny hzzu podj"; // Mot de passe d'application

    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static void sendEmail(String to, String subject, String body, String attachmentPath)
            throws MessagingException {
        if (currentUser == null || currentUser.getEmail() == null) {
            throw new IllegalStateException("Aucun utilisateur connecté pour envoyer l'email");
        }

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.ssl.trust", "smtp.gmail.com");
        props.put("mail.debug", "true");

        // Ajout pour permettre l'envoi au nom de l'utilisateur
        props.put("mail.smtp.from", currentUser.getEmail());

        Session session = Session.getInstance(props,
                new Authenticator() {
                    protected PasswordAuthentication getPasswordAuthentication() {
                        // Authentification avec le compte SMTP principal
                        return new PasswordAuthentication(SMTP_USERNAME, APP_PASSWORD);
                    }
                });

        try {
            Message message = new MimeMessage(session);
            // Définir l'expéditeur comme l'utilisateur connecté
            message.setFrom(new InternetAddress(currentUser.getEmail()));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
            message.setSubject(subject);

            // Corps du message
            MimeBodyPart textPart = new MimeBodyPart();
            textPart.setText(body, "utf-8", "html");

            // Pièce jointe (si fournie)
            Multipart multipart = new MimeMultipart();
            multipart.addBodyPart(textPart);

            if (attachmentPath != null && !attachmentPath.isEmpty()) {
                MimeBodyPart attachmentPart = new MimeBodyPart();
                attachmentPart.attachFile(attachmentPath);
                multipart.addBodyPart(attachmentPart);
            }

            message.setContent(multipart);
            Transport.send(message);

        } catch (Exception e) {
            throw new MessagingException("Échec de l'envoi à " + to + ": " + e.getMessage());
        }
    }
}