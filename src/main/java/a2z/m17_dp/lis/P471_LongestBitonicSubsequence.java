package a2z.m17_dp.lis;

/**
 * =====================================================================================
 * #471 Longest Bitonic Subsequence
 * https://takeuforward.org/practice/dsa/longest-bitonic-subsequence
 * =====================================================================================
 *
 * PROBLEM
 *   Longest subsequence that strictly increases then strictly decreases (either part may
 *   be empty).
 *     [1, 11, 2, 10, 4, 5, 2, 1]  ->  6   ([1, 2, 10, 4, 2, 1])
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "Fix the PEAK at index i. The best bitonic sequence with peak i = (LIS ending at i) +
 *  (longest decreasing subsequence starting at i) - 1 (the peak is counted twice).
 *  inc[i]: LIS from the left; dec[i]: LIS from the right (i.e. decreasing going right).
 *  O(n^2) with the simple dp; O(n log n) with binary-search LIS on both sides."
 * =====================================================================================
 */
public class P471_LongestBitonicSubsequence {

    // =================================================================================
    // * APPROACH 1 — Two O(n^2) LIS passes
    // =================================================================================
    // * DRY RUN
    //   inc = [1, 2, 2, 3, 3, 4, 2, 1]
    //   dec = [1, 5, 2, 4, 3, 3, 2, 1]
    //   inc + dec - 1: max at i=3 (10): 3 + 4 - 1 = 6 ; i=5 (5): 4 + 3 - 1 = 6 -> 6
    // * COMPLEXITY: Time O(n^2), Space O(n).
    // =================================================================================
    static int quadratic(int[] a) {
        int n = a.length, best = 0;
        int[] inc = new int[n], dec = new int[n];
        for (int i = 0; i < n; i++) {
            inc[i] = 1;
            for (int j = 0; j < i; j++) if (a[j] < a[i]) inc[i] = Math.max(inc[i], inc[j] + 1);
        }
        for (int i = n - 1; i >= 0; i--) {
            dec[i] = 1;
            for (int j = n - 1; j > i; j--) if (a[j] < a[i]) dec[i] = Math.max(dec[i], dec[j] + 1);
        }
        for (int i = 0; i < n; i++) best = Math.max(best, inc[i] + dec[i] - 1);   // peak counted once
        return best;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: binary-search LIS lengths from both sides
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "While building tails left-to-right, the insert position + 1
    // ?   is the LIS length ending at i. Do the same right-to-left for dec. O(n log n)."
    // =================================================================================
    static int optimal(int[] a) {
        int n = a.length, best = 0;
        int[] inc = lisEnding(a);
        int[] rev = new int[n];
        for (int i = 0; i < n; i++) rev[i] = a[n - 1 - i];
        int[] decRev = lisEnding(rev);
        for (int i = 0; i < n; i++) best = Math.max(best, inc[i] + decRev[n - 1 - i] - 1);
        return best;
    }

    private static int[] lisEnding(int[] a) {
        int[] tails = new int[a.length], len = new int[a.length];
        int size = 0;
        for (int i = 0; i < a.length; i++) {
            int lo = 0, hi = size;
            while (lo < hi) { int mid = (lo + hi) >>> 1; if (tails[mid] < a[i]) lo = mid + 1; else hi = mid; }
            tails[lo] = a[i];
            if (lo == size) size++;
            len[i] = lo + 1;                         // LIS length ending at i
        }
        return len;
    }

    public static void main(String[] args) {
        int[] a = {1, 11, 2, 10, 4, 5, 2, 1};
        System.out.println(quadratic(a) + " " + optimal(a));   // 6 6
    }
}
