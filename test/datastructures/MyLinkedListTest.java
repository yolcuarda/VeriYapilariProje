package datastructures;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class MyLinkedListTest {

    private static MyLinkedList<String> liste(String... items) {
        MyLinkedList<String> l = new MyLinkedList<>();
        for (String s : items) l.add(s);
        return l;
    }

    private static String yaz(MyLinkedList<String> l) {
        StringBuilder sb = new StringBuilder();
        for (String s : l) sb.append(s);
        return sb.toString();
    }

    @Test
    void bosListedenSilmeFalseDoner() {
        assertFalse(liste().remove("a"));
    }

    @Test
    void tekElemanSilinincePeseEklenebilir() {
        MyLinkedList<String> l = liste("a");
        assertTrue(l.remove("a"));
        assertTrue(l.isEmpty());
        l.add("b");
        assertEquals("b", yaz(l));
    }

    @Test
    void bastanOrtadanSondanSilme() {
        MyLinkedList<String> l = liste("a", "b", "c", "d", "e");
        l.remove("a");
        l.remove("c");
        l.remove("e");
        // Son silindikten sonra kuyruk işaretçisi doğru mu?
        l.add("f");
        assertEquals("bdf", yaz(l));
        assertEquals(3, l.size());
    }

    @Test
    void arayaEkleme() {
        MyLinkedList<String> l = liste("b");
        l.add(0, "a");
        l.add(2, "d");
        l.add(2, "c");
        l.add("e");
        assertEquals("abcde", yaz(l));
        assertThrows(IndexOutOfBoundsException.class, () -> l.add(9, "x"));
    }

    @Test
    void getVeIndexOf() {
        MyLinkedList<String> l = liste("a", "b");
        assertEquals("b", l.get(1));
        assertEquals(1, l.indexOf("b"));
        assertEquals(-1, l.indexOf("z"));
        assertThrows(IndexOutOfBoundsException.class, () -> l.get(2));
    }
}
