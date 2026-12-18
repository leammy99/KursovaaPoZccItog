package ru.school.mailer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class RecipientReaderTest {

   private static Path write(Path dir, String content) throws IOException {
        Path file = dir.resolve("recipients.csv");
        Files.writeString(file, content, StandardCharsets.UTF_8);
        return file;
    }

    @Test
    void readsValidRecipients(@TempDir Path dir) throws IOException {
        Path file = write(dir, "anna@mail.ru;Анна\nivan@gmail.com;Иван\n");
        List<Recipient> result = RecipientReader.read(file);
        assertEquals(List.of(new Recipient("anna@mail.ru", "Анна"),
                new Recipient("ivan@gmail.com", "Иван")), result);
    }

    @Test
    void skipsCommentsEmptyLinesAndBom(@TempDir Path dir) throws IOException {
        Path file = write(dir, "\uFEFF# комментарий\n\n   \nanna@mail.ru;Анна\n");
        assertEquals(List.of(new Recipient("anna@mail.ru", "Анна")), RecipientReader.read(file));
    }

    @Test
    void skipsInvalidLines(@TempDir Path dir) throws IOException {
        Path file = write(dir, "без-разделителя\nнеадрес;Имя\nanna@mail.ru;\nok@site.ru;Пётр\n");
        assertEquals(List.of(new Recipient("ok@site.ru", "Пётр")), RecipientReader.read(file));
    }

    @Test
    void skipsDuplicatesIgnoringCase(@TempDir Path dir) throws IOException {
        Path file = write(dir, "anna@mail.ru;Анна\nANNA@mail.ru;Анна вторая\n");
        List<Recipient> result = RecipientReader.read(file);
        assertEquals(1, result.size());
        assertEquals("Анна", result.get(0).name());
    }

    @Test
    void removesControlCharactersFromName(@TempDir Path dir) throws IOException {
        Path file = write(dir, "anna@mail.ru;Анна\u0007Иванова\n");
        assertEquals("Анна Иванова", RecipientReader.read(file).get(0).name());
    }

    @Test
    void truncatesLongName(@TempDir Path dir) throws IOException {
        Path file = write(dir, "anna@mail.ru;" + "а".repeat(150) + "\n");
        assertEquals(100, RecipientReader.read(file).get(0).name().length());
    }

    @Test
    void emptyFileGivesEmptyList(@TempDir Path dir) throws IOException {
        assertTrue(RecipientReader.read(write(dir, "")).isEmpty());
    }

    @Test
    void missingFileThrows(@TempDir Path dir) {
        assertThrows(NoSuchFileException.class, () -> RecipientReader.read(dir.resolve("missing.csv")));
    }
}
