package ru.school.mailer;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class MessageTemplate {

    private final String greeting;
   private final String body;

    private MessageTemplate(String greeting, String body) {
        this.greeting = greeting;
        this.body = body;
    }

   public static MessageTemplate load(Path file, String greeting) throws IOException {
        String text = Files.readString(file, StandardCharsets.UTF_8);
        if (!text.isEmpty() && text.charAt(0) == '\uFEFF') {
            text = text.substring(1);
        }
        text = text.strip();
        if (text.isEmpty()) {
            throw new IOException("Файл с текстом письма пуст: " + file);
        }
        return new MessageTemplate(greeting, text);
    }

   public String render(String name) {
        return (greeting + "\n\n" + body).replace("{name}", name);
    }
}
