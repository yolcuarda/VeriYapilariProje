package datastructures;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class MyPriorityQueueTest {

    @Test
    void kapasiteBuyurkenSiraBozulmaz() {
        MyPriorityQueue<Integer> q = new MyPriorityQueue<>();
        // 37 ile 101 aralarında asal: 0-100 arası her sayı karışık sırayla bir kez eklenir
        for (int i = 0; i < 101; i++) q.insert(i * 37 % 101);
        assertEquals(101, q.size());
        for (int i = 0; i < 101; i++) assertEquals(i, q.poll());
        assertTrue(q.isEmpty());
    }

    @Test
    void esitElemanlarKaybolmaz() {
        MyPriorityQueue<Integer> q = new MyPriorityQueue<>();
        q.insert(2);
        q.insert(1);
        q.insert(1);
        assertEquals(1, q.poll());
        assertEquals(1, q.poll());
        assertEquals(2, q.poll());
    }

    @Test
    void bosKuyrukVeNull() {
        MyPriorityQueue<Integer> q = new MyPriorityQueue<>();
        assertThrows(RuntimeException.class, q::poll);
        assertThrows(RuntimeException.class, q::peek);
        assertThrows(IllegalArgumentException.class, () -> q.insert(null));
    }
}
