package deque;

import java.util.Comparator;

public class MaxArrayDeque<T> extends ArrayDeque<T> {
    // always puts the "biggest" one at the front of the deque
    private Comparator<T> comp;

    public MaxArrayDeque(Comparator<T> c) {
        super();
        comp = c;
    }

    public T max() {
        if (isEmpty()) {
            return null;
        }
        T m = null;
        for (T i: this) {
            if (m == null || comp.compare(i, m) > 0) {
                m = i;
            }
        }
        return m;
    }

    public T max(Comparator<T> c) {
        if (isEmpty()) {
            return null;
        }
        T m = null;
        for (T i: this) {
            if (m == null || c.compare(i, m) > 0) {
                m = i;
            }
        }
        return m;
    }
}
