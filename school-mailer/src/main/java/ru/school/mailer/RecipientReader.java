package ru.school.mailer;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.IntStream;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class RecipientReader {

    private static final Logger LOG = LogManager.getLogger(RecipientReader.class);

    private static final Pattern EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$");
    private static final int MAX_NAME_LENGTH = 100;

    private record Entry(int line, Recipient recipient) {
    }

    private RecipientReader() {
    }

   public static List<Recipient> read(Path file) throws IOException {
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        Set<String> seen = new HashSet<>();

        return IntStream.range(0, lines.size())
                .mapToObj(i -> parseLine(i + 1, i == 0 ? withoutBom(lines.get(i)) : lines.get(i)))
                .flatMap(Optional::stream)
                .filter(entry -> isNew(entry, seen))
                .map(Entry::recipient)
                .toList();
    }

   private static String withoutBom(String line) {
        return line.startsWith("\uFEFF") ? line.substring(1) : line;
    }

     private static Optional<Entry> parseLine(int lineNumber, String rawLine) {
        String line = rawLine.strip();
        if (line.isEmpty() || line.startsWith("#")) {
            return Optional.empty();
        }

        String[] parts = line.split(";", 2);
        if (parts.length < 2) {
            warn(lineNumber, "нет разделителя ';' (ожидается email;имя)");
            return Optional.empty();
        }

        String email = parts[0].strip();
        String name = sanitizeName(parts[1]);

        if (!EMAIL.matcher(email).matches()) {
            warn(lineNumber, "некорректный адрес электронной почты");
            return Optional.empty();
        }
        if (name.isEmpty()) {
            warn(lineNumber, "не указано имя владельца ящика");
            return Optional.empty();
        }
        return Optional.of(new Entry(lineNumber, new Recipient(email, name)));
    }

   private static boolean isNew(Entry entry, Set<String> seen) {
        boolean added = seen.add(entry.recipient().email().toLowerCase(Locale.ROOT));
        if (!added) {
            warn(entry.line(), "дубликат адреса, пропущено");
        }
        return added;
    }

   private static String sanitizeName(String raw) {
        String name = raw.replaceAll("\\p{Cntrl}", " ").strip();
        return name.length() > MAX_NAME_LENGTH ? name.substring(0, MAX_NAME_LENGTH) : name;
    }

  private static void warn(int lineNumber, String reason) {
        LOG.warn("[!] Строка {} пропущена: {}", lineNumber, reason);
    }
}
