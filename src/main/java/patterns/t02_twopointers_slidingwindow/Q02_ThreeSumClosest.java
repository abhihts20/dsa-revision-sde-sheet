package patterns.t02_twopointers_slidingwindow;

import java.util.Arrays;

/**
 * =====================================================================================
 * Q02 3Sum Closest                          PATTERN: sort + fix one + opposite ends
 * (LeetCode 16)
 * =====================================================================================
 *
 * PROBLEM
 *   Return the sum of three numbers closest to target (exactly one answer exists).
 *     [-1, 2, 1, -4], target 1  ->  2   (-1 + 2 + 1)
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * "k-sum" family: fix k-2 elements with loops, then solve the remaining pair with
 * opposite-end pointers on the SORTED array. The pointer moves follow the sign of
 * (sum - target).
 *
 * | Approach                           | Time        | Space |
 * |------------------------------------|-------------|-------|
 * | Brute: all triplets                | O(n^3)      | O(1)  |
 * | Better: fix two + binary search    | O(n^2 log n)| O(1)  |
 * | Optimal: fix one + two pointers    | O(n^2)      | O(1)  |
 * =====================================================================================
 */
public class Q02_ThreeSumClosest {

    // =================================================================================
    // * APPROACH 1 — BRUTE
    // =================================================================================
    static int brute(int[] a, int target) {
        int best = a[0] + a[1] + a[2];
        for (int i = 0; i < a.length; i++)
            for (int j = i + 1; j < a.length; j++)
                for (int k = j + 1; k < a.length; k++) {
                    int s = a[i] + a[j] + a[k];
                    if (Math.abs(s - target) < Math.abs(best - target)) best = s;
                }
        return best;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: fix i, j and binary-search the best third element
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "After sorting, for each pair (i, j) the ideal third value
    // ?   is target - a[i] - a[j]. Binary search for it in (j, n) and check both neighbours of
    // ?   the insertion point. O(n^2 log n)."
    // =================================================================================
    static int better(int[] input, int target) {
        int[] a = input.clone();
        Arrays.sort(a);
        int n = a.length, best = a[0] + a[1] + a[2];
        for (int i = 0; i < n; i++)
            for (int j = i + 1; j < n - 1; j++) {
                int want = target - a[i] - a[j];
                int lo = j + 1, hi = n - 1;
                while (lo < hi) { int mid = (lo + hi) >>> 1; if (a[mid] < want) lo = mid + 1; else hi = mid; }
                for (int k : new int[]{lo, lo - 1}) {
                    if (k <= j || k >= n) continue;
                    int s = a[i] + a[j] + a[k];
                    if (Math.abs(s - target) < Math.abs(best - target)) best = s;
                }
            }
        return best;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: sort, fix i, two pointers on the rest
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Sort. For each i, set l = i+1, r = n-1. Compute s = a[i] + a[l] + a[r] and update
    // ?    best if it's closer. If s < target, I need a bigger sum, so l++; if s > target,
    // ?    r--; if equal, return immediately. O(n^2) total."
    //
    // * DRY RUN (sorted [-4,-1,1,2], target 1)
    //   i=0 (-4): l=-1, r=2 -> -3 (dist 4) -> l++ ; l=1, r=2 -> -1 (dist 2) -> l++ ; stop
    //   i=1 (-1): l=1, r=2 -> 2 (dist 1) -> best 2 -> r-- ; stop -> answer 2
    // * COMPLEXITY: Time O(n^2), Space O(1) (excluding the sort).
    // =================================================================================
    static int optimal(int[] input, int target) {
        int[] a = input.clone();
        Arrays.sort(a);
        int best = a[0] + a[1] + a[2];
        for (int i = 0; i < a.length - 2; i++) {
            int l = i + 1, r = a.length - 1;
            while (l < r) {
                int s = a[i] + a[l] + a[r];
                if (Math.abs(s - target) < Math.abs(best - target)) best = s;
                if (s == target) return s;            // can't get closer than 0
                if (s < target) l++; else r--;
            }
        }
        return best;
    }

    public static void main(String[] args) {
        int[] a = {-1, 2, 1, -4};
        System.out.println(brute(a, 1) + " " + better(a, 1) + " " + optimal(a, 1));   // 2 2 2
        int[] b = {0, 0, 0};
        System.out.println(brute(b, 1) + " " + better(b, 1) + " " + optimal(b, 1));   // 0 0 0
    }
}
