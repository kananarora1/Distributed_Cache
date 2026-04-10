import java.util.HashMap;
import java.util.Map;

/**
 * A single cache node with a fixed capacity and a pluggable eviction policy.
 */
public class CacheNode {
    private final int id;
    private final int capacity;
    private final Map<String, String> store = new HashMap<>();
    private final EvictionPolicy<String> evictionPolicy;

    public CacheNode(int id, int capacity, EvictionPolicy<String> evictionPolicy) {
        this.id = id;
        this.capacity = capacity;
        this.evictionPolicy = evictionPolicy;
    }

    /** Returns the cached value, or null on a cache miss. */
    public String get(String key) {
        if (store.containsKey(key)) {
            evictionPolicy.onAccess(key);
            System.out.println("  [Node-" + id + "] HIT  key='" + key + "' -> " + store.get(key));
            return store.get(key);
        }
        System.out.println("  [Node-" + id + "] MISS key='" + key + "'");
        return null;
    }

    /** Stores a key-value pair, evicting the LRU entry if at capacity. */
    public void put(String key, String value) {
        if (!store.containsKey(key) && store.size() >= capacity) {
            String evicted = evictionPolicy.evict();
            store.remove(evicted);
            System.out.println("  [Node-" + id + "] EVICT key='" + evicted + "'");
        }

        boolean isUpdate = store.containsKey(key);
        store.put(key, value);

        if (isUpdate) {
            evictionPolicy.onAccess(key);
        } else {
            evictionPolicy.onInsert(key);
        }
        System.out.println("  [Node-" + id + "] STORE key='" + key + "' value='" + value + "'");
    }

    public int getId() { return id; }
}
