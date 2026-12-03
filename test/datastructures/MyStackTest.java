package datastructures;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class MyStackTest {

    @Test
    void yeniStackBostur(){
        MyStack<Integer> stack = new MyStack<>();
        assertTrue(stack.isEmpty());
        assertEquals(0, stack.size());
    }

    @Test
    void sonEklenenIlkCikar(){
        MyStack<Integer> stack = new MyStack<>();
        stack.push(1);
        stack.push(2);
        stack.push(3);
        assertEquals(3,stack.pop());
        assertEquals(2,stack.pop());
        assertEquals(1,stack.pop());
        assertTrue(stack.isEmpty());
    }

    @Test
    void peekElemaniCikarmaz(){
        MyStack<String> stack = new MyStack<>();
        stack.push("A");
        assertEquals("A", stack.peek());
        assertEquals(1, stack.size());
    }

    @Test
    void hataVerir(){
        MyStack<Integer> stack = new MyStack<>();
        assertThrows(RuntimeException.class, () -> stack.pop());
    }

    @Test
    void bosStacktePeekHataVerir() {
        MyStack<Integer> stack = new MyStack<>();
        assertThrows(RuntimeException.class, () -> stack.peek());
    }

    @Test
    void popSonrasiSizeAzalir() {
        MyStack<Integer> stack = new MyStack<>();
        stack.push(1);
        stack.push(2);
        stack.pop();
        assertEquals(1, stack.size());
    }

    @Test
    void pushPopPushSirasiDogru() {
        MyStack<Integer> stack = new MyStack<>();
        stack.push(1);
        stack.push(2);
        stack.pop();
        stack.push(3);
        assertEquals(3, stack.pop());
        assertEquals(1, stack.pop());
        assertTrue(stack.isEmpty());
    }

    @Test
    void cokSayidaElemanLifoKalir() {
        MyStack<Integer> stack = new MyStack<>();
        for (int i = 0; i < 1000; i++) {
            stack.push(i);
        }
        assertEquals(1000, stack.size());
        for (int i = 999; i >= 0; i--) {
            assertEquals(i, stack.pop());
        }
        assertTrue(stack.isEmpty());
    }

    @Test
    void cikanElemanEklenenTipteKalir() {
        MyStack<Object> stack = new MyStack<>();
        stack.push("metin");
        stack.push(42);
        assertInstanceOf(Integer.class, stack.peek());
        assertInstanceOf(Integer.class, stack.pop());
        String s = assertInstanceOf(String.class, stack.pop());
        assertEquals("metin", s);
    }
}