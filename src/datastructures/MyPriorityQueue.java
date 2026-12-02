package datastructures;

// Dizi tabanlı min-heap: compareTo'ya göre en küçük eleman en önce çıkar.
// Sıralı liste yerine heap seçildi, çünkü ekleme ve çıkarma O(n) değil O(log n).
public class MyPriorityQueue<T extends Comparable<? super T>> {

    private static final int DEFAULT_CAPACITY = 16;

    private T[] heap;
    private int size;

    @SuppressWarnings("unchecked")
    private T[] newArray(int capacity) {
        // Java generic dizi oluşturmaya izin vermediği için Comparable dizisi dönüştürülür
        return (T[]) new Comparable[capacity];
    }

    public MyPriorityQueue() {
        heap = newArray(DEFAULT_CAPACITY);
    }

    public void insert(T item) {
        if (item == null) {
            throw new IllegalArgumentException("Eleman null olamaz");
        }
        if (size == heap.length) {
            grow();
        }
        heap[size] = item;
        siftUp(size);
        size++;
    }

    public T peek() {
        if (isEmpty()) {
            throw new RuntimeException("Öncelik Kuyruğu Boş");
        }
        return heap[0];
    }

    // Kök alınır, yerine son eleman konup aşağı indirilir; böylece ağaçta boşluk kalmaz
    public T poll() {
        T top = peek();
        size--;
        heap[0] = heap[size];
        heap[size] = null;
        siftDown(0);
        return top;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    // i'nin ebeveyni (i - 1) / 2
    private void siftUp(int i) {
        while (i > 0) {
            int parent = (i - 1) / 2;
            if (heap[i].compareTo(heap[parent]) >= 0) {
                return;
            }
            swap(i, parent);
            i = parent;
        }
    }

    // i'nin çocukları 2i + 1 ve 2i + 2
    private void siftDown(int i) {
        while (2 * i + 1 < size) {
            int child = 2 * i + 1;
            if (child + 1 < size && heap[child + 1].compareTo(heap[child]) < 0) {
                child++;
            }
            if (heap[i].compareTo(heap[child]) <= 0) {
                return;
            }
            swap(i, child);
            i = child;
        }
    }

    private void swap(int i, int j) {
        T temp = heap[i];
        heap[i] = heap[j];
        heap[j] = temp;
    }

    private void grow() {
        T[] bigger = newArray(heap.length * 2);
        for (int i = 0; i < size; i++) {
            bigger[i] = heap[i];
        }
        heap = bigger;
    }
}
