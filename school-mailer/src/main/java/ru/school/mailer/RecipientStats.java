package ru.school.mailer;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public final class RecipientStats {

    private RecipientStats() {
    }

     public static Map<String, Long> countByDomain(List<Recipient> recipients) {
        return recipients.stream()
                .collect(Collectors.groupingBy(RecipientStats::domainOf, TreeMap::new, Collectors.counting()));
    }

    public static String describe(List<Recipient> recipients) {
        return countByDomain(recipients).entrySet().stream()
                .map(e -> e.getKey() + "=" + e.getValue())
                .collect(Collectors.joining(", "));
    }

   private static String domainOf(Recipient recipient) {
        String email = recipient.email();
        return email.substring(email.indexOf('@') + 1).toLowerCase(Locale.ROOT);
    }
}
