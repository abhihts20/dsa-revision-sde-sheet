package patterns.t03_hashing;

import java.util.HashMap;
import java.util.Map;

/**
 * =====================================================================================
 * Q02 Contiguous Array                      PATTERN: prefix sum + first-index map (longest)
 * (LeetCode 525)
 * =====================================================================================
 *
 * PROBLEM
 *   Binary array; longest contiguous subarray with an EQUAL number of 0s and 1s.
 *     [0,1,0]  ->  2        [0,1,1,0,1,1,1,0] -> 4
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * TRANSFORM: treat 0 as -1. "Equal 0s and 1s" becomes "subarray sum == 0", i.e. the
 * longest subarray with sum 0 (sheet #127). Two equal prefix sums at l and r mean a
 * zero-sum subarray (l, r]. For LONGEST, store the FIRST index of each prefix value.
 *
 * | Approach                          | Time   | Space |
 * |-----------------------------------|--------|-------|
 * | Brute: all subarrays with counts  | O(n^2) | O(1)  |
 * | Better: array offset instead of map (prefix in [-n, n]) | O(n) | O(n) |
 * | Optimal: HashMap first-index      | O(n)   | O(n)  |
 * =====================================================================================
 */
public class Q02_ContiguousArray {

    // =================================================================================
    // * APPROACH 1 — BRUTE
    // =================================================================================
    static int brute(int[] a) {
        int best = 0;
        for (int i = 0; i < a.length; i++) {
            int bal = 0;
            for (int j = i; j < a.length; j++) {
                bal += a[j] == 1 ? 1 : -1;
                if (bal == 0) best = Math.max(best, j - i + 1);
            }
        }
        return best;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL (map): first occurrence of every prefix balance
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Running balance: +1 for 1, -1 for 0. If the balance at r was already seen at l,
    // ?    then a[l+1..r] has equal counts. To make it LONGEST, I keep only the first index
    // ?    of each balance. Seed balance 0 at index -1 so subarrays starting at 0 count.
    // ?    O(n)."
    //
    // * DRY RUN [0,1,0]: bal -1 (first at 0) ; 0 (seen at -1 -> len 2) ; -1 (seen at 0 -> len 2) -> 2
    // ! EDGE CASES: no valid subarray -> 0.
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static int optimalMap(int[] a) {
        Map<Integer, Integer> first = new HashMap<>();
        first.put(0, -1);
        int bal = 0, best = 0;
        for (int i = 0; i < a.length; i++) {
            bal += a[i] == 1 ? 1 : -1;
            Integer j = first.putIfAbsent(bal, i);    // keep the earliest index
            if (j != null) best = Math.max(best, i - j);
        }
        return best;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL (array): the balance lies in [-n, n], so index with an offset
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Same logic without hashing overhead: first[bal + n]."
    // =================================================================================
    static int optimalArray(int[] a) {
        int n = a.length;
        int[] first = new int[2 * n + 1];
        java.util.Arrays.fill(first, -2);            // -2 = unseen
        first[n] = -1;                                // balance 0 at index -1
        int bal = 0, best = 0;
        for (int i = 0; i < n; i++) {
            bal += a[i] == 1 ? 1 : -1;
            if (first[bal + n] == -2) first[bal + n] = i;
            else best = Math.max(best, i - first[bal + n]);
        }
        return best;
    }

    public static void main(String[] args) {
        int[] a = {0, 1, 0}, b = {0, 1, 1, 0, 1, 1, 1, 0};
        System.out.println(brute(a) + " " + optimalMap(a) + " " + optimalArray(a));   // 2 2 2
        System.out.println(brute(b) + " " + optimalMap(b) + " " + optimalArray(b));   // 4 4 4
    }
}
