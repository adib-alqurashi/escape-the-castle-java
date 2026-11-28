/**
 * A hash table with separate chaining and string keys. It gives expected
 * constant-time lookup of rooms by name and items by identifier.
 *
 * @param <V> the value type
 */
public class SimpleHashMap<V> {
    private static class Entry<V> {
        private final String key;
        private V value;
        private Entry<V> next;

        Entry(String key, V value, Entry<V> next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }

    private static final int INITIAL_CAPACITY = 16;

    private Entry<V>[] table;
    private int size;

    @SuppressWarnings({"unchecked", "rawtypes"})
    public SimpleHashMap() {
        table = (Entry<V>[]) new Entry[INITIAL_CAPACITY];
    }

    private static int indexOf(String key, int capacity) {
        return (key.hashCode() & 0x7fffffff) % capacity;
    }

    /**
     * @param key the key to look up
     * @return the value stored for the key, or null when absent
     */
    public V get(String key) {
        if (key == null) {
            return null;
        }
        for (Entry<V> e = table[indexOf(key, table.length)]; e != null; e = e.next) {
            if (e.key.equals(key)) {
                return e.value;
            }
        }
        return null;
    }

    public boolean containsKey(String key) {
        if (key == null) {
            return false;
        }
        for (Entry<V> e = table[indexOf(key, table.length)]; e != null; e = e.next) {
            if (e.key.equals(key)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Stores a value, replacing any previous value for the same key.
     *
     * @param key   the key
     * @param value the value
     */
    public void put(String key, V value) {
        int index = indexOf(key, table.length);
        for (Entry<V> e = table[index]; e != null; e = e.next) {
            if (e.key.equals(key)) {
                e.value = value;
                return;
            }
        }
        table[index] = new Entry<V>(key, value, table[index]);
        size++;
        if (size * 4 > table.length * 3) {
            resize();
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void resize() {
        Entry<V>[] bigger = (Entry<V>[]) new Entry[table.length * 2];
        for (int i = 0; i < table.length; i++) {
            Entry<V> e = table[i];
            while (e != null) {
                Entry<V> following = e.next;
                int index = indexOf(e.key, bigger.length);
                e.next = bigger[index];
                bigger[index] = e;
                e = following;
            }
        }
        table = bigger;
    }

    public int size() {
        return size;
    }
}
