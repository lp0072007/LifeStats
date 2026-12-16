package de.lifestats.service;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Sends emails over SMTP (e.g. Gmail) with Jakarta Mail.
 * The login data is read from the file "mail.properties" in the project folder.
 * See mail.properties.example for what goes in there.
 */
public class MailService {
    private static final Path CONFIG_FILE = Path.of("mail.properties");

    public void sendVerificationCode(String to, String code) throws MessagingException, IOException {
        String text = "Hello!\n\n"
                + "Your LifeStats verification code is: " + code + "\n\n"
                + "The code is valid for " + AuthService.CODE_VALID_MINUTES + " minutes.\n"
                + "If you did not register at LifeStats, you can ignore this email.";
        send(to, "Your LifeStats code: " + code, text);
    }

    public void send(String to, String subject, String text) throws MessagingException, IOException {
        Properties config = loadConfig();
        String username = config.getProperty("mail.username");
        // Google shows app passwords with spaces ("abcd efgh ..."), remove them
        String password = config.getProperty("mail.password", "").replace(" ", "");

        Properties props = new Properties();
        props.put("mail.smtp.host", config.getProperty("mail.smtp.host", "smtp.gmail.com"));
        props.put("mail.smtp.port", config.getProperty("mail.smtp.port", "587"));
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", config.getProperty("mail.smtp.starttls", "true"));
        props.put("mail.smtp.connectiontimeout", "10000");
        props.put("mail.smtp.timeout", "10000");

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, password);
            }
        });

        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress(username, "LifeStats"));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
        message.setSubject(subject);
        message.setText(text);
        Transport.send(message);
    }

    private Properties loadConfig() throws IOException {
        if (!Files.exists(CONFIG_FILE)) {
            throw new IOException("mail.properties not found in " + CONFIG_FILE.toAbsolutePath()
                    + ". Copy mail.properties.example to mail.properties and fill it in.");
        }
        Properties config = new Properties();
        try (InputStream in = new FileInputStream(CONFIG_FILE.toFile())) {
            config.load(in);
        }
        return config;
    }
}
