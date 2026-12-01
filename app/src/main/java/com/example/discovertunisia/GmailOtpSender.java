package com.example.discovertunisia;

import android.os.Handler;
import android.os.Looper;

import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

public class GmailOtpSender {

    private static final String SENDER_EMAIL = "samigmhamdi277777@gmail.com";
    private static final String SENDER_APP_PASSWORD = "eyplbevxnqasmwon";

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    public interface Callback {
        void onSuccess();
        void onError(String errorMessage);
    }

    public static void sendOtpEmail(String recipientEmail, String userName, String otpCode, Callback callback) {
        EXECUTOR.execute(() -> {
            try {
                Properties props = new Properties();
                props.put("mail.smtp.auth", "true");
                props.put("mail.smtp.starttls.enable", "true");
                props.put("mail.smtp.host", "smtp.gmail.com");
                props.put("mail.smtp.port", "587");

                Session session = Session.getInstance(props, new Authenticator() {
                    @Override
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(SENDER_EMAIL, SENDER_APP_PASSWORD);
                    }
                });

                MimeMessage message = new MimeMessage(session);
                message.setFrom(new InternetAddress(SENDER_EMAIL));
                message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail));
                message.setSubject("Code de vérification - Discover Tunisia");

                String displayName = (userName != null && !userName.trim().isEmpty()) ? userName.trim() : "Voyageur";
                String body = "Bonjour " + displayName + ",\n\n"
                        + "Votre code d'activation pour Discover Tunisia est : " + otpCode + "\n\n"
                        + "Ce code permet de valider votre compte.";

                message.setText(body, "UTF-8");
                Transport.send(message);

                MAIN_HANDLER.post(() -> {
                    if (callback != null) callback.onSuccess();
                });
            } catch (Exception e) {
                String msg = e.getMessage() != null ? e.getMessage() : "Échec de l'envoi de l'email";
                MAIN_HANDLER.post(() -> {
                    if (callback != null) callback.onError(msg);
                });
            }
        });
    }
}