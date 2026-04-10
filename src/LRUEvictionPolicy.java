import java.util.LinkedHashMap;
import java.util.Map;

/**
 * LRU eviction: least recently accessed key is evicted first.
 * Uses a LinkedHashMap in access-order mode so the eldest entry is always the LRU one.
 */
public class LRUEvictionPolicy<K> implements EvictionPolicy<K> {

    // accessOrder=true -> LinkedHashMap reorders entries on every get/put
    private final LinkedHashMap<K, Boolean> tracker = new LinkedHashMap<>(16, 0.75f, true);

    @Override
    public void onAccess(K key) {
        tracker.get(key); // triggers reorder to most-recently-used position
    }

    @Override
    public void onInsert(K key) {
        tracker.put(key, Boolean.TRUE);
    }

    @Override
    public K evict() {
        if (tracker.isEmpty()) return null;
        K lruKey = tracker.keySet().iterator().next(); // first = least recently used
        tracker.remove(lruKey);
        return lruKey;
    }
}
