package patterns.t10_stackqueue;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * =====================================================================================
 * Q04 Shortest Subarray with Sum at Least K   PATTERN: monotonic deque over prefix sums
 * (LeetCode 862)
 * =====================================================================================
 *
 * PROBLEM
 *   Values may be NEGATIVE. Shortest non-empty subarray with sum >= K, or -1.
 *     [2,-1,2], K = 3  ->  3        [1,2], K = 4 -> -1        [84,-37,32,40,95], K=167 -> 3
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * The positive-only version is a plain sliding window (t02 Q06). Negatives break
 * monotonicity, so switch to prefix sums. Let P[0] = 0 and P[x] = a[0] + ... + a[x-1]
 * (the sum of the first x elements). Then the subarray a[i..j-1] has sum P[j] - P[i],
 * so the problem becomes: find indices i < j with P[j] - P[i] >= K and j - i as small
 * as possible (j - i is the subarray length).
 *   Example: a = [2, -1, 2], K = 3 -> P = [0, 2, 1, 3]. The pair i = 0, j = 3 gives
 *   P[3] - P[0] = 3 >= 3, length 3; no shorter pair works, so the answer is 3.
 * Two dominance rules give a MONOTONIC DEQUE of candidate starts i:
 *   1. If P[j] <= P[back], pop back: j is a later start with a smaller prefix, so it's
 *      better in every way (closer to any future end, and leaves a bigger difference).
 *   2. While P[j] - P[front] >= K: record j - front and pop front. Any later end would
 *      give a longer subarray with this start.
 *
 * | Approach                         | Time       | Space |
 * |----------------------------------|------------|-------|
 * | Brute: all subarrays             | O(n^2)     | O(1)  |
 * | Optimal: deque over prefix sums  | O(n)       | O(n)  |
 * =====================================================================================
 */
public class Q04_ShortestSubarraySumAtLeastK {

    // =================================================================================
    // * APPROACH 1 — BRUTE
    // =================================================================================
    static int brute(int[] a, int k) {
        int best = Integer.MAX_VALUE;
        for (int i = 0; i < a.length; i++) {
            long sum = 0;
            for (int j = i; j < a.length; j++) {
                sum += a[j];
                if (sum >= k) { best = Math.min(best, j - i + 1); break; }
            }
        }
        return best == Integer.MAX_VALUE ? -1 : best;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "P[0] = 0 and P[j] = the sum of the first j elements. The deque holds start indices
    // ?    with STRICTLY INCREASING prefix values. For each j: first, while P[j] - P[front]
    // ?    >= K, front is satisfied, so record j - front and pop it (it can't do better
    // ?    later). Then, while P[back] >= P[j], pop back, because j dominates it. Push j.
    // ?    Each index enters and leaves once: O(n)."
    //
    // * DRY RUN ([2,-1,2], K=3): P = [0,2,1,3]
    //   j0: dq [0] ; j1: 2-0 < 3, push -> [0,1] ; j2: 1-0 < 3, pop 1 (2 >= 1), push -> [0,2]
    //   j3: 3-0 >= 3 -> len 3, pop 0 ; 3-1 < 3 ; push -> answer 3
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static int optimal(int[] a, int k) {
        int n = a.length, best = Integer.MAX_VALUE;
        long[] P = new long[n + 1];
        for (int i = 0; i < n; i++) P[i + 1] = P[i] + a[i];
        Deque<Integer> dq = new ArrayDeque<>();
        for (int j = 0; j <= n; j++) {
            while (!dq.isEmpty() && P[j] - P[dq.peekFirst()] >= k) best = Math.min(best, j - dq.pollFirst());
            while (!dq.isEmpty() && P[dq.peekLast()] >= P[j]) dq.pollLast();   // dominated start
            dq.addLast(j);
        }
        return best == Integer.MAX_VALUE ? -1 : best;
    }

    public static void main(String[] args) {
        System.out.println(brute(new int[]{2, -1, 2}, 3) + " " + optimal(new int[]{2, -1, 2}, 3));                       // 3 3
        System.out.println(brute(new int[]{1, 2}, 4) + " " + optimal(new int[]{1, 2}, 4));                               // -1 -1
        System.out.println(brute(new int[]{84, -37, 32, 40, 95}, 167) + " " + optimal(new int[]{84, -37, 32, 40, 95}, 167));   // 3 3
    }
}
