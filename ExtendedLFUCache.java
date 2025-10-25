import java.util.*;

// Class representing each frequency node
class FrequencyNode {
    int value;                       // Frequency count
    Set<Integer> items;              // Keys having this frequency

    FrequencyNode(int value) {
        this.value = value;
        this.items = new HashSet<>();
    }
}

// Class representing each cache item
class LFUItem {
    int data;                        // Actual data value
    int frequency;                   // Frequency of access
    boolean inCache;                 // Is it in cache now?

    LFUItem(int data, int frequency) {
        this.data = data;
        this.frequency = frequency;
        this.inCache = true;
    }
}

// Main cache class
class LFUCache {
    Map<Integer, LFUItem> byKey;                // Map key → LFUItem
    Map<Integer, FrequencyNode> freqMap;        // Map frequency → FrequencyNode
    FrequencyNode minFreq;                      // Track minimum frequency
    int size, capacity;

    // Constructor
    LFUCache(int capacity) {
        this.byKey = new HashMap<>();
        this.freqMap = new HashMap<>();
        this.minFreq = null;
        this.size = 0;
        this.capacity = capacity;
    }

    // Get or create a frequency node
    private FrequencyNode getNewNode(int value) {
        FrequencyNode node = new FrequencyNode(value);
        freqMap.put(value, node);
        return node;
    }

    // Delete a frequency node
    private void deleteNode(FrequencyNode node) {
        freqMap.remove(node.value);
    }

    // Access a key in the cache
    public int access(int key) {
        if (!byKey.containsKey(key) || !byKey.get(key).inCache) {
            throw new RuntimeException("No such key in cache!");
        }

        LFUItem tmp = byKey.get(key);
        FrequencyNode freqNode = freqMap.get(tmp.frequency);

        // Get or create the next frequency node
        FrequencyNode nextFreq = freqMap.getOrDefault(tmp.frequency + 1, getNewNode(tmp.frequency + 1));

        // Move key to higher frequency
        nextFreq.items.add(key);
        tmp.frequency = nextFreq.value;
        freqNode.items.remove(key);

        // If old freq node empty → remove it
        if (freqNode.items.isEmpty()) {
            if (freqNode == minFreq)
                minFreq = nextFreq;
            deleteNode(freqNode);
        }

        return tmp.data;
    }

    // Insert a key-value pair
    public void insert(int key, int value) {
        if (byKey.containsKey(key) && byKey.get(key).inCache) {
            throw new RuntimeException("Key already exists!");
        }

        // If cache full, remove LFU key
        if (size == capacity) {
            int deletedKey = minFreq.items.iterator().next();
            byKey.get(deletedKey).inCache = false;
            minFreq.items.remove(deletedKey);
            if (minFreq.items.isEmpty())
                deleteNode(minFreq);
            size--;
        }

        // If key existed before but was removed
        if (byKey.containsKey(key)) {
            LFUItem tmp = byKey.get(key);
            FrequencyNode freq = freqMap.getOrDefault(tmp.frequency + 1, getNewNode(tmp.frequency + 1));

            // Update minFreq
            if (minFreq == null || freq.value < minFreq.value)
                minFreq = freq;

            freq.items.add(key);
            tmp.inCache = true;
            tmp.frequency++;
        } else {
            // New key being inserted
            FrequencyNode freq = minFreq;
            if (freq == null || freq.value != 1) {
                freq = getNewNode(1);
                minFreq = freq;
            }
            freq.items.add(key);
            byKey.put(key, new LFUItem(value, 1));
        }

        size++;
    }

    // Print cache and frequency details
    public void printCache() {
        if (size == 0) {
            System.out.println("Cache is empty.");
            return;
        }

        System.out.println("=== Cache Contents ===");
        for (Map.Entry<Integer, LFUItem> entry : byKey.entrySet()) {
            LFUItem item = entry.getValue();
            if (item.inCache)
                System.out.println("Key: " + entry.getKey() + ", Data: " + item.data + ", Freq: " + item.frequency);
        }

        System.out.println("=== Frequency Map ===");
        for (Map.Entry<Integer, FrequencyNode> entry : freqMap.entrySet()) {
            System.out.print("Freq " + entry.getKey() + ": [ ");
            for (int k : entry.getValue().items)
                System.out.print(k + " ");
            System.out.println("]");
        }
        System.out.println("======================");
    }
}

// Main class for user interaction
public class ExtendedLFUCache {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter size of cache: ");
        int n = sc.nextInt();

        LFUCache cache = new LFUCache(n);

        while (true) {
            System.out.println("\nChoose an option: 1. Insert  2. Access  3. Print  4. Exit");
            int choice = sc.nextInt();

            try {
                if (choice == 1) {
                    System.out.print("Enter key and data: ");
                    int key = sc.nextInt();
                    int data = sc.nextInt();
                    cache.insert(key, data);
                    cache.printCache();
                } else if (choice == 2) {
                    System.out.print("Enter key to access: ");
                    int key = sc.nextInt();
                    cache.access(key);
                    cache.printCache();
                } else if (choice == 3) {
                    cache.printCache();
                } else if (choice == 4) {
                    System.out.println("Exiting...");
                    break;
                } else {
                    System.out.println("Invalid choice!");
                }
            } catch (RuntimeException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }

        sc.close();
    }
}
