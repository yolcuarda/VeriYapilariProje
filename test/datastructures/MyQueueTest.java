package datastructures;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class MyQueueTest {

    @Test
    void ilkGirenIlkCikar() {
        MyQueue<Integer> q = new MyQueue<>();
        q.enqueue(1);
        q.enqueue(2);
        assertEquals(1, q.peek());
        assertEquals(1, q.dequeue());
        q.enqueue(3);
        assertEquals(2, q.dequeue());
        assertEquals(3, q.dequeue());
        assertTrue(q.isEmpty());
    }

    @Test
    void bosaldiktanSonraTekrarKullanilir() {
        MyQueue<Integer> q = new MyQueue<>();
        q.enqueue(1);
        q.dequeue();
        q.enqueue(2);
        assertEquals(1, q.size());
        assertEquals(2, q.dequeue());
    }

    @Test
    void bosKuyrukHataFirlatir() {
        MyQueue<Integer> q = new MyQueue<>();
        assertThrows(RuntimeException.class, q::dequeue);
        assertThrows(RuntimeException.class, q::peek);
    }
}
