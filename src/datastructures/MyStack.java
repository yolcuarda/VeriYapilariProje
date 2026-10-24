package datastructures;

public class MyStack<T>{

    private static class Node<T>{
        T veri;
        Node<T> next;

        Node(T veri) {
            this.veri = veri;
        }
    }

    private Node<T> top;
    private int size;

    public void push(T veri){
        Node<T> yeni = new Node<T>(veri);
        yeni.next = top;
        top = yeni;
        size++;
    }

    public boolean isEmpty(){
        return top == null;
    }

    public int size(){
        return size;
    }

    public T peek(){
        if (isEmpty()){
            throw new RuntimeException("Stack Boş");
        }
        return top.veri;
    }

    public T pop(){
        if (isEmpty()) {
            throw new RuntimeException("Stack Boş");
        }
        T veri = top.veri;
        top = top.next;
        size--;
        return veri;
    }
}
