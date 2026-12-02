package patterns.t13_heaps;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;

/**
 * =====================================================================================
 * Q03 Sliding Window Median                 PATTERN: two heaps + lazy deletion
 * (LeetCode 480)
 * =====================================================================================
 *
 * PROBLEM
 *   The median of every window of size k.
 *     [1,3,-1,-3,5,3,6,7], k = 3 -> [1,-1,-1,3,5,6]
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * Median of a stream = two heaps (low max-heap, high min-heap). The sliding window adds
 * REMOVALS, and heap removal by value is O(k). Use LAZY DELETION: record values to delete
 * in a map; only physically remove them when they reach a heap top. Keep "logical" sizes
 * balanced.
 *
 * | Approach                                     | Time           | Space |
 * |----------------------------------------------|----------------|-------|
 * | Brute: sort each window                      | O(n k log k)   | O(k)  |
 * | Better: two heaps with O(k) remove()         | O(n k)         | O(k)  |
 * | Optimal: two heaps + lazy deletion           | O(n log n)     | O(n)  |
 * =====================================================================================
 */
public class Q03_SlidingWindowMedian {

    // =================================================================================
    // * APPROACH 1 — BRUTE
    // =================================================================================
    static double[] brute(int[] a, int k) {
        double[] res = new double[a.length - k + 1];
        for (int i = 0; i + k <= a.length; i++) {
            int[] w = Arrays.copyOfRange(a, i, i + k);
            Arrays.sort(w);
            res[i] = k % 2 == 1 ? w[k / 2] : ((double) w[k / 2 - 1] + w[k / 2]) / 2;
        }
        return res;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: two heaps with direct remove (O(k) per removal)
    // =================================================================================
    static double[] better(int[] a, int k) {
        PriorityQueue<Integer> low = new PriorityQueue<>(Collections.reverseOrder()), high = new PriorityQueue<>();
        double[] res = new double[a.length - k + 1];
        for (int i = 0; i < a.length; i++) {
            if (low.isEmpty() || a[i] <= low.peek()) low.add(a[i]); else high.add(a[i]);
            if (i >= k) { int out = a[i - k]; if (out <= low.peek()) low.remove(out); else high.remove(out); }
            while (low.size() > high.size() + 1) high.add(low.poll());
            while (high.size() > low.size()) low.add(high.poll());
            if (i >= k - 1) res[i - k + 1] = k % 2 == 1 ? low.peek() : ((double) low.peek() + high.peek()) / 2;
        }
        return res;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: lazy deletion
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "low (max-heap) holds the smaller half, high (min-heap) the larger. I track a
    // ?    'balance' instead of the physical sizes, because heaps may contain dead elements.
    // ?    Slide: (1) the outgoing value is marked in a delayed map; balance changes by -1 on
    // ?    its side. (2) The incoming value goes to low if <= low.top else high; balance +1 on
    // ?    that side. (3) Rebalance by moving one top across. (4) Prune dead tops from both
    // ?    heaps so the tops are valid. The median comes from the tops. Every element is
    // ?    pushed and popped O(1) times: O(n log n)."
    // * COMPLEXITY: Time O(n log n), Space O(n).
    // =================================================================================
    static double[] optimal(int[] a, int k) {
        PriorityQueue<Integer> low = new PriorityQueue<>(Collections.reverseOrder()), high = new PriorityQueue<>();
        Map<Integer, Integer> delayed = new HashMap<>();
        for (int i = 0; i < k; i++) low.add(a[i]);
        for (int i = 0; i < k / 2; i++) high.add(low.poll());   // low has ceil(k/2)
        double[] res = new double[a.length - k + 1];
        res[0] = median(low, high, k);
        for (int i = k; i < a.length; i++) {
            int out = a[i - k], in = a[i];
            int balance = 0;                           // (+) means low has too many valid elements
            balance += out <= low.peek() ? -1 : 1;     // out leaves its side
            delayed.merge(out, 1, Integer::sum);
            if (!low.isEmpty() && in <= low.peek()) { low.add(in); balance++; }
            else { high.add(in); balance--; }
            if (balance < 0) { low.add(high.poll()); }   // low lost one valid element
            else if (balance > 0) { high.add(low.poll()); }
            prune(low, delayed);
            prune(high, delayed);
            res[i - k + 1] = median(low, high, k);
        }
        return res;
    }

    private static void prune(PriorityQueue<Integer> h, Map<Integer, Integer> delayed) {
        while (!h.isEmpty() && delayed.getOrDefault(h.peek(), 0) > 0) {
            delayed.merge(h.poll(), -1, Integer::sum);   // physically remove a dead top
        }
    }

    private static double median(PriorityQueue<Integer> low, PriorityQueue<Integer> high, int k) {
        return k % 2 == 1 ? low.peek() : ((double) low.peek() + high.peek()) / 2;
    }

    public static void main(String[] args) {
        int[] a = {1, 3, -1, -3, 5, 3, 6, 7};
        System.out.println(Arrays.toString(brute(a, 3)) + "\n" + Arrays.toString(better(a, 3)) + "\n" + Arrays.toString(optimal(a, 3)));
        int[] b = {1, 2, 3, 4, 2, 3, 1, 4, 2};
        System.out.println(Arrays.toString(brute(b, 4)) + "\n" + Arrays.toString(optimal(b, 4)));
    }
}
