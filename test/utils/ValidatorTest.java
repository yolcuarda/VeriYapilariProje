package utils;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;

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
    void isValidPassword_tumKurallarSaglanincaGecerli() {
        assertTrue(Validator.isValidPassword("Abc.de"));
    }

    @Test
    void isValidPassword_besKarakterGecersiz() {
        assertFalse(Validator.isValidPassword("Abc.d"));
    }

    @Test
    void isValidPassword_eksikKuralGecersiz() {
        assertFalse(Validator.isValidPassword("abc.de"));
        assertFalse(Validator.isValidPassword("ABC.DE"));
        assertFalse(Validator.isValidPassword("Abc1de"));
        assertFalse(Validator.isValidPassword("Abc de"));
    }

    // isValidName
    @Test
    void isValidName_harfliAdlarGecerli() {
        assertTrue(Validator.isValidName("Çağrı Işık"));
        assertTrue(Validator.isValidName("M. Ayşe-Nur O'Connor"));
    }

    @Test
    void isValidName_sayiVeyaHarfsizGecersiz() {
        assertFalse(Validator.isValidName("Ali 2"));
        assertFalse(Validator.isValidName("3.14"));
        assertFalse(Validator.isValidName(" . "));
        assertFalse(Validator.isValidName(null));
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

    // containsControlChar
    @Test
    void containsControlChar_satirSonuVarsaTrue() {
        assertTrue(Validator.containsControlChar("ali\nveli"));
        assertTrue(Validator.containsControlChar("ali\rveli"));
        assertFalse(Validator.containsControlChar("ali veli"));
        assertFalse(Validator.containsControlChar(null));
    }

    // isValidEmail
    @Test
    void isValidEmail_gecerliAdresler() {
        assertTrue(Validator.isValidEmail("arda@gmail.com"));
        assertTrue(Validator.isValidEmail("ali.veli+1@uni.edu.tr"));
    }

    @Test
    void isValidEmail_gecersizAdresler() {
        assertFalse(Validator.isValidEmail(null));
        assertFalse(Validator.isValidEmail(""));
        assertFalse(Validator.isValidEmail("@"));
        assertFalse(Validator.isValidEmail("arda@ornek"));
        assertFalse(Validator.isValidEmail("arda@ornek.c"));
        assertFalse(Validator.isValidEmail("arda ornek@mail.com"));
        assertFalse(Validator.isValidEmail("arda..x@mail.com"));
        assertFalse(Validator.isValidEmail("arda@a@b.com"));
        assertFalse(Validator.isValidEmail("arda@mail.12"));
    }

    @Test
    void isValidEmail_bilinenSaglayicilarKabulEdilir() {
        assertTrue(Validator.isValidEmail("arda@hotmail.com"));
        assertTrue(Validator.isValidEmail("arda@outlook.com"));
        assertTrue(Validator.isValidEmail("arda@yahoo.com"));
        assertTrue(Validator.isValidEmail("arda@icloud.com"));
        assertTrue(Validator.isValidEmail("arda@yandex.com"));
        assertTrue(Validator.isValidEmail("Arda@GMAIL.COM"));
        assertTrue(Validator.isValidEmail("ogrenci@ogr.ktu.edu.tr"));
    }

    @Test
    void isValidEmail_uydurmaAlanAdlariReddedilir() {
        assertFalse(Validator.isValidEmail("asdf@qwe.xy"));
        assertFalse(Validator.isValidEmail("arda@ornek.com"));
        assertFalse(Validator.isValidEmail("arda@gmial.com"));
        assertFalse(Validator.isValidEmail("arda@gmail.con"));
        assertFalse(Validator.isValidEmail("arda@gmail.com.tr"));
        assertFalse(Validator.isValidEmail("arda@fakegmail.com"));
        assertFalse(Validator.isValidEmail("arda@edu.tr"));
        assertFalse(Validator.isValidEmail("arda@okuledu.tr"));
    }

    // isValidTimeRange
    @Test
    void isValidTimeRange_geceYarisiBitisDesteklenir() {
        assertTrue(Validator.isValidTimeRange(LocalTime.of(20, 0), LocalTime.MIDNIGHT));
        assertTrue(Validator.isValidTimeRange(LocalTime.MIDNIGHT, LocalTime.of(1, 0)));
        assertFalse(Validator.isValidTimeRange(LocalTime.MIDNIGHT, LocalTime.MIDNIGHT));
        assertFalse(Validator.isValidTimeRange(LocalTime.of(14, 0), LocalTime.of(13, 0)));
    }
}
