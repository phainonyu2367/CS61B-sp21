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


    @Test
    public void testMaxWithComparator() {
        // 1. 定义 myComp 类，它实现了 Comparable 接口
        class myComp<T> implements Comparable<T> {
            private int value1;
            private int value2;

            public int getVal() {
                return value1 * value2;
            }

            public myComp(int val1, int val2) {
                value1 = val1;
                value2 = val2;
            }

            @Override
            public int compareTo(Object other) {
                myComp<Integer> o = (myComp<Integer>) other;
                // 比较计算值
                return Integer.compare(this.getVal(), o.getVal());
            }
        }

        // 2. 创建一个 Comparator 实例
        // 这个 Comparator 的 compare 方法与 myComp 的 compareTo 方法逻辑相同
        Comparator<myComp<Integer>> myComparator = new Comparator<myComp<Integer>>() {
            @Override
            public int compare(myComp<Integer> o1, myComp<Integer> o2) {
                return Integer.compare(o1.getVal(), o2.getVal());
            }
        };

        // 3. 在创建 MaxArrayDeque 时传入这个 Comparator
        MaxArrayDeque<myComp<Integer>> test = new MaxArrayDeque<>(myComparator);

        // 4. 添加元素
        test.addLast(new myComp<>(1, 2));
        test.addLast(new myComp<>(3, 2));
        test.addLast(new myComp<>(4, 2));
        test.addLast(new myComp<>(1, 5));
        test.addLast(new myComp<>(2, 2));
        test.addLast(new myComp<>(4, 5)); // 值为 20
        test.addLast(new myComp<>(5, 4)); // 值为 20

        // 5. 调用 max() 方法（不带参数，它会使用构造时传入的 Comparator）
        myComp<Integer> max = test.max(myComparator);

        // 6. 断言
        // 断言 max 对象的计算值是 20
        assertSame(test.get(5), max);
    }
}
