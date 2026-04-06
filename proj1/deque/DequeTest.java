package deque;

import edu.princeton.cs.algs4.StdRandom;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Comparator;

/**
 * Created by hug.
 */
public class DequeTest {
    // YOUR TESTS HERE

    @Test
    public void testThreeAddThreeRemove() {
        ArrayDeque<Integer> aList = new ArrayDeque<Integer>();
        LinkedListDeque<Integer> bList = new LinkedListDeque<Integer>();
        for (int i = 0; i < 3; i += 1) {
            aList.addLast(4 + i);
            bList.addLast(4 + i);
        }
        assertEquals(aList.size(), bList.size());
        assertEquals(aList.removeLast(), bList.removeLast());
        assertEquals(aList.removeLast(), bList.removeLast());
        assertEquals(aList.removeLast(), bList.removeLast());
    }

    @Test
    public void randomizedTest() {
        ArrayDeque<Integer> L = new ArrayDeque<Integer>();
        LinkedListDeque<Integer> B = new LinkedListDeque<Integer>();

        int N = 5000;
        for (int i = 0; i < N; i += 1) {
            int operationNumber = StdRandom.uniform(0, 4);
            if (operationNumber == 0) {
                // addLast
                int randVal = StdRandom.uniform(0, 100);
                L.addLast(randVal);
                B.addLast(randVal);
                System.out.println("addLast(" + randVal + ")");
            } else if (operationNumber == 1) {
                // size
                int size = L.size();
                int size2 = B.size();
                assertEquals(size, size2);
                System.out.println("size: " + size);
            } else if (operationNumber == 2 && L.size() > 0) {
                // removelast
                int last = L.removeLast();
                int last2 = B.removeLast();
                assertEquals(last, last2);
                System.out.println("removelast() -> " + last);
            } else if (operationNumber == 3 && L.size() > 0) {
                // getlast
                int last = L.removeLast();
                int last2 = B.removeLast();
                assertEquals(last, last2);
                System.out.println("getlast() -> " + last);
            }
        }
    }

    @Test
    public void testAddFirst() {
        ArrayDeque<Integer> a = new ArrayDeque<Integer>();
        for (int i = 0; i < 10; i++) {
            a.addFirst(i);
        }

        int tmpa;
        for (int i = 0; i < 10; i++) {
            tmpa = a.removeLast();
            assertEquals(i, tmpa);
        }
    }

    @Test
    public void testAddLast() {
        ArrayDeque<Integer> a = new ArrayDeque<Integer>();
        a.addFirst(0);
        int tmpa = a.removeFirst();
        assertEquals(0, tmpa);
    }

    @Test
    public void testMaxArrayDeque() {
        Comparator<Integer> intComparator = Comparator.naturalOrder();

        MaxArrayDeque<Integer> a = new MaxArrayDeque<Integer>(intComparator);

        for (int i = 0; i < 10; i++) {
            a.addFirst(i);
        }
        int max = a.max();
        assertEquals(9, max);
    }

    @Test
    public void testDequeEquals1() {
        ArrayDeque<Integer> L = new ArrayDeque<Integer>();
        LinkedListDeque<Integer> B = new LinkedListDeque<Integer>();
        ArrayDeque<Integer> l = new ArrayDeque<Integer>();
        LinkedListDeque<Integer> b = new LinkedListDeque<Integer>();

        for (int i = 0; i < 10; i++) {
            l.addLast(i);
            b.addLast(i);
        }

        int N = 10;
        for (int i = 0; i < N; i += 1) {
            int operationNumber = StdRandom.uniform(0, 4);
            if (operationNumber == 0) {
                // addLast
                int randVal = StdRandom.uniform(0, 100);
                L.addLast(randVal);
                B.addLast(randVal);
            } else if (operationNumber == 1) {
                // size
                int size = L.size();
                int size2 = B.size();
            } else if (operationNumber == 2 && L.size() > 0) {
                // removelast
                int last = L.removeLast();
                int last2 = B.removeLast();
            } else if (operationNumber == 3 && L.size() > 0) {
                // getlast
                int last = L.removeLast();
                int last2 = B.removeLast();
            }
        }

        assertTrue(l.equals(b));
        assertTrue(b.equals(l));
        assertTrue(!B.equals(b));
        assertTrue(!L.equals(l));
        assertTrue(B.equals(L));
    }

    @Test
    public void testDequeEquals2() {
        ArrayDeque<Integer> L = new ArrayDeque<Integer>();
        LinkedListDeque<Integer> B = new LinkedListDeque<Integer>();

        assertTrue(L.equals(B));
        B.addLast(0);
        assertTrue(!L.equals(B));
    }

    @Test
    public void testMemoryManagement() {
        ArrayDeque<Integer> L = new ArrayDeque<Integer>();

        for (int i = 0; i < 1000; i++) {
            L.addLast(i);
        }

        assertEquals(1600, L.length());

        for (int i = 0; i < 800; i++) {
            L.removeLast();
        }

        assertEquals(400, L.length());
    }
}
