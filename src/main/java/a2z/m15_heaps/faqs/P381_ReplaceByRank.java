package a2z.m15_heaps.faqs;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;

/**
 * =====================================================================================
 * #381 Replace Elements by Their Rank
 * https://takeuforward.org/practice/dsa/replace-elements-by-their-rank
 * =====================================================================================
 *
 * PROBLEM
 *   Replace each element with its rank among DISTINCT values (1 = smallest, equal values
 *   share a rank).
 *     [40, 10, 20, 10]  ->  [3, 1, 2, 1]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Brute: for each element, count distinct values smaller than it: O(n^2).
 * 2. Optimal: sort a copy (or pop from a min-heap), assign ranks to distinct values in
 *    increasing order in a HashMap, then map each element: O(n log n).
 * =====================================================================================
 */
public class P381_ReplaceByRank {

    // =================================================================================
    // * APPROACH 1 — BRUTE: count distinct smaller values
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Rank = 1 + the number of distinct values smaller than the element. For each element
    // ?    I collect smaller values in a set and use its size. O(n^2)."
    //
    // * DRY RUN (arr = [40, 10, 20, 10])
    //   For each element, every other element is scanned and the DISTINCT smaller values
    //   are collected into a set; the rank is that count plus one.
    //    i | arr[i] | distinct smaller values | rank
    //    0 |   40   | {10, 20}                |  3
    //    1 |   10   | {}                      |  1
    //    2 |   20   | {10}                    |  2
    //    3 |   10   | {}                      |  1
    //   -> [3, 1, 2, 1].
    //   The set is what handles duplicates correctly: 10 appears twice but contributes
    //   one step of rank, so both 10s rank 1 and 20 ranks 2 rather than 3. Using a plain
    //   count instead of a set would give 40 a rank of 4.
    //   Cost is O(n^2) with a fresh HashSet per element. Sorting the distinct values once
    //   and mapping value -> rank gives O(n log n) and one pass.
    //
    // * COMPLEXITY: Time O(n^2), Space O(n).
    // =================================================================================
    static int[] rankBrute(int[] arr) {
        int[] res = new int[arr.length];
        for (int i = 0; i < arr.length; i++) {
            java.util.Set<Integer> smaller = new java.util.HashSet<>();
            for (int x : arr) if (x < arr[i]) smaller.add(x);
            res[i] = smaller.size() + 1;
        }
        return res;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: min-heap (or sort) to assign ranks to distinct values
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I push all values into a min-heap and pop them in increasing order. Each time I see
    // ?    a value that isn't in my rank map yet, I give it the next rank. Then I replace each
    // ?    array element with map[value]. The heap operations dominate: O(n log n). Sorting a
    // ?    copy instead of the heap works the same way."
    //
    // * DRY RUN ([40, 10, 20, 10])
    //   pops: 10 -> rank 1 ; 10 (seen) ; 20 -> rank 2 ; 40 -> rank 3
    //   map {10:1, 20:2, 40:3} -> [3, 1, 2, 1]
    //
    // * COMPLEXITY: Time O(n log n), Space O(n).
    // =================================================================================
    static int[] rank(int[] arr) {
        PriorityQueue<Integer> pq = new PriorityQueue<>();
        for (int x : arr) pq.add(x);
        Map<Integer, Integer> rankOf = new HashMap<>();
        int next = 1;
        while (!pq.isEmpty()) {
            int v = pq.poll();
            if (!rankOf.containsKey(v)) rankOf.put(v, next++);   // new distinct value
        }
        int[] res = new int[arr.length];
        for (int i = 0; i < arr.length; i++) res[i] = rankOf.get(arr[i]);
        return res;
    }

    public static void main(String[] args) {
        int[] a = {40, 10, 20, 10};
        System.out.println(Arrays.toString(rankBrute(a)) + " " + Arrays.toString(rank(a)));   // [3, 1, 2, 1] x2
    }
}
