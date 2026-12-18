package ru.school.mailer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CredentialsStoreTest {

    private static final char[] MASTER = "мастер-пароль-12+".toCharArray();

    @Test
    void savedCredentialsCanBeLoaded(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("credentials.enc");
        CredentialsStore.save(file, MASTER, new Credentials("school@yandex.ru", "app-pass"));
        Credentials loaded = CredentialsStore.load(file, MASTER);
        assertEquals("school@yandex.ru", loaded.login());
        assertEquals("app-pass", loaded.password());
    }

    @Test
    void wrongPasswordGivesGenericMessage(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("credentials.enc");
        CredentialsStore.save(file, MASTER, new Credentials("school@yandex.ru", "app-pass"));
        IOException e = assertThrows(IOException.class,
                () -> CredentialsStore.load(file, "неверный-пароль-123".toCharArray()));
        assertEquals("Неверный мастер-пароль или файл повреждён", e.getMessage());
    }

    @Test
    void toStringHidesPassword() {
        String text = new Credentials("school@yandex.ru", "app-pass").toString();
        assertFalse(text.contains("app-pass"));
    }
}
