package datastructures;

// İlk giren ilk çıkar (FIFO). Baştan çıkarma ve sona ekleme O(1) olsun diye
// iki uç da tutulur; dizi kullanılsaydı her çıkarmada kaydırma gerekirdi.
public class MyQueue<T> {

    private static class Node<T> {
        T data;
        Node<T> next;

        Node(T data) {
            this.data = data;
        }
    }

    private Node<T> front;
    private Node<T> rear;
    private int size;

    public void enqueue(T item) {
        Node<T> node = new Node<>(item);
        if (front == null) {
            front = node;
        } else {
            rear.next = node;
        }
        rear = node;
        size++;
    }

    public T dequeue() {
        T data = peek();
        front = front.next;
        if (front == null) {
            rear = null;
        }
        size--;
        return data;
    }

    // MyStack ile aynı davranış: boşken hata fırlatır
    public T peek() {
        if (isEmpty()) {
            throw new RuntimeException("Kuyruk Boş");
        }
        return front.data;
    }

    public boolean isEmpty() {
        return front == null;
    }

    public int size() {
        return size;
    }
}
