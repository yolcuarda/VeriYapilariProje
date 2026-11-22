package utils;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class ValidatorTest {

    // isNotBlank
    @Test
    void isNotBlank_doluYaziGecerli() {
        assertTrue(Validator.isNotBlank("Arda"));
    }

    @Test
    void isNotBlank_nullGecersiz() {
        assertFalse(Validator.isNotBlank(null));
    }

    @Test
    void isNotBlank_sadeceBoslukGecersiz() {
        assertFalse(Validator.isNotBlank(" "));
    }

    // isValidPassword
    @Test
    void isValidPassword_altiKarakterGecerli() {
        assertTrue(Validator.isValidPassword("123456"));
    }

    @Test
    void isValidPassword_besKarakterGecersiz() {
        assertFalse(Validator.isValidPassword("12345"));
    }

    @Test
    void isValidPassword_nullGecersiz() {
        assertFalse(Validator.isValidPassword(null));
    }

    // isValidDateRange
    @Test
    void isValidDateRange_ayniGunGecerli() {
        LocalDate gun = LocalDate.of(2026, 10, 19);
        assertTrue(Validator.isValidDateRange(gun, gun));
    }

    @Test
    void isValidDateRange_baslangicBitistenSonraGecersiz() {
        assertFalse(Validator.isValidDateRange(
                LocalDate.of(2026, 10, 20), LocalDate.of(2026, 10, 19)));
    }

    // isPositive
    @Test
    void isPositive_sifirGecersiz() {
        assertFalse(Validator.isPositive(0));
    }

    // isValidDate
    @Test
    void isValidDate_olmayanTarihGecersiz() {
        assertFalse(Validator.isValidDate("31.02.2026"));
    }

    @Test
    void isValidDate_yanlisFormatGecersiz() {
        assertFalse(Validator.isValidDate("2026-10-19"));
    }

    // containsSeparator
    @Test
    void containsSeparator_ayracVarsaTrue() {
        assertTrue(Validator.containsSeparator("ali;veli"));
        assertTrue(Validator.containsSeparator(";"));
    }

    @Test
    void containsSeparator_ayracYoksaFalse() {
        assertFalse(Validator.containsSeparator("ali veli"));
        assertFalse(Validator.containsSeparator(""));
    }

    @Test
    void containsSeparator_nullFalse() {
        assertFalse(Validator.containsSeparator(null));
    }
}
