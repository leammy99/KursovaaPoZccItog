package ru.school.mailer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class RecipientStatsTest {

    @Test
    void countsRecipientsByDomain() {
        List<Recipient> list = List.of(
                new Recipient("a@gmail.com", "А"),
                new Recipient("b@Gmail.com", "Б"),
                new Recipient("c@yandex.ru", "В"));
        assertEquals(Map.of("gmail.com", 2L, "yandex.ru", 1L), RecipientStats.countByDomain(list));
    }

    @Test
    void describeIsSortedByDomain() {
        List<Recipient> list = List.of(
                new Recipient("c@yandex.ru", "В"),
                new Recipient("a@gmail.com", "А"));
        assertEquals("gmail.com=1, yandex.ru=1", RecipientStats.describe(list));
    }

    @Test
    void emptyListGivesEmptyStats() {
        assertTrue(RecipientStats.countByDomain(List.of()).isEmpty());
        assertEquals("", RecipientStats.describe(List.of()));
    }
}
