package bstmap;

import java.util.Iterator;
import java.util.Set;
import java.util.Stack;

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

    private Node getNode(K key) {
        Node cur = root;
        while (cur != null) {
            if (key.equals(cur.key)) {
                return cur;
            }

            if (key.compareTo(cur.key) > 0) {
                cur = cur.right;
            } else {
                cur = cur.left;
            }
        }

        return null;
    }

    private Node rotateLeft(Node n) {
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
        return right;
    }

    private Node rotateRight(Node n) {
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
        return left;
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
        return getNode(key) != null;
    }

    @Override
    public int size() {
        return size;
    }

    private boolean isRed(Node node) {
        return node != null && node.red;
    }

    private void flip(Node cur) {
        cur.red = !cur.red;
        cur.left.red = !cur.left.red;
        cur.right.red = !cur.right.red;
    }

    private void treeMaintain(Node cur) {
        while (cur != null) {
            if (!isRed(cur.left) && !isRed(cur.right)) {
                cur = cur.parent;
                continue;
            }

            if (!isRed(cur.left) && isRed(cur.right)) {
                cur = rotateLeft(cur);
                cur.red = cur.left.red;
                cur.left.red = true;
            }

            if (isRed(cur.left) && isRed(cur.left.left)) {
                cur = rotateRight(cur);
                cur.left.red = true;
                cur.red = cur.right.red;
                cur.right.red = true;
                continue;
            }

            if (isRed(cur.left) && isRed(cur.right)) {
                flip(cur);
            }

            cur = cur.parent;
        }
    }


    @Override
    public void put(K key, V value) {
        boolean newNode = false;
        if (size == 0) { // special handle for empty RB-Tree cases.
            root = new Node(key, null, false);
            root.value = value;
            size = 1;
            return;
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
                    newNode = true;
                }
                cur = cur.right;
            } else {
                if (cur.left == null) {
                    cur.left = new Node(key, cur, true);
                    newNode = true;
                }
                cur = cur.left;
            }
        } // when the loop ends, the cur object is always the newly added node

        if (newNode) {
            size += 1;
            treeMaintain(cur);
            root.red = false;
        }
    }

    @Override
    public V get(K key) {
        Node node = getNode(key);
        if (node != null) {
            return node.value;
        } else {
            return null;
        }
    }

    private void printHelper(Node node) {
        if (node == null) {
            return;
        }
        printHelper(node.left);
        System.out.print(node.value.toString() + ' ');
        printHelper(node.right);
    }

    public void printInOrder() {
        printHelper(root);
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

    private class BSTMapIterator implements Iterator<K> {

        private class MyStack<T> {
            private class StackNode {
                T value;
                StackNode next;
                StackNode prev;
                StackNode(T v, StackNode n, StackNode p) {
                    value = v;
                    next = n;
                    prev = p;
                }
            }

            private int size;
            private StackNode cur;

            MyStack() {
                size = 0;
                cur = new StackNode(null, null, null);
            }

            public void push(T node) {
                cur.next = new StackNode(node, null, cur);
                cur = cur.next;
                size += 1;
            }

            public T pop() {
                if (size == 0) {
                    return null;
                }
                cur = cur.prev;
                T node = cur.next.value;
                cur.next = null;
                size -= 1;
                return node;
            }

            public boolean isEmpty() {
                return size == 0;
            }
        }

        private MyStack<Node> nodeStack;
        private MyStack<Boolean> visited;

        public BSTMapIterator() {
            nodeStack = new MyStack<Node>();
            visited = new MyStack<Boolean>();
            nodeStack.push(root);
            visited.push(false);
        }

        @Override
        public boolean hasNext() {
            return !nodeStack.isEmpty();
        }

        @Override
        public K next() {
            while (true) {
                Node cur = nodeStack.pop();
                boolean visit = visited.pop();

                if (!visit) {
                    nodeStack.push(cur);
                    visited.push(true);
                    if (cur.left != null) {
                        nodeStack.push(cur.left);
                        visited.push(false);
                    }
                } else {
                    if (cur.right != null) {
                        nodeStack.push(cur.right);
                        visited.push(false);
                    }
                    return cur.key;
                }
            }
        }
    }

    @Override
    public Iterator<K> iterator() {
        return new BSTMapIterator();
    }
}
