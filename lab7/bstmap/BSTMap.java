package bstmap;

import java.util.Iterator;
import java.util.Set;

public class BSTMap<K extends Comparable<K>, V> implements Map61B<K, V> {
    private class Node {
        boolean redLinked;
        K key;
        V value;
        Node left;
        Node right;
        Node parent;

        Node(K k, V v, Node l, Node r, boolean red, Node p) {
            key = k;
            value = v;
            left = l;
            right = r;
            redLinked = red;
            parent = p;
        }

        public void flip() {
            redLinked = !redLinked;
            if (left != null) {
                left.redLinked = !left.redLinked;
            }
            if (right != null) {
                right.redLinked = !right.redLinked;
            }
        }

        public void rotateLeft() {
            assert right != null;
            if (parent == null) {
                parent = right;
                right = right.left;
                parent.left = this;
                if (right != null) {
                    right.parent = this;
                }
                parent.parent = null;
                root = parent;
                parent.redLinked = false;
                return;
            }

            if (this == parent.right) {
                right.parent = parent;
                parent.right = right;
            } else {
                right.parent = parent;
                parent.left = right;
            }
            right.left = this;
            parent = right;
            right = right.left;
            right.parent = this;
        }

        public void rotateRight() {
            assert left != null;
            if (parent == null) {
                parent = left;
                left = left.right;
                parent.right = this;
                if (left != null) {
                    left.parent = this;
                }
                parent.parent = null;
                root = parent;
                parent.redLinked = false;
                return;
            }

            if (this == parent.right) {
                left.parent = parent;
                parent.right = right;
            } else {
                left.parent = parent;
                parent.left = right;
            }
            left.right = this;
            parent = left;
            left = left.right;
            left.parent = this;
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

    // TODO: the logic of contains and get are the same to ordinary BST, only need to fix put
    @Override
    public void put(K key, V value) {
        if (size == 0) {
            root = new Node(key, value, null, null, false, null);
            size += 1;
            return;
        }

        Node cur = root;

        while (true) {
            if (cur.key.equals(key)) {
                cur.value = value;
                break;
            }

            if (key.compareTo(cur.key) > 0) {
                if (cur.right == null) {
                    size += 1;
                    cur.right = new Node(key, value, null, null, true, cur);
                }
                cur = cur.right;
            } else {
                if (cur.left == null) {
                    size += 1;
                    cur.left = new Node(key, value, null, null, true, cur);
                }
                cur = cur.left;
            }
        }

        // three tree validation check and maintain
        if (cur.parent.right == cur) {
            cur.parent.rotateLeft();
        }

        if (cur.redLinked && cur.parent != null && cur.parent.redLinked) {
            cur.parent.parent.rotateRight();
        }

        if (cur.redLinked && cur.parent != null && cur.parent.right != null && cur.parent.right.redLinked) {
            cur.parent.flip();
        }
    }

    @Override
    public V get(K key) {
        Node cur = root;
        while (cur != null) {
            if (key.equals(cur.key)) {
                return cur.value;
            }

            if (cur.left != null && cur.left.redLinked && cur.left.key.equals(key)) {
                return cur.left.value;
            }

            if (cur.right != null && cur.right.redLinked && cur.right.key.equals(key)) {
                return cur.right.value;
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
