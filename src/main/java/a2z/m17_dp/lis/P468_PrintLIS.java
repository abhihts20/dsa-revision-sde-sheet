package a2z.m17_dp.lis;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * =====================================================================================
 * #468 Print Longest Increasing Subsequence
 * https://takeuforward.org/practice/dsa/print-longest-increasing-subsequence
 * =====================================================================================
 *
 * PROBLEM
 *   Return one LIS (the one whose chosen indices are lexicographically smallest).
 *     [5, 4, 11, 1, 16, 8]  ->  [5, 11, 16]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "The tails/binary-search trick gives only the LENGTH. To print, use the O(n^2) dp with a
 *  parent array: when dp[j] + 1 improves dp[i], set parent[i] = j. Then start at the
 *  index with the max dp and follow parents back, then reverse.
 *  Lexicographically smallest indices: build it from the FRONT instead. Compute
 *  L[i] = LIS STARTING at i (scan right to left); then greedily pick the smallest index
 *  with L = best, then the smallest next index with a larger value and L = best-1, etc.
 *  O(n^2)."
 * (An O(n log n) printable version stores, for each tails position, the index plus the
 *  parent index.)
 * =====================================================================================
 */
public class P468_PrintLIS {

    // =================================================================================
    // * APPROACH 1 — dp ending at i + parent pointers (Striver's method)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "dp[i] = LIS ending at i, parent[i] = previous index (itself initially). Update only
    // ?    on STRICT improvement so the earliest j wins. Backtrack from the first index with
    // ?    max dp. O(n^2)."
    //
    // * DRY RUN: dp = [1,1,2,1,3,2], parent[2]=0, parent[4]=2 -> 4 -> 2 -> 0 -> [5, 11, 16]
    // =================================================================================
    static List<Integer> lisParent(int[] a) {
        int n = a.length, best = 0, last = 0;
        int[] dp = new int[n], parent = new int[n];
        for (int i = 0; i < n; i++) {
            dp[i] = 1;
            parent[i] = i;
            for (int j = 0; j < i; j++)
                if (a[j] < a[i] && dp[j] + 1 > dp[i]) { dp[i] = dp[j] + 1; parent[i] = j; }
            if (dp[i] > best) { best = dp[i]; last = i; }
        }
        List<Integer> res = new ArrayList<>();
        res.add(a[last]);
        while (parent[last] != last) {
            last = parent[last];
            res.add(a[last]);
        }
        Collections.reverse(res);
        return res;
    }

    // =================================================================================
    // * APPROACH 2 — Lexicographically smallest indices via LIS-starting-at-i
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "start[i] = LIS beginning at i (computed right-to-left). The answer length is
    // ?    max start. I walk left-to-right, taking index i if start[i] equals the remaining
    // ?    length needed and a[i] is larger than the last taken value. The first such index
    // ?    is always the smallest possible choice. O(n^2)."
    //
    // * DRY RUN (a = [5, 4, 11, 1, 16, 8])
    //   start[i] is the length of the longest increasing subsequence STARTING at i,
    //   filled from the back. Anchoring at the start (rather than the end, as the usual
    //   LIS does) is what lets the answer be read off left to right.
    //    i | a[i] | start[i] | from
    //    5 |   8  |    1     | nothing to its right
    //    4 |  16  |    1     | 8 < 16, so no extension
    //    3 |   1  |    2     | 1 -> 16 or 1 -> 8
    //    2 |  11  |    2     | 11 -> 16
    //    1 |   4  |    3     | 4 -> 11 -> 16
    //    0 |   5  |    3     | 5 -> 11 -> 16
    //   best = 3.
    //   Then one forward pass takes the FIRST index whose start[] equals the remaining
    //   need and whose value continues the chain:
    //    i | a[i] | start[i] == need ? | a[i] > lastVal ? | action
    //    0 |   5  | 3 == 3 yes         | 5 > -INF yes     | take 5, need = 2
    //    1 |   4  | 3 != 2             | —                | skip
    //    2 |  11  | 2 == 2 yes         | 11 > 5 yes       | take 11, need = 1
    //    3 |   1  | 2 != 1             | —                | skip
    //    4 |  16  | 1 == 1 yes         | 16 > 11 yes      | take 16, need = 0
    //   -> [5, 11, 16].
    //   Scanning left to right and taking the first eligible index at each step is what
    //   makes the result lexicographically smallest: index 0 holds 5 while index 1 holds
    //   4, and although 4 also starts a length-3 chain (4 -> 11 -> 16), 5 comes first in
    //   the array, so the earlier INDEX wins — the tie is broken by position, not value.
    //
    // =================================================================================
    static List<Integer> lisLexSmallest(int[] a) {
        int n = a.length, best = 0;
        int[] start = new int[n];
        for (int i = n - 1; i >= 0; i--) {
            start[i] = 1;
            for (int j = i + 1; j < n; j++) if (a[j] > a[i]) start[i] = Math.max(start[i], 1 + start[j]);
            best = Math.max(best, start[i]);
        }
        List<Integer> res = new ArrayList<>();
        int need = best, lastVal = Integer.MIN_VALUE;
        for (int i = 0; i < n && need > 0; i++) {
            if (start[i] == need && a[i] > lastVal) {
                res.add(a[i]);
                lastVal = a[i];
                need--;
            }
        }
        return res;
    }

    public static void main(String[] args) {
        int[] a = {5, 4, 11, 1, 16, 8};
        System.out.println(lisParent(a) + " " + lisLexSmallest(a));   // [5, 11, 16] x2
    }
}
