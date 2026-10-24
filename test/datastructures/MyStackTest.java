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
}