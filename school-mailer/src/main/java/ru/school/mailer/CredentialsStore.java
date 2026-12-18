package ru.school.mailer;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.GeneralSecurityException;

public final class CredentialsStore {

     private CredentialsStore() {
    }

    public static void save(Path file, char[] masterPassword, Credentials credentials) throws IOException {
        try {
            String encrypted = CryptoUtil.encrypt(masterPassword, credentials.login() + "\n" + credentials.password());
            Files.createDirectories(file.toAbsolutePath().getParent());
            Files.writeString(file, encrypted + System.lineSeparator(), StandardCharsets.US_ASCII);
            restrictToOwner(file);
        } catch (GeneralSecurityException e) {
            throw new IOException("Не удалось зашифровать учётные данные", e);
        }
    }

  public static Credentials load(Path file, char[] masterPassword) throws IOException {
        String encoded = Files.readString(file, StandardCharsets.US_ASCII);
        try {
            String plain = CryptoUtil.decrypt(masterPassword, encoded);
            int separator = plain.indexOf('\n');
            if (separator < 0) {
                throw new IOException("Неверный формат файла с учётными данными");
            }
            return new Credentials(plain.substring(0, separator), plain.substring(separator + 1));
        } catch (GeneralSecurityException | IllegalArgumentException e) {
            throw new IOException("Неверный мастер-пароль или файл повреждён");
        }
    }

   private static void restrictToOwner(Path file) {
        try {
            Files.setPosixFilePermissions(file, PosixFilePermissions.fromString("rw-------"));
        } catch (UnsupportedOperationException | IOException ignored) {
        }
    }
}
