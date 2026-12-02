package patterns.t02_twopointers_slidingwindow;

import java.util.Arrays;

/**
 * =====================================================================================
 * Q03 Remove Duplicates from Sorted Array II   PATTERN: read/write pointers
 * (LeetCode 80)
 * =====================================================================================
 *
 * PROBLEM
 *   Sorted array: keep each value AT MOST TWICE, in place. Return the new length k.
 *     [1,1,1,2,2,3]  ->  k = 5, [1,1,2,2,3]
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * "In place", "keep relative order", "remove some elements" means read/write pointers.
 * Generalised rule for "at most K copies" on a SORTED array: keep a[read] iff
 *   write < K  or  a[read] != a[write - K].
 *
 * | Approach                            | Time   | Space |
 * |-------------------------------------|--------|-------|
 * | Brute: shift left on every removal  | O(n^2) | O(1)  |
 * | Better: count runs into a new list  | O(n)   | O(n)  |
 * | Optimal: write-pointer comparison   | O(n)   | O(1)  |
 * =====================================================================================
 */
public class Q03_RemoveDuplicatesII {

    // =================================================================================
    // * APPROACH 1 — BRUTE: delete extra copies by shifting
    // =================================================================================
    static int brute(int[] a) {
        int n = a.length, i = 2;
        while (i < n) {
            if (a[i] == a[i - 1] && a[i] == a[i - 2]) {
                System.arraycopy(a, i + 1, a, i, n - i - 1);   // shift left over a[i]
                n--;
            } else i++;
        }
        return n;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: copy at most two per run into a buffer
    // =================================================================================
    static int better(int[] a) {
        int[] buf = new int[a.length];
        int k = 0, i = 0;
        while (i < a.length) {
            int j = i;
            while (j < a.length && a[j] == a[i]) j++;   // run [i, j)
            for (int c = 0; c < Math.min(2, j - i); c++) buf[k++] = a[i];
            i = j;
        }
        System.arraycopy(buf, 0, a, 0, k);
        return k;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: compare with the element two places back in the OUTPUT
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "write marks the end of the kept prefix. For each element, if fewer than 2 are
    // ?    kept, or it differs from a[write-2], keeping it can't create a third copy, because
    // ?    the array is sorted, so all copies are adjacent in the output. Copy it to a[write++].
    // ?    O(n), O(1)."
    //
    // * DRY RUN [1,1,1,2,2,3]
    //   1 (w<2) keep -> w1 ; 1 (w<2) keep -> w2 ; 1 == a[0] skip ; 2 != a[0] keep -> w3 ;
    //   2 != a[1]=1 keep -> w4 ; 3 != a[2]=2 keep -> w5   => [1,1,2,2,3], k = 5
    //
    // WHY COMPARE WITH a[write-2] AND NOT a[read-2]? The input positions may already be
    //   overwritten; the output prefix is what matters.
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static int optimal(int[] a) {
        int write = 0;
        for (int x : a)
            if (write < 2 || x != a[write - 2]) a[write++] = x;
        return write;
    }

    public static void main(String[] args) {
        int[] a = {1, 1, 1, 2, 2, 3}, b = a.clone(), c = a.clone();
        int k1 = brute(a), k2 = better(b), k3 = optimal(c);
        System.out.println(k1 + " " + k2 + " " + k3 + " " + Arrays.toString(Arrays.copyOf(c, k3)));   // 5 5 5 [1,1,2,2,3]
    }
}
