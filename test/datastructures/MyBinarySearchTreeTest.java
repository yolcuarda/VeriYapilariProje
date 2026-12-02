package datastructures;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class MyBinarySearchTreeTest {

    private static MyBinarySearchTree<Integer, String> agac() {
        MyBinarySearchTree<Integer, String> t = new MyBinarySearchTree<>();
        for (int k : new int[]{50, 30, 70, 20, 40, 60, 80}) t.insert(k, k + " ");
        return t;
    }

    private static String yaz(MyLinkedList<String> l) {
        StringBuilder sb = new StringBuilder();
        for (String s : l) sb.append(s);
        return sb.toString();
    }

    @Test
    void inorderSiraliGezer() {
        assertEquals("20 30 40 50 60 70 80 ", yaz(agac().inorder()));
    }

    @Test
    void ayniAnahtarIkisiniDeTutar() {
        MyBinarySearchTree<Integer, String> t = agac();
        t.insert(30, "x ");
        assertEquals("20 30 x 40 50 60 70 80 ", yaz(t.inorder()));
        assertEquals(8, t.size());
    }

    @Test
    void aralikSorgusuSinirlariDahilEder() {
        assertEquals("30 40 50 60 ", yaz(agac().rangeQuery(30, 60)));
        assertEquals("", yaz(agac().rangeQuery(51, 59)));
    }

    @Test
    void ikiCocukluKokVeYaprakSilinir() {
        MyBinarySearchTree<Integer, String> t = agac();
        assertTrue(t.remove(50));
        assertTrue(t.remove(20));
        assertTrue(t.remove(30));
        assertFalse(t.remove(99));
        assertEquals("40 60 70 80 ", yaz(t.inorder()));
        assertEquals(4, t.size());
        assertFalse(t.contains(50));
    }

    @Test
    void bosAgac() {
        MyBinarySearchTree<Integer, String> t = new MyBinarySearchTree<>();
        assertTrue(t.isEmpty());
        assertFalse(t.remove(1));
        assertTrue(t.inorder().isEmpty());
    }
}
