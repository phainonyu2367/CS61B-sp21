package deque;

import java.util.Iterator;

public class LinkedListDeque<T> implements Deque<T>, Iterable<T> {

    private class Node {
        private T val;
        private Node next;
        private Node prev;
        Node(T mVal, Node mNext, Node mPrev) {
            val = mVal;
            next = mNext;
            prev = mPrev;
        }
    }

    private Node senital;
    private int size;

    public LinkedListDeque() {
        senital = new Node(null, null, null);
        senital.next = senital;
        senital.prev = senital;
    }

    @Override
    public void addFirst(T item) {
        senital.next = new Node(item, senital.next, senital);
        senital.next.next.prev = senital.next;
        size += 1;
    }

    @Override
    public void addLast(T item) {
        senital.prev = new Node(item, senital, senital.prev);
        senital.prev.prev.next = senital.prev;
        size += 1;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void printDeque() {
        Node cur = senital.next;

        if (cur == senital) {
            return;
        }

        while (cur.next != senital) {
            System.out.print(cur.val + " ");
            cur = cur.next;
        }
        System.out.print(cur.val);
    }

    @Override
    public T removeLast() {
        if (size == 0) {
            return null;
        }
        T val = senital.prev.val;
        senital.prev = senital.prev.prev;
        senital.prev.next = senital;
        size -= 1;
        return val;
    }

    @Override
    public T removeFirst() {
        if (size == 0) {
            return null;
        }
        T val = senital.next.val;
        senital.next = senital.next.next;
        senital.next.prev = senital;
        size -= 1;
        return val;
    }

    @Override
    public T get(int index) {
        Node cur = senital.next;
        for (int i = 0; i < index; i++) {
            cur = cur.next;
        }
        return cur.val;
    }

    class LinkedListDequeIterator implements Iterator<T> {

        private Node cur;

        public LinkedListDequeIterator() {
            cur = senital;
        }

        @Override
        public boolean hasNext() {
            return cur.next != senital;
        }

        @Override
        public T next() {
            cur = cur.next;
            return cur.val;
        }
    }

    @Override
    public Iterator<T> iterator() {
        return new LinkedListDequeIterator();
    }

    private T getRecursiveHelper(int index, Node cur) {
        if (index == 0) {
            return cur.val;
        }
        return getRecursiveHelper(index - 1, cur.next);
    }

    public T getRecursive(int index) {
        return getRecursiveHelper(index, senital.next);
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }

        if (!(o instanceof Deque)) {
            return false;
        }

        Deque<T> other = (Deque<T>) o;

        if (other.size() != size) {
            return false;
        }

        int idx = 0;
        for (T i: this) {
            if (!i.equals(other.get(idx))) {
                return false;
            }
            idx += 1;
        }

        return true;
    }
}
