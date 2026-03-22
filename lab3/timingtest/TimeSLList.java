package timingtest;
import edu.princeton.cs.algs4.Stopwatch;

/**
 * Created by hug.
 */
public class TimeSLList {
    private static void printTimingTable(AList<Integer> Ns, AList<Double> times, AList<Integer> opCounts) {
        System.out.printf("%12s %12s %12s %12s\n", "N", "time (s)", "# ops", "microsec/op");
        System.out.printf("------------------------------------------------------------\n");
        for (int i = 0; i < Ns.size(); i += 1) {
            int N = Ns.get(i);
            double time = times.get(i);
            int opCount = opCounts.get(i);
            double timePerOp = time / opCount * 1e6;
            System.out.printf("%12d %12.2f %12d %12.2f\n", N, time, opCount, timePerOp);
        }
    }

    public static void main(String[] args) {
        timeGetLast();
    }

    public static void timeGetLast() {
        // TODO: YOUR CODE HERE
        SLList<Integer> test = new SLList<Integer>();
        AList<Double> times = new AList<Double>();
        AList<Integer> N = new AList<Integer>();
        AList<Integer> ops = new AList<Integer>();
        int n = 1000;
        for (int i = 0; i < 8; i += 1) {
            N.addLast(n);
            ops.addLast(10000);
            n *= 2;
        }

        int start = 0;
        for (int i = 0; i < 8; i += 1) {
            for (int j = start; j < N.get(i); j += 1) {
                test.addLast(0);
            }
            start = N.get(i);
            Stopwatch sw = new Stopwatch();
            for (int count = 0; count < 10000; count += 1) {
                test.getLast();
            }
            times.addLast(sw.elapsedTime());
        }

        printTimingTable(N, times, ops);
    }

}
