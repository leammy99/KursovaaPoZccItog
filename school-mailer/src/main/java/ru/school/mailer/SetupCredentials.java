package ru.school.mailer;

import java.nio.file.Path;
import java.util.Arrays;

public final class SetupCredentials {

    private static final int MIN_MASTER_LENGTH = 12;

    private SetupCredentials() {
    }

    public static void main(String[] args) {
        Path file = Path.of(args.length > 0 ? args[0] : "data/credentials.enc");

        String login = SecretInput.readLine("Логин почтового ящика (например, school@yandex.ru): ").strip();
        char[] mailPassword = SecretInput.readSecret("Пароль приложения от почты: ");
        char[] master = SecretInput.readSecret("Придумайте мастер-пароль (от " + MIN_MASTER_LENGTH + " символов): ");
        char[] masterRepeat = SecretInput.readSecret("Повторите мастер-пароль: ");

        try {
            if (login.isEmpty() || mailPassword.length == 0) {
                throw new IllegalArgumentException("Логин и пароль не могут быть пустыми.");
            }
            if (!Arrays.equals(master, masterRepeat)) {
                throw new IllegalArgumentException("Мастер-пароли не совпадают.");
            }
            if (master.length < MIN_MASTER_LENGTH) {
                throw new IllegalArgumentException("Мастер-пароль слишком короткий (минимум " + MIN_MASTER_LENGTH + ").");
            }
            CredentialsStore.save(file, master, new Credentials(login, new String(mailPassword)));
            System.out.println("Готово. Зашифрованные учётные данные сохранены: " + file.toAbsolutePath());
        } catch (Exception e) {
            System.err.println("Ошибка: " + e.getMessage());
            System.exit(1);
        } finally {
            Arrays.fill(mailPassword, '\0');
            Arrays.fill(master, '\0');
            Arrays.fill(masterRepeat, '\0');
        }
    }
}
