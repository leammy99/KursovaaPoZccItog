package ru.school.mailer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AppConfigTest {

    private static AppConfig config(Path dir, String content) throws IOException {
        Path file = dir.resolve("config.properties");
        Files.writeString(file, content, StandardCharsets.UTF_8);
        return AppConfig.load(file);
    }

    @Test
    void readsValues(@TempDir Path dir) throws IOException {
        AppConfig c = config(dir, "smtp.host= smtp.yandex.ru \nsmtp.port=465\ndry.run=false\n");
        assertEquals("smtp.yandex.ru", c.get("smtp.host"));
        assertEquals(465, c.getInt("smtp.port", 0));
        assertFalse(c.getBool("dry.run", true));
    }

    @Test
    void usesDefaultsForMissingOptionalValues(@TempDir Path dir) throws IOException {
        AppConfig c = config(dir, "");
        assertEquals("x", c.get("нет", "x"));
        assertEquals(50, c.getInt("max.per.run", 50));
        assertTrue(c.getBool("dry.run", true));
    }

    @Test
    void missingRequiredValueThrows(@TempDir Path dir) throws IOException {
        AppConfig c = config(dir, "");
        assertThrows(IllegalStateException.class, () -> c.get("smtp.host"));
    }

    @Test
    void nonNumericIntegerThrows(@TempDir Path dir) throws IOException {
        AppConfig c = config(dir, "delay.ms=abc\n");
        assertThrows(IllegalStateException.class, () -> c.getInt("delay.ms", 3000));
    }
}
