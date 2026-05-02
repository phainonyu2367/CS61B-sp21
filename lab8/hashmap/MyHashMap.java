package hashmap;

import java.util.*;

/**
 *  A hash table-backed Map implementation. Provides amortized constant time
 *  access to elements via get(), remove(), and put() in the best case.
 *
 *  Assumes null keys will never be inserted, and does not resize down upon remove().
 *  @author YOUR NAME HERE
 */
public class MyHashMap<K, V> implements Map61B<K, V> {

    /**
     * Protected helper class to store key/value pairs
     * The protected qualifier allows subclass access
     */
    protected class Node {
        K key;
        V value;

        Node(K k, V v) {
            key = k;
            value = v;
        }
    }

    private int floorMod(int a, int b) {
        if (a >= 0) {
            return a % b;
        } else {
            return b % (b - ((-a) % b));
        }
    }

    /* Instance Variables */
    private Collection<Node>[] buckets;
    private int size;
    private final double loadFactor;
    private int mapSize;
    private Set<K> keySet;
    // You should probably define some more!

    /** Constructors */
    public MyHashMap() {
        mapSize = 0;
        size = 16;
        loadFactor = 0.75;
        buckets = createTable(size);
        keySet = new HashSet<K>();
        for (int i = 0; i < size; i += 1) {
            buckets[i] = createBucket();
        }
    }

    public MyHashMap(int initialSize) {
        mapSize = 0;
        size = initialSize;
        loadFactor = 0.75;
        buckets = createTable(size);
        keySet = new HashSet<K>();
        for (int i = 0; i < size; i += 1) {
            buckets[i] = createBucket();
        }
    }

    /**
     * MyHashMap constructor that creates a backing array of initialSize.
     * The load factor (# items / # buckets) should always be <= loadFactor
     *
     * @param initialSize initial size of backing array
     * @param maxLoad maximum load factor
     */
    public MyHashMap(int initialSize, double maxLoad) {
        mapSize = 0;
        size = initialSize;
        loadFactor = maxLoad;
        keySet = new HashSet<K>();
        buckets = createTable(size);
        for (int i = 0; i < size; i += 1) {
            buckets[i] = createBucket();
        }
    }

    /**
     * Returns a new node to be placed in a hash table bucket
     */
    private Node createNode(K key, V value) {
        return null;
    }

    /**
     * Returns a data structure to be a hash table bucket
     *
     * The only requirements of a hash table bucket are that we can:
     *  1. Insert items (`add` method)
     *  2. Remove items (`remove` method)
     *  3. Iterate through items (`iterator` method)
     *
     * Each of these methods is supported by java.util.Collection,
     * Most data structures in Java inherit from Collection, so we
     * can use almost any data structure as our buckets.
     *
     * Override this method to use different data structures as
     * the underlying bucket type
     *
     * BE SURE TO CALL THIS FACTORY METHOD INSTEAD OF CREATING YOUR
     * OWN BUCKET DATA STRUCTURES WITH THE NEW OPERATOR!
     */
    protected Collection<Node> createBucket() {
        return new LinkedList<Node>(); // ADT, can't instantiate
    }

    /**
     * Returns a table to back our hash table. As per the comment
     * above, this table can be an array of Collection objects
     *
     * BE SURE TO CALL THIS FACTORY METHOD WHEN CREATING A TABLE SO
     * THAT ALL BUCKET TYPES ARE OF JAVA.UTIL.COLLECTION
     *
     * @param tableSize the size of the table to create
     */
    private Collection<Node>[] createTable(int tableSize) {
        return new Collection[tableSize];
    }

    @Override
    public void clear() {
        for (int i = 0; i < size; i += 1) {
            buckets[i] = null;
        }
        mapSize = 0;
        keySet.clear();
    }

    private void resize(int newSize) {
        Collection<Node>[] newCollection = createTable(newSize);
        for (int i = 0; i < newSize; i += 1) {
            newCollection[i] = createBucket();
        }
        for (int i = 0; i < size; i += 1) {
            for (Node n: buckets[i]) {
                newCollection[floorMod(n.key.hashCode(), newSize)].add(n);
            }
        }
        buckets = newCollection;
        size = newSize;
    }

    @Override
    public boolean containsKey(K key) {
        return keySet.contains(key);
    }

    @Override
    public V get(K key) {
        int hashCode = key.hashCode();
        if (buckets[floorMod(hashCode, size)] == null) {
            return null;
        }
        for (Node n: buckets[floorMod(hashCode, size)]) {
            if(key.equals(n.key)) {
                return n.value;
            }
        }
        return null;
    }

    @Override
    public int size() {
        return mapSize;
    }

    @Override
    public void put(K key, V value) {
        if (!keySet.contains(key)) {
            keySet.add(key);
            if ((double) (mapSize + 1) / size >= loadFactor) {
                resize(2 * size);
            }
            Node n = new Node(key, value);
            int idx = floorMod(key.hashCode(), size);
            int keyHashCode = key.hashCode();
            buckets[idx].add(n);
            mapSize += 1;
        } else {
            int idx = floorMod(key.hashCode(), size);
            for (Node n: buckets[idx]) {
                if (key.equals(n.key)) {
                    n.value = value;
                    return;
                }
            }
        }
    }

    @Override
    public Set<K> keySet() {
        return keySet;
    }

    @Override
    public Iterator<K> iterator() {
        return keySet.iterator();
    }

    private int min(int a, int b) {
        return a >= b? b: a;
    }


    @Override
    public V remove(K key) {
        if (!keySet.contains(key)) {
            return null;
        } else {
            for (Node n: buckets[floorMod(key.hashCode(), size)]) {
                if (key.equals(n.key)) {
                    if (mapSize - 1 < min(size / 4, 16)) {
                        resize(size / 2);
                    }
                    V value = n.value;
                    keySet.remove(key);
                    mapSize -= 1;
                    buckets[floorMod(key.hashCode(), size)].remove(n);
                    return value;
                }
            }
        }
        return null;
    }

    @Override
    public V remove(K key, V value) {
        if (keySet.contains(key)) {
            return null;
        } else {
            for (Node n: buckets[floorMod(key.hashCode(), size)]) {
                if (key.equals(n.key)) {
                    if (n.value.equals(value)) {
                        if (mapSize - 1 < min(size / 4, 16)) {
                            resize(size / 2);
                        }
                        keySet.remove(key);
                        buckets[floorMod(key.hashCode(), size)].remove(n);
                        mapSize -= 1;
                        return value;
                    }
                }
            }
        }
        return null;
    }
}
