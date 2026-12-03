package datastructures;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class MyHashMapTest {

    @Test
    void yeniMapBostur() {
        MyHashMap<String, Integer> map = new MyHashMap<>();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    @Test
    void eklenenDegerGeriAlinir() {
        MyHashMap<String, Integer> map = new MyHashMap<>();
        map.put("arda", 21);
        assertEquals(Integer.valueOf(21), map.get("arda"));
        assertTrue(map.containsKey("arda"));
        assertEquals(1, map.size());
    }

    @Test
    void ayniAnahtarGuncellenirVeEskiDegerDoner() {
        MyHashMap<String, Integer> map = new MyHashMap<>();
        assertNull(map.put("arda", 1));
        assertEquals(Integer.valueOf(1), map.put("arda", 2));
        assertEquals(Integer.valueOf(2), map.get("arda"));
        assertEquals(1, map.size());
    }

    @Test
    void olmayanAnahtarNullDoner() {
        MyHashMap<String, Integer> map = new MyHashMap<>();
        assertNull(map.get("yok"));
        assertNull(map.remove("yok"));
        assertFalse(map.containsKey("yok"));
    }

    @Test
    void removeSilerVeDegeriDondurur() {
        MyHashMap<String, Integer> map = new MyHashMap<>();
        map.put("a", 1);
        map.put("b", 2);
        assertEquals(Integer.valueOf(1), map.remove("a"));
        assertFalse(map.containsKey("a"));
        assertTrue(map.containsKey("b"));
        assertEquals(1, map.size());
    }

    @Test
    void nullAnahtarIllegalArgumentExceptionVerir() {
        MyHashMap<String, Integer> map = new MyHashMap<>();
        assertThrows(IllegalArgumentException.class, () -> map.put(null, 1));
    }

    @Test
    void ayniKovayaDusenAnahtarlarKarismaz() {
        // "Aa" ve "BB" Java'da aynı hashCode'a sahiptir, aynı kovaya düşer
        assertEquals("Aa".hashCode(), "BB".hashCode());
        MyHashMap<String, Integer> map = new MyHashMap<>();
        map.put("Aa", 1);
        map.put("BB", 2);
        assertEquals(Integer.valueOf(1), map.get("Aa"));
        assertEquals(Integer.valueOf(2), map.get("BB"));

        map.remove("Aa");
        assertNull(map.get("Aa"));
        assertEquals(Integer.valueOf(2), map.get("BB"));
    }

    @Test
    void buyumeSonrasiTumElemanlarBulunur() {
        MyHashMap<String, Integer> map = new MyHashMap<>();
        for (int i = 0; i < 1000; i++) {
            map.put("k" + i, i);
        }
        assertEquals(1000, map.size());
        for (int i = 0; i < 1000; i++) {
            assertEquals(Integer.valueOf(i), map.get("k" + i));
        }
    }

    @Test
    void forEachTumCiftleriGezer() {
        MyHashMap<String, Integer> map = new MyHashMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        int[] toplam = {0};
        map.forEach((k, v) -> toplam[0] += v);
        assertEquals(6, toplam[0]);
    }

    @Test
    void getKonulanNesneyiAyniTipteDondurur() {
        MyHashMap<String, Object> map = new MyHashMap<>();
        LocalDate tarih = LocalDate.of(2026, 12, 2);
        map.put("tarih", tarih);
        map.put("sayi", 7);
        assertSame(tarih, assertInstanceOf(LocalDate.class, map.get("tarih")));
        assertInstanceOf(Integer.class, map.get("sayi"));
        assertNull(map.get("yok"));
    }
}
