package ru.school.mailer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class MessageTemplateTest {

    @Test
    void substitutesNameInGreeting(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("message.txt");
        Files.writeString(file, "Приглашаем на курсы!\n", StandardCharsets.UTF_8);
        MessageTemplate template = MessageTemplate.load(file, "Добрый день, {name}!");
        assertEquals("Добрый день, Анна!\n\nПриглашаем на курсы!", template.render("Анна"));
    }

    @Test
    void removesBomFromBody(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("message.txt");
        Files.writeString(file, "\uFEFFТекст", StandardCharsets.UTF_8);
        assertEquals("Привет\n\nТекст", MessageTemplate.load(file, "Привет").render("Анна"));
    }

    @Test
    void emptyFileIsError(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("message.txt");
        Files.writeString(file, "  \n", StandardCharsets.UTF_8);
        assertThrows(IOException.class, () -> MessageTemplate.load(file, "Привет"));
    }
}
