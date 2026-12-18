package ru.school.mailer;

import java.io.Console;
import java.util.Scanner;

public final class SecretInput {

    private static Scanner scanner;

    private SecretInput() {
    }

   public static String readLine(String prompt) {
        Console console = System.console();
        if (console != null) {
            return console.readLine("%s", prompt);
        }
        System.out.print(prompt);
        return scanner().nextLine();
    }

    public static char[] readSecret(String prompt) {
        Console console = System.console();
        if (console != null) {
            return console.readPassword("%s", prompt);
        }
        System.out.println("[!] Консоль недоступна (запуск из IDE?) — вводимые символы будут видны.");
        System.out.print(prompt);
        return scanner().nextLine().toCharArray();
    }

   private static Scanner scanner() {
        if (scanner == null) {
            scanner = new Scanner(System.in);
        }
        return scanner;
    }
}
