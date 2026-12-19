package course.s1_3;

import java.util.Objects;

/**
 * A teaching version of java.util.HashMap: an array of buckets, each bucket a
 * singly linked list of nodes (separate chaining). Not thread-safe; no tree bins.
 */
public class SimpleHashMap<K, V> {

    static final int DEFAULT_CAPACITY = 16;      // always a power of two
    static final float LOAD_FACTOR = 0.75f;

    static final class Node<K, V> {
        final int hash;
        final K key;
        V value;
        Node<K, V> next;

        Node(int hash, K key, V value, Node<K, V> next) {
            this.hash = hash; this.key = key; this.value = value; this.next = next;
        }
    }

    private Node<K, V>[] table;
    private int size;
    private int resizes;

    @SuppressWarnings("unchecked")
    public SimpleHashMap() {
        table = (Node<K, V>[]) new Node[DEFAULT_CAPACITY];
    }

    /** Same trick as java.util.HashMap: mix the high bits into the low bits. */
    static int spread(Object key) {
        int h = Objects.hashCode(key);           // null key -> 0
        return h ^ (h >>> 16);
    }

    /** capacity is a power of two, so (n - 1) & hash == hash % n, but faster. */
    private static int indexFor(int hash, int capacity) {
        return (capacity - 1) & hash;
    }

    public V get(Object key) {
        int h = spread(key);
        for (Node<K, V> n = table[indexFor(h, table.length)]; n != null; n = n.next) {
            if (n.hash == h && Objects.equals(n.key, key)) return n.value;   // hash first: cheap
        }
        return null;
    }

    public V put(K key, V value) {
        int h = spread(key);
        int i = indexFor(h, table.length);
        for (Node<K, V> n = table[i]; n != null; n = n.next) {
            if (n.hash == h && Objects.equals(n.key, key)) {   // existing key: replace value
                V old = n.value;
                n.value = value;
                return old;
            }
        }
        table[i] = new Node<>(h, key, value, table[i]);         // new key: prepend to the chain
        if (++size > table.length * LOAD_FACTOR) resize();
        return null;
    }

    public V remove(Object key) {
        int h = spread(key);
        int i = indexFor(h, table.length);
        Node<K, V> prev = null;
        for (Node<K, V> n = table[i]; n != null; prev = n, n = n.next) {
            if (n.hash == h && Objects.equals(n.key, key)) {
                if (prev == null) table[i] = n.next; else prev.next = n.next;
                size--;
                return n.value;
            }
        }
        return null;
    }

    /** Doubles the table and re-distributes every node: O(n), but rare, so put() is amortized O(1). */
    @SuppressWarnings("unchecked")
    private void resize() {
        Node<K, V>[] old = table;
        table = (Node<K, V>[]) new Node[old.length * 2];
        for (Node<K, V> head : old) {
            for (Node<K, V> n = head; n != null; ) {
                Node<K, V> next = n.next;
                int i = indexFor(n.hash, table.length);   // stays at i or moves to i + old.length
                n.next = table[i];
                table[i] = n;
                n = next;
            }
        }
        resizes++;
    }

    public int size()     { return size; }
    public int capacity() { return table.length; }
    public int resizes()  { return resizes; }

    /** Length of the longest chain: 1–2 with a good hashCode, size() with a terrible one. */
    public int longestChain() {
        int max = 0;
        for (Node<K, V> head : table) {
            int len = 0;
            for (Node<K, V> n = head; n != null; n = n.next) len++;
            max = Math.max(max, len);
        }
        return max;
    }
}
