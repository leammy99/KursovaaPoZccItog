package ru.school.mailer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.security.GeneralSecurityException;
import org.junit.jupiter.api.Test;

class CryptoUtilTest {

    private static final char[] MASTER = "правильный-мастер-пароль".toCharArray();

    @Test
    void encryptThenDecryptReturnsOriginal() throws GeneralSecurityException {
        String encrypted = CryptoUtil.encrypt(MASTER, "login\npassword");
        assertEquals("login\npassword", CryptoUtil.decrypt(MASTER, encrypted));
    }

    @Test
    void sameTextEncryptsDifferentlyEachTime() throws GeneralSecurityException {
        assertNotEquals(CryptoUtil.encrypt(MASTER, "текст"), CryptoUtil.encrypt(MASTER, "текст"));
    }

    @Test
    void wrongMasterPasswordFails() throws GeneralSecurityException {
        String encrypted = CryptoUtil.encrypt(MASTER, "секрет");
        assertThrows(GeneralSecurityException.class,
                () -> CryptoUtil.decrypt("другой-мастер-пароль".toCharArray(), encrypted));
    }

    @Test
    void tooShortDataIsRejected() {
        assertThrows(GeneralSecurityException.class, () -> CryptoUtil.decrypt(MASTER, "AAAA"));
    }

    @Test
    void notBase64IsRejected() {
        assertThrows(IllegalArgumentException.class, () -> CryptoUtil.decrypt(MASTER, "###"));
    }
}
