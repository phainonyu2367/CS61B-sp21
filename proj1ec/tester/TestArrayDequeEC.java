package tester;

import static org.junit.Assert.*;
import org.junit.Test;
import student.StudentArrayDeque;
import edu.princeton.cs.algs4.StdRandom;

public class TestArrayDequeEC {
    @Test
    public void testStudentArrayDeque() {
        ArrayDequeSolution<Integer> a = new ArrayDequeSolution<Integer>();
        StudentArrayDeque<Integer> b = new StudentArrayDeque<Integer>();

        int testRound = 5000;
        int testOption = 0;
        int tmpa, tmpb;

        String[] operationList = new String[2];

        assertEquals(a.size(), b.size());
        assertEquals(a.isEmpty(), b.isEmpty());

        String errorMsg;

        for (int i = 0; i < testRound; i++) {
            testOption = StdRandom.uniform(0, 4);
            errorMsg = operationList[0] + "\n" +operationList[1] + "\n";
            switch (testOption) {
                case 0:
                    a.addFirst(i);
                    b.addFirst(i);
                    assertEquals(errorMsg + "addFirst(" + i + ")", a.size(), b.size());
                    assertEquals(errorMsg + "addFirst(" + i + ")", a.getFirst(), b.get(0));
                    operationList[1] = operationList[0];
                    operationList[0] = "addFirst(" + i + ")";
                    break;
                case 1:
                    a.addLast(i);
                    b.addLast(i);
                    assertEquals(errorMsg + "addLast(" + i + ")", a.size(), b.size());
                    assertEquals(errorMsg + "addLast(" + i + ")", a.getLast(), b.get(b.size() - 1));
                    operationList[1] = operationList[0];
                    operationList[0] = "addLast(" + i + ")";
                    break;
                case 2:
                    if (a.size() == 0 || b.size() == 0) break;
                    tmpa = a.removeFirst();
                    tmpb = b.removeFirst();
                    assertEquals(errorMsg + "removeFirst(): " + tmpb, a.size(), b.size());
                    assertEquals(errorMsg + "removeFirst(): " + tmpb, tmpa, tmpb);
                    operationList[1] = operationList[0];
                    operationList[0] = "removeFirst(): " + tmpb;
                    break;
                case 3:
                    if (a.size() == 0 || b.size() == 0) break;
                    tmpa = a.removeLast();
                    tmpb = b.removeLast();
                    assertEquals(errorMsg + "removeLast(): " + tmpb, a.size(), b.size());
                    assertEquals(errorMsg + "removeLast(): " + tmpb, tmpa, tmpb);
                    operationList[1] = operationList[0];
                    operationList[0] = "removeFirst(): " + tmpb;
                    break;
            }
        }
    }

}
