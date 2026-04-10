/**
 * Demo: Distributed Cache with LRU eviction and Modulo distribution.
 *
 * Scenarios covered:
 *  1. Cache MISS  -> DB fetch -> cache populate
 *  2. Cache HIT   -> served from cache (no DB call)
 *  3. PUT         -> stored in cache node + DB
 *  4. LRU EVICT   -> capacity exceeded, least-recently-used key dropped
 */
public class Main {
    public static void main(String[] args) {

        Database db = new MockDatabase();
        DistributionStrategy strategy = new ModuloDistributionStrategy();

        // 3 nodes, each holding at most 2 entries — defaults to LRU eviction
        DistributedCache cache = new DistributedCache(3, 2, strategy, db);

        // To plug in a different eviction policy, just pass a factory — no class changes needed:
        // DistributedCache cache = new DistributedCache(3, 2, strategy, db, MRUEvictionPolicy::new);

        separator("Scenario 1 — Cache MISS (key not cached, fetched from DB)");
        cache.get("user:1");   // miss -> DB -> cache
        cache.get("user:2");   // miss -> DB -> cache

        separator("Scenario 2 — Cache HIT (same keys, now in cache)");
        cache.get("user:1");   // hit
        cache.get("user:2");   // hit

        separator("Scenario 3 — PUT (write-through to cache + DB)");
        cache.put("user:4", "Diana");
        cache.get("user:4");   // should be a HIT now

        separator("Scenario 4 — LRU Eviction (fill a node beyond capacity)");
        // Force keys to the same node by finding two keys that hash to the same node.
        // With 3 nodes: hash("product:1") % 3 and hash("product:2") % 3
        // Let's just demonstrate: put 3 keys into whichever nodes they land on.
        // The node that gets a 3rd entry must evict the LRU one.
        cache.get("product:1");   // miss -> DB -> cache (node A, slot 1)
        cache.get("product:2");   // miss -> DB -> cache (node B or A, slot 2)

        // Access product:1 again to make it the MRU so product:2 becomes LRU on its node
        cache.get("product:1");

        // Now push a new key that lands on the same node as product:2 and causes eviction
        // user:2 and product:2 — check which node each maps to via hash
        // We'll just add a key and let the system do the work
        cache.put("order:1", "Order-Alpha");  // may trigger eviction if node is full
        cache.put("order:2", "Order-Beta");   // may trigger eviction if node is full
        cache.put("order:3", "Order-Gamma");  // may trigger eviction if node is full

        separator("Scenario 5 — Key not in DB (returns null)");
        String missing = cache.get("ghost:99");
        System.out.println("    Result for 'ghost:99': " + missing);
    }

    private static void separator(String title) {
        System.out.println("=".repeat(60));
        System.out.println("  " + title);
        System.out.println("=".repeat(60));
    }
}
