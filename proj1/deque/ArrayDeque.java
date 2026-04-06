package deque;

import java.util.Iterator;

public class ArrayDeque<T> implements Deque<T>, Iterable<T> {
    private T[] data;

    private int size;
    private int front;
    private int end;
    private int length;

    public ArrayDeque() {
        length = 8;
        data = (T[]) new Object[length];
        front = 0;
        end = 1;
        size = 0;
    }

    private void reSize(int len) {
        T[] tmp = (T[]) new Object[len];
        for (int i = 1; i <= size; i++) {
            tmp[i] = data[(front + i) % length];
        }
        data = tmp;
        front = 0;
        end = size + 1;
        length = len;
    }

    @Override
    public void addFirst(T item) {
        if (size == length) {
            reSize(2 * length);
        }
        data[front] = item;
        front -= 1;
        if (front < 0) {
            front += length;
        }
        size += 1;
    }

    @Override
    public void addLast(T item) {
        if (size == length) {
            reSize(2 * length);
        }
        data[end] = item;
        end = (end + 1) % length;
        size += 1;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void printDeque() {
        if (isEmpty()) {
            return;
        }
        for (int i = 1; i < size; i++) {
            System.out.print(data[(front + i) % length] + " ");
        }
        System.out.print(data[end - 1]);
    }

    @Override
    public T removeFirst() {
        if (isEmpty()) {
            return null;
        }
        front = (front + 1) % length;
        T first = data[front];
        size -= 1;
        if (length > 16 && size <= length / 4) {
            reSize(length / 2);
        }
        return first;
    }

    @Override
    public T removeLast() {
        if (isEmpty()) {
            return null;
        }
        end -= 1;
        if (end < 0) {
            end += length;
        }
        T last = data[end];
        size -= 1;
        if (length > 16 && size <= length / 4) {
            reSize(length / 2);
        }
        return last;
    }

    @Override
    public T get(int index) {
        if (isEmpty()) {
            return null;
        }
        if (index >= size) {
            return null;
        }
        return data[(front + 1 + index) % length];
    }

    class ArrayDequeIterator implements Iterator<T> {
        private int cur;

        ArrayDequeIterator() {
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
            T otherItem = other.get(idx);
            if (i == null) {
                if (otherItem != null) {
                    return false;
                }
            } else if (!i.equals(otherItem)) {
                return false;
            }
            idx += 1;
        }

        return true;
    }
}
