package ru.school.mailer;

public record Credentials(String login, String password) {

    @Override
    public String toString() {
        return "Credentials[login=" + login + ", password=***]";
    }
}
