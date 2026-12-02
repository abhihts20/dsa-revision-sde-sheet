package patterns.t04_binarysearch;

/**
 * =====================================================================================
 * Q02 Find Minimum in Rotated Sorted Array II (with duplicates)   PATTERN: rotated BS
 * (LeetCode 154)
 * =====================================================================================
 *
 * PROBLEM
 *     [2,2,2,0,1]  ->  0        [1,3,5] -> 1        [3,3,1,3] -> 1
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * A rotated sorted array means comparing mid with an endpoint to decide which side holds
 * the "drop". With duplicates, a[mid] == a[hi] is ambiguous ([3,3,1,3] vs [3,1,3,3]),
 * so shrink hi by one. That's safe because a[hi] has a copy at mid. Worst case O(n) (all
 * equal); average O(log n).
 *
 * | Approach                          | Time               | Space |
 * |-----------------------------------|--------------------|-------|
 * | Brute: linear scan                | O(n)               | O(1)  |
 * | Optimal: BS with hi-- on ties     | O(log n) avg, O(n) worst | O(1) |
 * =====================================================================================
 */
public class Q02_MinInRotatedWithDuplicates {

    // =================================================================================
    // * APPROACH 1 — BRUTE
    // =================================================================================
    static int brute(int[] a) {
        int m = a[0];
        for (int x : a) m = Math.min(m, x);
        return m;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: compare with the right end
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I compare a[mid] with a[hi].
    // ?    a[mid] > a[hi]: the drop is to the right of mid, so lo = mid + 1.
    // ?    a[mid] < a[hi]: mid..hi is sorted, so the minimum is at mid or to its left: hi = mid.
    // ?    a[mid] == a[hi]: I can't tell, but a[hi] has a duplicate at mid, so discarding hi
    // ?    loses nothing: hi--.
    // ?    Why compare with hi and not lo? With lo, a sorted (unrotated) array is
    // ?    indistinguishable from a rotated one."
    //
    // * DRY RUN [3,3,1,3]: lo0 hi3 mid1: 3 == 3 -> hi2 ; mid1: 3 > 1 -> lo2 ; lo == hi -> a[2] = 1
    // * COMPLEXITY: Time O(log n) average, O(n) worst (all duplicates), Space O(1).
    // =================================================================================
    static int optimal(int[] a) {
        int lo = 0, hi = a.length - 1;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (a[mid] > a[hi]) lo = mid + 1;
            else if (a[mid] < a[hi]) hi = mid;
            else hi--;                                // ambiguous: safely drop one copy
        }
        return a[lo];
    }

    public static void main(String[] args) {
        int[][] tests = {{2, 2, 2, 0, 1}, {1, 3, 5}, {3, 3, 1, 3}, {10, 1, 10, 10, 10}};
        for (int[] t : tests) System.out.print(brute(t) + "/" + optimal(t) + " ");   // 0/0 1/1 1/1 1/1
        System.out.println();
    }
}
