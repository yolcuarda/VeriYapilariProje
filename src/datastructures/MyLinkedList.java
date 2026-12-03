package datastructures;

import java.util.Iterator;
import java.util.NoSuchElementException;

// Eleman sayısı önceden bilinmediği için dizi yerine bağlı düğüm kullanılır.
// Iterable olduğu için ekranlar listeyi for-each ile gezebilir, düğümleri görmez.
public class MyLinkedList<T> implements Iterable<T> {

    private static class Node<T> {
        T data;
        Node<T> next;

        Node(T data) {
            this.data = data;
        }
    }

    private Node<T> head;
    // Son düğüm tutulur ki sona ekleme listeyi baştan gezmeden O(1) olsun
    private Node<T> tail;
    private int size;

    // Yeni eleman sayısını döndürür
    public int add(T item) {
        Node<T> node = new Node<>(item);
        if (head == null) {
            head = node;
        } else {
            tail.next = node;
        }
        tail = node;
        size++;
        return size;
    }

    // Geri al işleminde silinen eleman eski yerine dönebilsin diye araya ekleme var
    public int add(int index, T item) {
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException("Geçersiz sıra: " + index);
        }
        if (index == size) {
            return add(item);
        }
        Node<T> node = new Node<>(item);
        if (index == 0) {
            node.next = head;
            head = node;
        } else {
            Node<T> prev = nodeAt(index - 1);
            node.next = prev.next;
            prev.next = node;
        }
        size++;
        return size;
    }

    // Eleman bulunup silindiyse true döndürür
    public boolean remove(T item) {
        Node<T> prev = null;
        for (Node<T> n = head; n != null; n = n.next) {
            if (same(n.data, item)) {
                if (prev == null) {
                    head = n.next;
                } else {
                    prev.next = n.next;
                }
                if (n == tail) {
                    tail = prev;
                }
                size--;
                return true;
            }
            prev = n;
        }
        return false;
    }

    // Sıra numarasıyla erişim düğümleri gezer: O(n); tüm liste için for-each daha hızlıdır
    public T get(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Geçersiz sıra: " + index);
        }
        return nodeAt(index).data;
    }

    // Eleman yoksa -1 döndürür
    public int indexOf(T item) {
        int index = 0;
        for (Node<T> n = head; n != null; n = n.next) {
            if (same(n.data, item)) {
                return index;
            }
            index++;
        }
        return -1;
    }

    // Arama indexOf'ta bir kez yazıldı, burada tekrarlanmadı
    public boolean contains(T item) {
        return indexOf(item) >= 0;
    }

    // Sayaç tutulur; her soruluşta düğümler tek tek sayılmaz
    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    // get(i) ile gezmek O(n²) olurdu; iterator kaldığı düğümü hatırlar
    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            private Node<T> current = head;

            @Override
            public boolean hasNext() {
                return current != null;
            }

            @Override
            public T next() {
                if (current == null) {
                    throw new NoSuchElementException();
                }
                T data = current.data;
                current = current.next;
                return data;
            }
        };
    }

    // get ve araya ekleme aynı yürüyüşü yaptığı için ortak
    private Node<T> nodeAt(int index) {
        Node<T> n = head;
        for (int i = 0; i < index; i++) {
            n = n.next;
        }
        return n;
    }

    // null elemanda equals çağrılıp hata çıkmasın diye
    private static boolean same(Object a, Object b) {
        return a == null ? b == null : a.equals(b);
    }
}
