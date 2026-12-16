package a2z.m15_heaps.faqs;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.PriorityQueue;

/**
 * =====================================================================================
 * #385 Minimum Cost to Connect Sticks
 * https://takeuforward.org/practice/dsa/minimum-cost-to-connect-sticks
 * =====================================================================================
 *
 * PROBLEM
 *   Joining two sticks costs the sum of their lengths. Minimum total cost to make one stick.
 *     [1, 8, 3, 5]  ->  30     (1+3=4, 4+5=9, 9+8=17 -> 4 + 9 + 17)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * KEY INSIGHT (Huffman coding): "A stick's length is paid once for every merge it takes
 * part in, so long sticks should be merged as FEW times as possible. Greedily always merge
 * the TWO SHORTEST sticks."
 * Approaches: re-sort a list every step O(n^2 log n); min-heap O(n log n).
 * =====================================================================================
 */
public class P385_MinCostConnectSticks {

    // =================================================================================
    // * APPROACH 1 — BRUTE: sort the list every round
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Each round I sort the current sticks, merge the two shortest, add their sum to the
    // ?    cost, and put the merged stick back. n rounds of sorting: O(n^2 log n)."
    //
    // * DRY RUN (sticks = [1, 8, 3, 5])
    //   Repeatedly join the two shortest sticks; the cost of a join is the length of the
    //   result, and that result goes back into the pool.
    //    round | sorted pool    | joins      | cost | pool after
    //      1   | [1, 3, 5, 8]   | 1 + 3 = 4  |  4   | [4, 5, 8]
    //      2   | [4, 5, 8]      | 4 + 5 = 9  | 13   | [8, 9]
    //      3   | [8, 9]         | 8 + 9 = 17 | 30   | [17]
    //   -> 30.
    //   The greedy choice is correct because a stick's length is charged once per join it
    //   takes part in, so the sticks joined earliest are counted the most times — joining
    //   the shortest first keeps the heavily-counted sticks small. (This is Huffman
    //   coding's argument, with lengths in place of frequencies.)
    //   The implementation is the problem, not the strategy: it re-sorts the whole pool
    //   every round, O(n^2 log n). A min-heap gives the two smallest in O(log n) and
    //   accepts the merged stick in O(log n), for O(n log n) overall.
    //
    // * COMPLEXITY: Time O(n^2 log n), Space O(n).
    // =================================================================================
    static int connectBrute(int[] sticks) {
        List<Integer> list = new ArrayList<>();
        for (int s : sticks) list.add(s);
        int cost = 0;
        while (list.size() > 1) {
            Collections.sort(list);
            int merged = list.remove(0) + list.remove(0);
            cost += merged;
            list.add(merged);
        }
        return cost;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: min-heap, always merge the two smallest
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I put all sticks in a min-heap. While more than one stick remains, I pop the two
    // ?    smallest, add their sum to the cost, and push the merged stick back. This is the
    // ?    Huffman-coding greedy: every stick's length is counted as many times as it gets
    // ?    merged, so the shortest sticks should be merged first and most often. n - 1 merges,
    // ?    each O(log n): O(n log n)."
    //
    // * DRY RUN ([1, 8, 3, 5])
    //   pop 1, 3 -> 4  cost 4   heap {4, 5, 8}
    //   pop 4, 5 -> 9  cost 13  heap {8, 9}
    //   pop 8, 9 -> 17 cost 30  heap {17}
    //
    // * COMPLEXITY: Time O(n log n), Space O(n).
    // =================================================================================
    static int connectSticks(int[] sticks) {
        PriorityQueue<Integer> pq = new PriorityQueue<>();
        for (int s : sticks) pq.add(s);
        int cost = 0;
        while (pq.size() > 1) {
            int merged = pq.poll() + pq.poll();      // two shortest
            cost += merged;
            pq.add(merged);
        }
        return cost;
    }

    public static void main(String[] args) {
        int[] a = {1, 8, 3, 5};
        System.out.println(connectBrute(a) + " " + connectSticks(a));   // 30 30
    }
}
