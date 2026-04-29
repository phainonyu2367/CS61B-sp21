package bstmap;

import java.util.Iterator;
import java.util.Set;

public class BSTMap<K extends Comparable<K>, V> implements Map61B<K, V> {
    private class Node {
        K key;
        V value;
        Node left;
        Node right;
        Node parent;
        boolean red;

        Node(K k, Node p, boolean m_r) {
            key = k;
            parent = p;
            red = m_r;
        }
    }

    private void rotateLeft(Node n) {
        Node parent = n.parent;
        Node right = n.right;
        assert (n.right != null);
        if (parent != null) {
            right.parent = parent;
            if (parent.right == n){
                parent.right = right;
            } else {
                parent.left = right;
            }
        } else {
            root = right;
            right.parent = null;
        }
        n.parent = right;
        n.right = right.left;
        right.left = n;
        if (n.right != null) {
            n.right.parent = n;
        }
    }

    private void rotateRight(Node n) {
        Node parent = n.parent;
        Node left = n.left;
        assert left != null;
        if (parent != null) {
            left.parent = parent;
            if (parent.right == n) {
                parent.right = left;
            } else {
                parent.left = left;
            }
        } else {
            root = left;
            left.parent = null;
        }

        n.parent = left;
        n.left = left.right;
        left.right = n;
        if (n.left != null) {
            n.left.parent = n;
        }
    }

    private Node root;
    private int size;

    public BSTMap() {
        size = 0;
        root = null;
    }

    private void clearHelper(Node cur) {
        if (cur == null) {
            return;
        }
        clearHelper(cur.left);
        clearHelper(cur.right);
        cur.left = null;
        cur.right = null;
        cur.parent = null;
    }

    @Override
    public void clear() {
        clearHelper(root);
        size = 0;
        root = null;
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

    private void flip(Node cur) {
        if (cur.parent != null) {
            cur.parent.red = !cur.parent.red;
        }
        cur.left.red = !cur.right.red;
        cur.right.red = !cur.right.red;
    }

    private void treeMaintain(Node cur) {
        while (cur != null) {
            if (cur.left == null && cur.right == null) {
                cur = cur.parent;
                continue;
            }

            if (cur.left == null && cur.right.red) {
                rotateLeft(cur);
                cur.parent.red = cur.red;
                cur.red = true;
                cur = cur.parent.parent;
                continue;
            }

            if (cur.left != null && cur.left.red && cur.left.left != null && cur.left.red) {
                rotateRight(cur);
                cur = cur.parent;
                continue;
            }

            if (cur.left != null && cur.left.red && cur.right != null && cur.right.red) {
                flip(cur);
                cur = cur.parent;
                continue;
            }

            cur = cur.parent;
        }
    }


    @Override
    public void put(K key, V value) {
        if (size == 0) { // special handle for empty RB-Tree cases.
            root = new Node(key, null, false);
        }

        Node cur = root;
        while (true) {
            if (key.equals(cur.key)) {
                cur.value = value;
                break;
            }

            if (key.compareTo(cur.key) > 0) {
                if (cur.right == null) {
                    cur.right = new Node(key, cur, true);
                }
                cur = cur.right;
            } else {
                if (cur.left == null) {
                    cur.left = new Node(key, cur, true);
                }
                cur = cur.left;
            }
        } // when the loop ends, the cur object is always the newly added node

        size += 1;
        treeMaintain(cur);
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

    @Override
    public V remove(K key, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(K key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Set<K> keySet() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Iterator<K> iterator() {
        throw new UnsupportedOperationException();
    }
}
