package ru.school.mailer;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class AppConfig {

    private final Properties props = new Properties();

    private AppConfig() {
    }

     public static AppConfig load(Path file) throws IOException {
        AppConfig config = new AppConfig();
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            config.props.load(reader);
        }
        return config;
    }

   public String get(String key) {
        String value = props.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("В config.properties не задан параметр: " + key);
        }
        return value.strip();
    }

   public String get(String key, String defaultValue) {
        String value = props.getProperty(key);
        return (value == null || value.isBlank()) ? defaultValue : value.strip();
    }

    public int getInt(String key, int defaultValue) {
        String value = props.getProperty(key);
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.strip());
        } catch (NumberFormatException e) {
            throw new IllegalStateException("Параметр " + key + " должен быть целым числом");
        }
    }

  public boolean getBool(String key, boolean defaultValue) {
        String value = props.getProperty(key);
        return (value == null || value.isBlank()) ? defaultValue : Boolean.parseBoolean(value.strip());
    }
}
