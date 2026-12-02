package patterns.t01_arrays;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * =====================================================================================
 * Q04 First Missing Positive                PATTERN: cyclic sort (index = home of value)
 * (LeetCode 41)
 * =====================================================================================
 *
 * PROBLEM
 *   Smallest positive integer not present, in O(n) time and O(1) extra space.
 *     [3, 4, -1, 1] -> 2      [1, 2, 0] -> 3      [7, 8, 9] -> 1
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * KEY OBSERVATION: with n elements the answer is in [1 .. n+1], so only values in [1..n]
 * matter. "Values in a known range [1..n]" + "O(1) space" is the cyclic sort signal: put
 * value v at index v-1. The first index i with a[i] != i+1 gives the answer i+1.
 *
 * | Approach                 | Time       | Space |
 * |--------------------------|------------|-------|
 * | Brute: check 1, 2, 3...  | O(n^2)     | O(1)  |
 * | Better: sort / HashSet   | O(n log n) / O(n) | O(1) / O(n) |
 * | Optimal: cyclic sort     | O(n)       | O(1)  |
 * =====================================================================================
 */
public class Q04_FirstMissingPositive {

    // =================================================================================
    // * APPROACH 1 — BRUTE
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Try k = 1, 2, ... and linearly search for each one; the
    // ?   answer is at most n+1, so O(n^2)."
    // =================================================================================
    static int brute(int[] a) {
        for (int k = 1; ; k++) {
            boolean found = false;
            for (int x : a) if (x == k) { found = true; break; }
            if (!found) return k;
        }
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: HashSet
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Put everything in a set, then probe 1..n+1. O(n) time
    // ?   but O(n) space, which breaks the O(1)-space constraint."
    // =================================================================================
    static int better(int[] a) {
        Set<Integer> s = new HashSet<>();
        for (int x : a) s.add(x);
        for (int k = 1; ; k++) if (!s.contains(k)) return k;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: cyclic sort in place
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I use the array itself as the hash table: value v should sit at index v-1. For
    // ?    each i, while a[i] is in [1..n] and its home doesn't already hold it, I swap it
    // ?    home. Negative, zero, too-large and duplicate values just stay put. Then the first
    // ?    index i with a[i] != i+1 means i+1 is missing; if none, the answer is n+1. Each
    // ?    swap places one value for good, so at most n swaps: O(n), O(1) extra."
    //
    // * DRY RUN [3, 4, -1, 1]
    //   i=0: 3 -> swap with idx2 -> [-1,4,3,1] ; -1 can't place -> i=1
    //   i=1: 4 -> swap with idx3 -> [-1,1,3,4] ; 1 -> swap with idx0 -> [1,-1,3,4] ; -1 stop
    //   i=2: 3 home ; i=3: 4 home
    //   scan: idx1 holds -1 != 2 -> answer 2
    //
    // ! EDGE CASES: duplicates (the a[home] != a[i] guard prevents infinite swaps) ; all
    // !   values out of range -> 1.
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static int optimal(int[] input) {
        int[] a = input.clone();                      // keep the caller's array intact
        PatternGuide.cyclicSort(a);
        for (int i = 0; i < a.length; i++) if (a[i] != i + 1) return i + 1;
        return a.length + 1;
    }

    public static void main(String[] args) {
        int[][] tests = {{3, 4, -1, 1}, {1, 2, 0}, {7, 8, 9}, {1, 1, 2, 2}};
        for (int[] t : tests) System.out.print(brute(t) + "/" + better(t) + "/" + optimal(t) + "  ");   // 2 3 1 3
        System.out.println(Arrays.toString(tests[0]));   // input unchanged
    }
}
