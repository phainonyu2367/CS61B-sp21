package randomizedtest;

import edu.princeton.cs.algs4.StdRandom;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Created by hug.
 */
public class TestBuggyAList {
  // YOUR TESTS HERE

    @Test
    public void testThreeAddThreeRemove() {
        AListNoResizing aList = new AListNoResizing<Integer>();
        BuggyAList bList = new BuggyAList<Integer>();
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
        AListNoResizing<Integer> L = new AListNoResizing<>();
        BuggyAList<Integer> B = new BuggyAList<Integer>();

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
                int last = L.getLast();
                int last2 = B.getLast();
                assertEquals(last, last2);
                System.out.println("getlast() -> " + last);
            }
        }
    }
}
