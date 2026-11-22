package datastructures;

import java.util.function.BiConsumer;

public class MyHashMap<K, V> {

    private static class Node<K, V> {
        K key;
        V value;
        Node<K, V> next;

        Node(K key, V value) {
            this.key = key;
            this.value = value;
        }
    }

    private static final int DEFAULT_CAPACITY = 16;
    private static final double LOAD_FACTOR = 0.75;

    private Node<K, V>[] buckets;
    private int size;

    @SuppressWarnings("unchecked")
    public MyHashMap() {
        buckets = (Node<K, V>[]) new Node[DEFAULT_CAPACITY];
    }

    // Anahtarın hangi kutuya gideceğini hesaplar
    private int indexOf(K key, int length) {
        return (key.hashCode() & 0x7fffffff) % length;
    }

    // Anahtar varsa değeri günceller ve eski değeri döndürür, yoksa ekler ve null döndürür
    public V put(K key, V value) {
        if (key == null) {
            throw new IllegalArgumentException("Anahtar null olamaz");
        }
        int index = indexOf(key, buckets.length);
        for (Node<K, V> n = buckets[index]; n != null; n = n.next) {
            if (n.key.equals(key)) {
                V old = n.value;
                n.value = value;
                return old;
            }
        }
        Node<K, V> yeni = new Node<>(key, value);
        yeni.next = buckets[index];
        buckets[index] = yeni;
        size++;
        if (size > buckets.length * LOAD_FACTOR) {
            resize();
        }
        return null;
    }

    public V get(K key) {
        if (key == null) return null;
        for (Node<K, V> n = buckets[indexOf(key, buckets.length)]; n != null; n = n.next) {
            if (n.key.equals(key)) {
                return n.value;
            }
        }
        return null;
    }

    public boolean containsKey(K key) {
        if (key == null) return false;
        for (Node<K, V> n = buckets[indexOf(key, buckets.length)]; n != null; n = n.next) {
            if (n.key.equals(key)) {
                return true;
            }
        }
        return false;
    }

    // Silinen değeri döndürür, anahtar yoksa null
    public V remove(K key) {
        if (key == null) return null;
        int index = indexOf(key, buckets.length);
        Node<K, V> prev = null;
        for (Node<K, V> n = buckets[index]; n != null; n = n.next) {
            if (n.key.equals(key)) {
                if (prev == null) {
                    buckets[index] = n.next;
                } else {
                    prev.next = n.next;
                }
                size--;
                return n.value;
            }
            prev = n;
        }
        return null;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    // Tüm anahtar-değer çiftlerini gezer
    public void forEach(BiConsumer<K, V> action) {
        for (Node<K, V> head : buckets) {
            for (Node<K, V> n = head; n != null; n = n.next) {
                action.accept(n.key, n.value);
            }
        }
    }

    // Kutular dolunca dizi iki katına çıkar
    @SuppressWarnings("unchecked")
    private void resize() {
        Node<K, V>[] old = buckets;
        buckets = (Node<K, V>[]) new Node[old.length * 2];
        for (Node<K, V> head : old) {
            Node<K, V> n = head;
            while (n != null) {
                Node<K, V> next = n.next;
                int index = indexOf(n.key, buckets.length);
                n.next = buckets[index];
                buckets[index] = n;
                n = next;
            }
        }
    }
}
