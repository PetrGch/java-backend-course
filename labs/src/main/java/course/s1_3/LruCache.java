package course.s1_3;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Least-recently-used cache in a few lines: LinkedHashMap in ACCESS order
 * moves an entry to the end on every get/put, and removeEldestEntry evicts
 * the head (the least recently used) after each insertion.
 */
public class LruCache<K, V> extends LinkedHashMap<K, V> {
    private final int maxEntries;

    public LruCache(int maxEntries) {
        super(16, 0.75f, true);   // true = access order, false = insertion order
        this.maxEntries = maxEntries;
    }

    @Override
    protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
        return size() > maxEntries;
    }
}
