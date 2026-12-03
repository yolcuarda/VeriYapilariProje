package utils;
import java.time.format.DateTimeParseException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class DateUtilsTest {

    @Test
    void format_turkFormatindaYazar() {
        LocalDate tarih = LocalDate.of(2026, 10, 19);
        assertEquals("19.10.2026", DateUtils.format(tarih));
    }
    @Test
    void parse_gecerliTarihiCevirir() {
        assertEquals(LocalDate.of(2026, 10, 19), DateUtils.parse("19.10.2026"));
    }

    @Test
    void parse_LocalDateDondurur() {
        LocalDate tarih = assertInstanceOf(LocalDate.class, DateUtils.parse("29.02.2028"));
        assertEquals(29, tarih.getDayOfMonth());
    }

    @Test
    void parse_olmayanTarihteHataVerir() {
        assertThrows(DateTimeParseException.class, () -> DateUtils.parse("31.02.2026"));
    }

    @Test
    void daysUntil_gelecekTarihPozitif() {
        LocalDate bugun = LocalDate.of(2026, 10, 19);
        assertEquals(6, DateUtils.daysUntil(LocalDate.of(2026, 10, 25), bugun));
    }

    @Test
    void daysUntil_gecmisTarihNegatif() {
        LocalDate bugun = LocalDate.of(2026, 10, 19);
        assertEquals(-4, DateUtils.daysUntil(LocalDate.of(2026, 10, 15), bugun));
    }

    @Test
    void isOverdue_dunGecmisSayilir() {
        LocalDate bugun = LocalDate.of(2026, 10, 19);
        assertTrue(DateUtils.isOverdue(LocalDate.of(2026, 10, 18), bugun));
    }

    @Test
    void isOverdue_bugunGecmisSayilmaz() {
        LocalDate bugun = LocalDate.of(2026, 10, 19);
        assertFalse(DateUtils.isOverdue(bugun, bugun));
    }
}