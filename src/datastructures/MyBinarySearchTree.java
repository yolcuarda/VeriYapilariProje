package datastructures;

// Küçük anahtarlar solda, büyükler sağda durur; bu sayede veriler sıralı gezilir
// ve aralık sorgusunda aralık dışındaki dallara hiç girilmez.
public class MyBinarySearchTree<K extends Comparable<? super K>, V> {

    private static class Node<K, V> {
        K key;
        // Aynı tarihte birden fazla görev olabildiği için her düğüm bir liste tutar
        MyLinkedList<V> values = new MyLinkedList<>();
        Node<K, V> left;
        Node<K, V> right;

        Node(K key) {
            this.key = key;
        }
    }

    private Node<K, V> root;
    private int size;

    public void insert(K key, V value) {
        if (key == null) {
            throw new IllegalArgumentException("Anahtar null olamaz");
        }
        root = insert(root, key, value);
        size++;
    }

    private Node<K, V> insert(Node<K, V> node, K key, V value) {
        if (node == null) {
            node = new Node<>(key);
        }
        int cmp = key.compareTo(node.key);
        if (cmp < 0) {
            node.left = insert(node.left, key, value);
        } else if (cmp > 0) {
            node.right = insert(node.right, key, value);
        } else {
            node.values.add(value);
        }
        return node;
    }

    // Anahtarı ve altındaki tüm değerleri siler, anahtar yoksa false döndürür
    public boolean remove(K key) {
        Node<K, V> node = find(key);
        if (node == null) {
            return false;
        }
        size -= node.values.size();
        root = remove(root, key);
        return true;
    }

    private Node<K, V> remove(Node<K, V> node, K key) {
        int cmp = key.compareTo(node.key);
        if (cmp < 0) {
            node.left = remove(node.left, key);
        } else if (cmp > 0) {
            node.right = remove(node.right, key);
        } else {
            if (node.left == null) {
                return node.right;
            }
            if (node.right == null) {
                return node.left;
            }
            // İki çocuk varsa yerine sağ dalın en küçüğü geçer, sıralama bozulmaz
            Node<K, V> next = node.right;
            while (next.left != null) {
                next = next.left;
            }
            node.key = next.key;
            node.values = next.values;
            node.right = remove(node.right, next.key);
        }
        return node;
    }

    public boolean contains(K key) {
        return find(key) != null;
    }

    private Node<K, V> find(K key) {
        Node<K, V> node = key == null ? null : root;
        while (node != null) {
            int cmp = key.compareTo(node.key);
            if (cmp == 0) {
                return node;
            }
            node = cmp < 0 ? node.left : node.right;
        }
        return null;
    }

    // Tüm değerleri anahtar sırasıyla döndürür
    public MyLinkedList<V> inorder() {
        MyLinkedList<V> result = new MyLinkedList<>();
        inorder(root, result);
        return result;
    }

    private void inorder(Node<K, V> node, MyLinkedList<V> result) {
        if (node == null) {
            return;
        }
        inorder(node.left, result);
        addAll(node, result);
        inorder(node.right, result);
    }

    // from ve to dahil, aradaki değerleri sıralı döndürür
    public MyLinkedList<V> rangeQuery(K from, K to) {
        MyLinkedList<V> result = new MyLinkedList<>();
        rangeQuery(root, from, to, result);
        return result;
    }

    private void rangeQuery(Node<K, V> node, K from, K to, MyLinkedList<V> result) {
        if (node == null) {
            return;
        }
        int cmpFrom = from.compareTo(node.key);
        int cmpTo = to.compareTo(node.key);
        if (cmpFrom < 0) {
            rangeQuery(node.left, from, to, result);
        }
        if (cmpFrom <= 0 && cmpTo >= 0) {
            addAll(node, result);
        }
        if (cmpTo > 0) {
            rangeQuery(node.right, from, to, result);
        }
    }

    private void addAll(Node<K, V> node, MyLinkedList<V> result) {
        for (V value : node.values) {
            result.add(value);
        }
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }
}
