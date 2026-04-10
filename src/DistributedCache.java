import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Entry point to the distributed cache.
 * Delegates routing to a DistributionStrategy and eviction to each node's EvictionPolicy.
 *
 * The eviction policy is injected via a Supplier so it can be swapped (LRU -> MRU -> LFU)
 * without touching this class. Each node gets its own independent policy instance.
 */
public class DistributedCache {
    private final List<CacheNode> nodes;
    private final DistributionStrategy strategy;
    private final Database database;

    /** Full constructor — caller chooses distribution strategy and eviction policy. */
    public DistributedCache(int numberOfNodes, int capacityPerNode,
                            DistributionStrategy strategy, Database database,
                            Supplier<EvictionPolicy<String>> evictionFactory) {
        this.strategy = strategy;
        this.database = database;
        this.nodes = new ArrayList<>();
        for (int i = 0; i < numberOfNodes; i++) {
            nodes.add(new CacheNode(i, capacityPerNode, evictionFactory.get()));
        }
        System.out.println("Cache initialised: " + numberOfNodes
                + " nodes, capacity=" + capacityPerNode + " each.\n");
    }

    /** Convenience constructor — defaults to LRU eviction. */
    public DistributedCache(int numberOfNodes, int capacityPerNode,
                            DistributionStrategy strategy, Database database) {
        this(numberOfNodes, capacityPerNode, strategy, database, LRUEvictionPolicy::new);
    }

    /**
     * Returns the value for the key.
     * On a cache miss, fetches from DB, populates the cache, then returns the value.
     */
    public String get(String key) {
        CacheNode node = strategy.getNode(key, nodes);
        System.out.println("GET '" + key + "' -> routed to Node-" + node.getId());
        String value = node.get(key);
        if (value == null) {
            value = database.get(key);
            if (value != null) node.put(key, value);
        }
        System.out.println("    => " + value + "\n");
        return value;
    }

    /**
     * Stores the key-value pair in the appropriate cache node and the database.
     */
    public void put(String key, String value) {
        CacheNode node = strategy.getNode(key, nodes);
        System.out.println("PUT '" + key + "' = '" + value + "' -> routed to Node-" + node.getId());
        node.put(key, value);
        database.put(key, value);
        System.out.println();
    }
}
