package bstmap;

import java.util.Iterator;
import java.util.Set;

public class BSTMap<K extends Comparable<K>, V> implements Map61B<K, V> {
    private class Node {
        K key;
        V value;
        Node left;
        Node right;
        Node(K k, V v, Node l, Node r) {
            key = k;
            value = v;
            left = l;
            right = r;
        }
    }

    Node root;
    int size = 0;

    BSTMap() {
        root = null;
        size = 0;
    }

    private void clearHelper(Node cur) {
        if (cur == null) {
            return;
        }
        clearHelper(cur.left);
        clearHelper(cur.right);
        cur.left = null;
        cur.right = null;
    }

    @Override
    public void clear() {
        clearHelper(root);
        root = null;
        size = 0;
    }

    @Override
    public boolean containsKey(K key) {
        Node cur = root;
        while (cur != null) {
            if (key.equals(cur.key)) {
                return true;
            }

            if (key.compareTo(cur.key) > 0) {
                cur = cur.right;
            } else {
                cur = cur.left;
            }
        }
        return false;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void put(K key, V value) {
        if (size == 0) {
            root = new Node(key, value, null, null);
            size += 1;
            return;
        }

        Node cur = root;

        while (true) {
            if (cur.key.equals(key)) {
                cur.value = value;
                return;
            }

            if (key.compareTo(cur.key) > 0) {
                if (cur.right == null) {
                    size += 1;
                    cur.right = new Node(key, value, null, null);
                }
                cur = cur.right;
            } else {
                if (cur.left == null) {
                    size += 1;
                    cur.left = new Node(key, value, null, null);
                }
                cur = cur.left;
            }
        }
    }

    @Override
    public V get(K key) {
        Node cur = root;
        while (cur != null) {
            if (key.equals(cur.key)) {
                return cur.value;
            }

            if (key.compareTo(cur.key) > 0) {
                cur = cur.right;
            } else {
                cur = cur.left;
            }
        }
        return null;
    }

    private void printInOrderHelper(Node cur) {
        if (cur == null) {
            return;
        }
        printInOrderHelper(cur.left);
        System.out.print(cur.value.toString() + ' ');
        printInOrderHelper(cur.right);
    }

    public void printInOrder() {
        printInOrderHelper(root);
    }

    @Override
    public V remove(K key, V value) {
        throw new UnsupportedOperationException();
    }

    public V remove(K key) {
        throw new UnsupportedOperationException();
    }

    public Set<K> keySet() {
        throw new UnsupportedOperationException();
    }

    public Iterator<K> iterator() {
        throw new UnsupportedOperationException();
    }
}
