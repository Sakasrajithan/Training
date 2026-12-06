import java.util.LinkedHashMap;

public class LRUCache {
    private final int capacity;
    private final LinkedHashMap<Integer, String> cache;

    public LRUCache(int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException("Invalid capacity");
        this.capacity = capacity;
        cache = new LinkedHashMap<>(capacity, 0.75f, true);
    }

    public void put(int key, String value) {
        cache.put(key, value);
        if (cache.size() > capacity) {
            int lruKey = cache.keySet().iterator().next();
            cache.remove(lruKey);
            System.out.println("Removed LRU key: " + lruKey);
        }
        System.out.println("Data inserted successfully.");
    }

    public void get(int key) {
        if (cache.containsKey(key)) {
            System.out.println("Cache Hit: " + cache.get(key));
        } else {
            System.out.println("Cache Miss");
        }
    }

    public void display() {
        if (cache.isEmpty()) System.out.println("Cache is empty.");
        else System.out.println("Cache: " + cache);
    }
}
