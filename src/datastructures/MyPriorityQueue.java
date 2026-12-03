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

    // Sona konup yukarı taşınır; dizinin tamamı sıralanmaz. Yeni eleman sayısını döndürür.
    public int insert(T item) {
        if (item == null) {
            throw new IllegalArgumentException("Eleman null olamaz");
        }
        if (size == heap.length) {
            grow();
        }
        heap[size] = item;
        siftUp(size);
        size++;
        return size;
    }

    // En acil eleman hep köktedir, bu yüzden arama yapılmaz: O(1)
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

    // peek ve poll boşken hata fırlattığı için önce bu sorulur
    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    // i'nin ebeveyni (i - 1) / 2. Elemanın yerleştiği sırayı döndürür.
    private int siftUp(int i) {
        while (i > 0) {
            int parent = (i - 1) / 2;
            if (heap[i].compareTo(heap[parent]) >= 0) {
                return i;
            }
            i = swap(i, parent);
        }
        return i;
    }

    // i'nin çocukları 2i + 1 ve 2i + 2. Küçük çocukla yer değişir ki heap kuralı bozulmasın.
    private int siftDown(int i) {
        while (2 * i + 1 < size) {
            int child = 2 * i + 1;
            if (child + 1 < size && heap[child + 1].compareTo(heap[child]) < 0) {
                child++;
            }
            if (heap[i].compareTo(heap[child]) <= 0) {
                return i;
            }
            i = swap(i, child);
        }
        return i;
    }

    // Elemanın yeni sırasını döndürür, taşıma döngüsü oradan devam eder
    private int swap(int i, int j) {
        T temp = heap[i];
        heap[i] = heap[j];
        heap[j] = temp;
        return j;
    }

    // İki katına çıkarılır; birer birer büyüseydi her eklemede kopyalama gerekirdi
    private int grow() {
        T[] bigger = newArray(heap.length * 2);
        for (int i = 0; i < size; i++) {
            bigger[i] = heap[i];
        }
        heap = bigger;
        return heap.length;
    }
}
