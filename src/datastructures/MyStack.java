package datastructures;

// Son giren ilk çıkar (LIFO). Geri al işleminde en son değişiklik ilk gerektiği için seçildi.
// Bağlı düğüm kullanılır ki yığın dolmasın ve dizi büyütmek gerekmesin.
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

    // Başa eklenir, çünkü tek yönlü listede en hızlı uç baştır: O(1). Yeni eleman sayısını döndürür.
    public int push(T veri){
        Node<T> yeni = new Node<T>(veri);
        yeni.next = top;
        top = yeni;
        size++;
        return size;
    }

    // pop ve peek hata fırlatmadan önce sorulabilsin diye
    public boolean isEmpty(){
        return top == null;
    }

    // Sayaç tutulur; her soruluşta düğümler tek tek sayılmaz
    public int size(){
        return size;
    }

    // Elemanı çıkarmadan bakmak için
    public T peek(){
        if (isEmpty()){
            throw new RuntimeException("Stack Boş");
        }
        return top.veri;
    }

    // Boşken null yerine hata: yığında null saklanmışsa boşlukla karışmasın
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
