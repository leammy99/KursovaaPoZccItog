package ru.school.mailer;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Date;
import java.util.Locale;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.activation.DataHandler;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;
import javax.mail.util.ByteArrayDataSource;

public final class MailService implements AutoCloseable {

    private final String host;
    private final int port;
   private final Credentials credentials;
    private final Session session;
    private final Transport transport;
    private final InternetAddress from;

    private static final Pattern URL = Pattern.compile("https?://[^\\s<>\"]+");
    private static final String IMAGE_CID = "school-image";

   private byte[] imageBytes;
   private String imageType;

  public MailService(String host, int port, boolean ssl, String fromEmail, String fromName,
                       Credentials credentials) throws MessagingException {
        this.host = host;
        this.port = port;
        this.credentials = credentials;

        Properties props = new Properties();
        props.put("mail.smtp.host", host);
        props.put("mail.smtp.port", String.valueOf(port));
        props.put("mail.smtp.auth", "true");
        if (ssl) {
            props.put("mail.smtp.ssl.enable", "true");
        } else {
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.starttls.required", "true");
        }
        props.put("mail.smtp.ssl.checkserveridentity", "true");
        props.put("mail.smtp.ssl.protocols", "TLSv1.2 TLSv1.3");
        props.put("mail.smtp.connectiontimeout", "10000");
        props.put("mail.smtp.timeout", "15000");
        props.put("mail.smtp.writetimeout", "15000");

        this.session = Session.getInstance(props);

        InternetAddress address;
        try {
            address = new InternetAddress(fromEmail, fromName, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            throw new MessagingException("Кодировка UTF-8 недоступна", e);
        }
        this.from = address;

        this.transport = session.getTransport("smtp");
        connect();
    }

   public void setImage(Path file) throws IOException {
        String name = file.getFileName().toString().toLowerCase(Locale.ROOT);
        if (name.endsWith(".jpg") || name.endsWith(".jpeg")) {
            imageType = "image/jpeg";
        } else if (name.endsWith(".png")) {
            imageType = "image/png";
        } else if (name.endsWith(".gif")) {
            imageType = "image/gif";
        } else {
            throw new IOException("Картинка должна быть в формате jpg, png или gif: " + file);
        }
        imageBytes = Files.readAllBytes(file);
    }

    private void connect() throws MessagingException {
        transport.connect(host, port, credentials.login(), credentials.password());
    }

   public void send(Recipient recipient, String subject, String text) throws MessagingException {
        if (!transport.isConnected()) {
            connect();
        }
        MimeMessage message = new MimeMessage(session);
        message.setFrom(from);
        try {
            message.setRecipient(Message.RecipientType.TO,
                    new InternetAddress(recipient.email(), recipient.name(), "UTF-8"));
        } catch (UnsupportedEncodingException e) {
            throw new MessagingException("Кодировка UTF-8 недоступна", e);
        }
        message.setSubject(subject, "UTF-8");
        if (imageBytes == null) {
            message.setText(text, "UTF-8");
        } else {
            message.setContent(buildBody(text));
        }
        message.setSentDate(new Date());
        message.saveChanges();
        transport.sendMessage(message, message.getAllRecipients());
    }

    private MimeMultipart buildBody(String text) throws MessagingException {
        MimeBodyPart plain = new MimeBodyPart();
        plain.setText(text, "UTF-8");

        MimeBodyPart html = new MimeBodyPart();
        html.setContent(toHtml(text), "text/html; charset=UTF-8");

        MimeBodyPart image = new MimeBodyPart();
        image.setDataHandler(new DataHandler(new ByteArrayDataSource(imageBytes, imageType)));
        image.setContentID("<" + IMAGE_CID + ">");
        image.setDisposition(MimeBodyPart.INLINE);
        image.setFileName("school" + (imageType.equals("image/png") ? ".png"
                : imageType.equals("image/gif") ? ".gif" : ".jpg"));

        MimeMultipart related = new MimeMultipart("related");
        related.addBodyPart(html);
        related.addBodyPart(image);
        MimeBodyPart relatedPart = new MimeBodyPart();
        relatedPart.setContent(related);

        MimeMultipart alternative = new MimeMultipart("alternative");
        alternative.addBodyPart(plain);
        alternative.addBodyPart(relatedPart);
        return alternative;
    }

    private static String toHtml(String text) {
        String escaped = text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        Matcher m = URL.matcher(escaped);
        String linked = m.replaceAll(r -> Matcher.quoteReplacement("<a href=\"" + r.group() + "\">" + r.group() + "</a>"));
        return "<html><body style=\"font-family:Arial,sans-serif;font-size:15px;line-height:1.5\">"
                + "<p><img src=\"cid:" + IMAGE_CID + "\" alt=\"КодСтарт\" "
                + "style=\"max-width:100%;height:auto;border-radius:8px\"></p>"
                + "<div>" + linked.replace("\r\n", "\n").replace("\n", "<br>\n") + "</div>"
                + "</body></html>";
    }

    @Override
    public void close() throws MessagingException {
        transport.close();
    }
}
