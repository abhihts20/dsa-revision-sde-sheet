package patterns.t13_heaps;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.PriorityQueue;

/**
 * =====================================================================================
 * PATTERN GUIDE — HEAPS (PRIORITY QUEUES)
 * =====================================================================================
 *
 * A heap gives O(log n) insert and O(log n) removal of the min (or max), with O(1) peek.
 * Reach for it whenever you repeatedly need "the best element RIGHT NOW" while elements
 * keep arriving or changing.
 *
 * | # | Pattern                     | Signal                                     | Heap type / size          |
 * |---|-----------------------------|--------------------------------------------|---------------------------|
 * | 1 | Top-K                       | k largest / smallest / most frequent /     | MIN-heap of size k for the|
 * |   |                             | closest                                    | k LARGEST (and vice versa)|
 * | 2 | K-way merge                 | merge k sorted lists/arrays, k smallest    | min-heap of the k "fronts"|
 * |   |                             | pairs, k-th in a sorted matrix             |                           |
 * | 3 | Two heaps                   | running median, sliding-window median,     | max-heap (low half) +     |
 * |   |                             | balance two halves                         | min-heap (high half)      |
 * | 4 | Greedy scheduling           | "always take the most frequent / cheapest /| max-heap by priority +    |
 * |   |                             | earliest-ending next", task cooldowns      | cooldown queue            |
 * | 5 | Regret / exchange heap      | "use a limited resource on the largest     | min-heap of the choices   |
 * |   |                             | items so far", swap out the worst choice   | made                      |
 *
 * WHY A MIN-HEAP FOR THE K LARGEST? Its top is the SMALLEST of the current top k, the one
 * to evict when something bigger arrives. Size k means O(n log k) instead of O(n log n).
 *
 * LAZY DELETION: Java's PriorityQueue.remove(Object) is O(n). For frequent deletes, keep a
 * "to-delete" count map and discard stale entries when they surface at the top (or use a
 * TreeMap / TreeSet for O(log n) removal).
 *
 * WHERE THESE APPEAR IN THE SHEET: #370-#388 (heapify, k-th largest, merge k lists, task
 *   scheduler, hand of straights, median from a stream, top-k frequent).
 *
 * PRACTICE QUESTIONS IN THIS FOLDER:
 *   Q01 K Closest Points to Origin       -> top-K (max-heap of size k)
 *   Q02 Find K Pairs with Smallest Sums  -> k-way merge
 *   Q03 Sliding Window Median            -> two heaps + lazy deletion
 *   Q04 Reorganize String                -> greedy max-heap scheduling
 *   Q05 Furthest Building You Can Reach  -> regret heap
 * =====================================================================================
 */
public class PatternGuide {

    // * PATTERN 1 — k largest with a min-heap of size k
    static List<Integer> kLargest(int[] a, int k) {
        PriorityQueue<Integer> pq = new PriorityQueue<>();
        for (int x : a) {
            pq.add(x);
            if (pq.size() > k) pq.poll();             // evict the smallest of the candidates
        }
        List<Integer> res = new ArrayList<>(pq);
        Collections.sort(res);
        return res;
    }

    // * PATTERN 2 — merge k sorted arrays
    static List<Integer> mergeK(int[][] arrays) {
        PriorityQueue<int[]> pq = new PriorityQueue<>((x, y) -> Integer.compare(x[0], y[0]));   // (value, array, index)
        for (int i = 0; i < arrays.length; i++) if (arrays[i].length > 0) pq.add(new int[]{arrays[i][0], i, 0});
        List<Integer> out = new ArrayList<>();
        while (!pq.isEmpty()) {
            int[] t = pq.poll();
            out.add(t[0]);
            if (t[2] + 1 < arrays[t[1]].length) pq.add(new int[]{arrays[t[1]][t[2] + 1], t[1], t[2] + 1});
        }
        return out;
    }

    // * PATTERN 3 — running median with two heaps
    static double[] runningMedian(int[] a) {
        PriorityQueue<Integer> low = new PriorityQueue<>(Collections.reverseOrder()), high = new PriorityQueue<>();
        double[] res = new double[a.length];
        for (int i = 0; i < a.length; i++) {
            low.add(a[i]);
            high.add(low.poll());                     // keeps every low <= every high
            if (high.size() > low.size()) low.add(high.poll());   // low has the same size or one more
            res[i] = low.size() > high.size() ? low.peek() : (low.peek() + (double) high.peek()) / 2;
        }
        return res;
    }

    public static void main(String[] args) {
        System.out.println(kLargest(new int[]{3, 2, 1, 5, 6, 4}, 2));                       // [5, 6]
        System.out.println(mergeK(new int[][]{{1, 4, 7}, {2, 5}, {3, 6, 9}}));              // [1..7, 9]
        System.out.println(Arrays.toString(runningMedian(new int[]{5, 15, 1, 3})));         // [5.0, 10.0, 5.0, 4.0]
    }
}
