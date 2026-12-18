package ru.school.mailer;

import java.io.IOException;
import java.nio.charset.CharacterCodingException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import javax.mail.MessagingException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class Main {

    private static Logger log;

    private Main() {
    }

    public static void main(String[] args) {
        Path configPath = Path.of(args.length > 0 ? args[0] : "config.properties");
        try {
            run(configPath);
        } catch (NoSuchFileException e) {
            System.err.println("Ошибка: файл не найден: " + e.getFile());
            System.exit(1);
        } catch (CharacterCodingException e) {
            System.err.println("Ошибка: текстовые файлы должны быть сохранены в кодировке UTF-8.");
            System.exit(1);
        } catch (Exception e) {
            System.err.println("Ошибка: " + e.getMessage());
            System.exit(1);
        }
    }

    private static void run(Path configPath) throws Exception {
        AppConfig config = AppConfig.load(configPath);
        System.setProperty("mailer.log.file", config.get("log.file", "logs/mailer.log"));
        log = LogManager.getLogger(Main.class);

        List<Recipient> recipients = RecipientReader.read(Path.of(config.get("recipients.file")));
        MessageTemplate template = MessageTemplate.load(
                Path.of(config.get("message.file")), config.get("message.greeting"));
        String subject = config.get("message.subject");
        int maxPerRun = config.getInt("max.per.run", 50);
        long delayMs = config.getInt("delay.ms", 3000);

        String imageName = config.get("image.file", "");
        Path imagePath = imageName.isEmpty() ? null : Path.of(imageName);
        if (imagePath != null && !Files.isRegularFile(imagePath)) {
            throw new NoSuchFileException(imagePath.toString());
        }

        if (recipients.isEmpty()) {
            log.warn("В файле нет ни одного корректного адреса — отправлять некому.");
            return;
        }
        if (recipients.size() > maxPerRun) {
            throw new IllegalStateException("В файле " + recipients.size() + " адресатов, а лимит за один запуск — "
                    + maxPerRun + " (параметр max.per.run).");
        }
        log.info("Загружено адресатов: {}", recipients.size());
        log.info("Адресатов по почтовым доменам: {}", RecipientStats.describe(recipients));

        if (config.getBool("dry.run", true)) {
            dryRun(recipients, template, imagePath);
            return;
        }

         Credentials credentials = loadCredentials(Path.of(config.get("credentials.file")));
        send(config, credentials, recipients, template, subject, imagePath, delayMs);
    }

   private static void dryRun(List<Recipient> recipients, MessageTemplate template, Path imagePath) {
        log.info("РЕЖИМ ПРОВЕРКИ (dry.run=true): письма не отправляются.");
        log.info(imagePath == null ? "Картинка: не задана" : "Картинка в письме: " + imagePath);
        Recipient first = recipients.get(0);
        System.out.println("----- пример письма для " + first.email() + " -----");
        System.out.println(template.render(first.name()));
        System.out.println("-----");
        recipients.forEach(r -> log.info("Будет отправлено: {} ({})", r.email(), r.name()));
    }

    private static void send(AppConfig config, Credentials credentials, List<Recipient> recipients,
                             MessageTemplate template, String subject, Path imagePath, long delayMs)
            throws Exception {
        int sent = 0;
        int failed = 0;
        try (MailService mail = new MailService(
                config.get("smtp.host"), config.getInt("smtp.port", 465), config.getBool("smtp.ssl", true),
                config.get("sender.email"), config.get("sender.name"), credentials)) {

            if (imagePath != null) {
                mail.setImage(imagePath);
            }

            for (int i = 0; i < recipients.size(); i++) {
                Recipient r = recipients.get(i);
                try {
                    mail.send(r, subject, template.render(r.name()));
                    sent++;
                    log.info("Отправлено: {}", r.email());
                } catch (MessagingException e) {
                    failed++;
                    log.error("ОШИБКА для {}: {}", r.email(), e.getMessage());
                }
                if (i < recipients.size() - 1) {
                    Thread.sleep(delayMs);
                }
            }
        }
        log.info("Готово. Отправлено: {}, с ошибками: {}", sent, failed);
    }

  private static Credentials loadCredentials(Path file) throws IOException {
        String fromEnv = System.getenv("MAILER_MASTER_PASSWORD");
        char[] master = (fromEnv != null && !fromEnv.isEmpty())
                ? fromEnv.toCharArray()
                : SecretInput.readSecret("Мастер-пароль для расшифровки учётных данных: ");
        try {
            return CredentialsStore.load(file, master);
        } finally {
            Arrays.fill(master, '\0');
        }
    }
}
