package deque;

import java.util.Iterator;

public class LinkedListDeque<T> {

    private class Node {
        public T val;
        public Node next;
        public Node prev;
        public Node(T m_val, Node m_next, Node m_prev) {
            val = m_val;
            next = m_next;
            prev = m_prev;
        }
    }

    private Node head;
    private Node tail;
    private int size;

    public LinkedListDeque() {
        head = null;
        tail = null;
    }

    public void addFirst(T item) {

    }

    public void addLast(T item) {

    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    public void printDeque() {

    }

//    public T removeLast() {
//
//    }

//    public T removeLast() {
//
//    }
//
//    public T get(int index) {
//
//    }

//    public Iterator<T> iterator() {
//
//    }

//    public T getRecursive(int index) {
//
//    }

    public boolean equals(Object o) {
        return true;
    }
}