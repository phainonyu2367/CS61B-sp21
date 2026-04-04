package deque;

import java.util.Iterator;

public class ArrayDeque<T> implements Deque<T>, Iterable<T> {
    private T[] data;

    private int size;
    private int front;
    private int end;
    private int length;

    public ArrayDeque() {
        length = 100;
        data = (T[]) new Object[length];
        front = 0;
        end = 1;
        size = 0;
    }

    private void reSize(int len) {
        T[] tmp = (T[]) new Object[len];
        for (int i = 1 ; i <= size; i++) {
            tmp[i] = data[(front + i) % length];
        }
        data = tmp;
        front = 0;
        end = size + 1;
        length = len;
    }

    @Override
    public void addFirst(T item) {
        if (size == length) reSize(2 * length);
        data[front] = item;
        front = (front - 1) % length;
        size += 1;
    }

    @Override
    public void addLast(T item) {
        if (size == length) reSize(2 * length);
        data[end] = item;
        end = (end + 1) % length;
        size += 1;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void printDeque() {
        if (isEmpty()) return;
        for (int i = 1; i < size; i++) {
            System.out.print(data[front + i] + " ");
        }
        System.out.print(data[end]);
    }

    @Override
    public T removeFirst() {
        if (isEmpty()) throw new IllegalStateException("Cannot remove in empty deque");
        front += 1;
        T first = data[front];
        size -= 1;
        return first;
    }

    @Override
    public T removeLast() {
        if (isEmpty()) throw new IllegalStateException("Cannot remove in empty deque");
        end -= 1;
        T last = data[end];
        size -= 1;
        return last;
    }

    @Override
    public T get(int index) {
        if (isEmpty()) throw new IllegalStateException("Cannot get in empty deque");
        if (index >= size) throw new IndexOutOfBoundsException();
        return data[(front + 1 + index) % length];
    }

    private class ArrayDequeIterator implements Iterator<T> {
        private int cur;

        public ArrayDequeIterator() {
            cur = front;
        }

        @Override
        public boolean hasNext() {
            return (cur + 1) % length != end;
        }

        @Override
        public T next() {
            cur = (cur + 1) % length;
            return data[cur];
        }
    }

    @Override
    public Iterator<T> iterator() {
        return new ArrayDequeIterator();
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) return true;

        if (!(o instanceof ArrayDeque)) return false;

        ArrayDeque<T> other = (ArrayDeque<T>) o;

        if (other.size() != size) return false;

        int idx = 0;
        for (T i: this) {
            if (!i.equals(other.get(idx))) return false;
            idx += 1;
        }

        return true;
    }
}