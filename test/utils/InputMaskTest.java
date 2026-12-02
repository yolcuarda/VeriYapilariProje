package utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InputMaskTest {

    @Test
    void gunVeAyDoluncaNoktaKendiliginden() {
        assertEquals("0", InputMask.DATE.format("0"));
        assertEquals("02.", InputMask.DATE.format("02"));
        assertEquals("02.12.", InputMask.DATE.format("02.12"));
        assertEquals("02.12.2026", InputMask.DATE.format("02122026"));
    }

    @Test
    void farkliAyiricilarNoktayaCevrilir() {
        assertEquals("02.12.26", InputMask.DATE.format("02/12/26"));
        assertEquals("02.12.26", InputMask.DATE.format("02,12,26"));
        assertEquals("02.", InputMask.DATE.format("02./"));
        assertEquals("02.05.", InputMask.DATE.format("2/5/"));
    }

    @Test
    void kalibaSigmayanYaziNullDoner() {
        assertNull(InputMask.DATE.format("021220261"));
        assertNull(InputMask.DATE.format("02a"));
        assertNull(InputMask.DATE.format("/"));
        assertNull(InputMask.TIME.format("09300"));
    }

    @Test
    void saatIkiNoktaylaBolunur() {
        assertEquals("09:", InputMask.TIME.format("09"));
        assertEquals("09:30", InputMask.TIME.format("0930"));
        assertEquals("09:30", InputMask.TIME.format("9.30"));
    }

    @Test
    void ortadakiGrupDuzeltilirkenEksikOlabilir() {
        assertTrue(InputMask.DATE.fits("02.1.2026"));
        assertTrue(InputMask.DATE.fits("02..2026"));
        assertFalse(InputMask.DATE.fits("021.12.2026"));
        assertFalse(InputMask.DATE.fits("02.12.2026."));
    }

    @Test
    void ikiHaneliYilTamamlanir() {
        assertEquals("02.12.2026", InputMask.completeYear("02.12.26"));
        assertEquals("02.12.2026", InputMask.completeYear("02.12.2026"));
        assertEquals("02.12.", InputMask.completeYear("02.12."));
        assertNull(InputMask.completeYear(null));
    }
}
