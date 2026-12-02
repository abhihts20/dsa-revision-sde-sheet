package a2z.m15_heaps.faqs;

import java.util.Arrays;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.TreeMap;

/**
 * =====================================================================================
 * #383 Hand of Straights
 * https://takeuforward.org/practice/dsa/hand-of-straights
 * =====================================================================================
 *
 * PROBLEM
 *   Can the cards be split into groups of groupSize CONSECUTIVE values?
 *     [1, 2, 3, 4, 5], groupSize 4  ->  false     [1,2,3,6,2,3,4,7,8], 3 -> true
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Quick check: n % groupSize != 0 -> false.
 * 2. KEY GREEDY INSIGHT: "The SMALLEST remaining card must START a group, since nothing
 *    smaller exists to precede it. So repeatedly take the smallest card x and consume
 *    x, x+1, ..., x+groupSize-1; if any is missing, fail."
 * 3. Implementations: sort + count map, or a TreeMap (sorted counts), or a min-heap of
 *    distinct values + count map. O(n log n).
 * =====================================================================================
 */
public class P383_HandOfStraights {

    // =================================================================================
    // * APPROACH 1 — TreeMap of counts (always pick the smallest key)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I count the cards in a TreeMap, which keeps keys sorted. While cards remain, I take
    // ?    the smallest value x; it must begin a group, so I try to remove one copy each of
    // ?    x .. x + groupSize - 1, deleting keys whose count reaches zero. If a needed value
    // ?    is missing, return false. O(n log n)."
    //
    // * DRY RUN ([1,2,3,6,2,3,4,7,8], 3)
    //   counts {1:1,2:2,3:2,4:1,6:1,7:1,8:1}
    //   start 1: use 1,2,3 -> {2:1,3:1,4:1,6,7,8}
    //   start 2: use 2,3,4 -> {6,7,8}
    //   start 6: use 6,7,8 -> empty -> true
    //
    // * COMPLEXITY: Time O(n log n), Space O(n).
    // =================================================================================
    static boolean isNStraightTreeMap(int[] hand, int k) {
        if (hand.length % k != 0) return false;
        TreeMap<Integer, Integer> cnt = new TreeMap<>();
        for (int c : hand) cnt.merge(c, 1, Integer::sum);
        while (!cnt.isEmpty()) {
            int start = cnt.firstKey();              // smallest card must start a group
            for (int v = start; v < start + k; v++) {
                Integer c = cnt.get(v);
                if (c == null) return false;         // gap -> impossible
                if (c == 1) cnt.remove(v); else cnt.put(v, c - 1);
            }
        }
        return true;
    }

    // =================================================================================
    // * APPROACH 2 — Min-heap + count map (Striver's heap module version)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Same greedy with a min-heap of all cards and a count map. I peek the smallest card
    // ?    that still has a positive count and consume the run starting at it, popping the
    // ?    heap lazily when counts drop to zero. O(n log n)."
    // * COMPLEXITY: Time O(n log n), Space O(n).
    // =================================================================================
    static boolean isNStraightHeap(int[] hand, int k) {
        if (hand.length % k != 0) return false;
        Map<Integer, Integer> cnt = new java.util.HashMap<>();
        PriorityQueue<Integer> pq = new PriorityQueue<>();
        for (int c : hand) {
            if (cnt.merge(c, 1, Integer::sum) == 1) pq.add(c);   // distinct values only
        }
        while (!pq.isEmpty()) {
            int start = pq.peek();
            if (cnt.get(start) == 0) { pq.poll(); continue; }    // exhausted value
            for (int v = start; v < start + k; v++) {
                int c = cnt.getOrDefault(v, 0);
                if (c == 0) return false;
                cnt.put(v, c - 1);
            }
        }
        return true;
    }

    public static void main(String[] args) {
        int[] a = {1, 2, 3, 4, 5}, b = {1, 2, 3, 6, 2, 3, 4, 7, 8};
        System.out.println(isNStraightTreeMap(a, 4) + " " + isNStraightHeap(a, 4));   // false false
        System.out.println(isNStraightTreeMap(b, 3) + " " + isNStraightHeap(b, 3));   // true true
        System.out.println(Arrays.toString(b));
    }
}
