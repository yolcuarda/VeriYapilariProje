package utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class TextUtilsTest {

    @Test
    void trim_sadeceUclariTemizler() {
        assertEquals("Ali Veli", TextUtils.trim(" \t Ali Veli\n "));
        assertEquals("", TextUtils.trim("   "));
        assertEquals("", TextUtils.trim(""));
    }

    @Test
    void split_bosAlanlariKorur() {
        assertArrayEquals(new String[]{"a", "", "b", ""}, TextUtils.split("a;;b;", ';'));
        assertArrayEquals(new String[]{""}, TextUtils.split("", ';'));
        assertArrayEquals(new String[]{"tek"}, TextUtils.split("tek", ';'));
    }

    @Test
    void indexOf_yoksaEksiBir() {
        assertEquals(1, TextUtils.indexOf("a:b:c", ':'));
        assertEquals(-1, TextUtils.indexOf("abc", ':'));
        assertTrue(TextUtils.contains("a@b.c", '@'));
        assertFalse(TextUtils.contains("", '@'));
    }

    @Test
    void replace_tumEslesmeleriDegistirir() {
        assertEquals("a b c", TextUtils.replace("a;b;c", ';', ' '));
    }

    @Test
    void toLower_turkceHarfleriCevirir() {
        assertEquals("çğiöşü ali1", TextUtils.toLower("ÇĞİÖŞÜ ALI1"));
        assertEquals(TextUtils.toLower("IŞIK"), TextUtils.toLower("ışık"));
    }

    @Test
    void toUpperAscii_kodlariBuyutur() {
        assertEquals("K7QM-2XPA", TextUtils.toUpperAscii("k7qm-2xpa"));
    }

    @Test
    void equalsIgnoreCase_hazirMetotlaAyniSonucuVerir() {
        String[] words = {"KITAP", "kıtap", "kitap", "KİTAP", "Çalış", "ÇALIŞ", "kita", "", "Şule", "sule"};
        for (String a : words) {
            for (String b : words) {
                assertEquals(a.equalsIgnoreCase(b), TextUtils.equalsIgnoreCase(a, b), a + " / " + b);
            }
        }
    }

    @Test
    void parseInt_gecerliSayilar() {
        assertEquals(0, TextUtils.parseInt("0"));
        assertEquals(-45, TextUtils.parseInt("-45"));
        assertEquals(Integer.MAX_VALUE, TextUtils.parseInt("2147483647"));
    }

    @Test
    void parseInt_gecersizMetindeHataVerir() {
        for (String text : new String[]{"", "-", "12a", " 1", "2147483648"}) {
            assertThrows(IllegalArgumentException.class, () -> TextUtils.parseInt(text));
        }
    }
}
