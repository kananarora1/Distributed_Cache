import java.util.HashMap;
import java.util.Map;

public class MockDatabase implements Database {
    private final Map<String, String> store = new HashMap<>();

    public MockDatabase() {
        store.put("user:1", "Alice");
        store.put("user:2", "Bob");
        store.put("user:3", "Charlie");
        store.put("product:1", "Laptop");
        store.put("product:2", "Phone");
    }

    @Override
    public String get(String key) {
        System.out.println("  [DB] Fetching key='" + key + "' -> " + store.get(key));
        return store.get(key);
    }

    @Override
    public void put(String key, String value) {
        System.out.println("  [DB] Writing key='" + key + "' value='" + value + "'");
        store.put(key, value);
    }
}
