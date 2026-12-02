package patterns.t03_hashing;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * =====================================================================================
 * Q04 4Sum II                               PATTERN: pair split (meet in the middle)
 * (LeetCode 454)
 * =====================================================================================
 *
 * PROBLEM
 *   Four arrays of length n. Count tuples (i,j,k,l) with A[i]+B[j]+C[k]+D[l] == 0.
 *     A=[1,2], B=[-2,-1], C=[-1,2], D=[0,2]  ->  2
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * Four independent choices: brute O(n^4). Split into two HALVES (A,B) and (C,D): hash every
 * A+B sum with its frequency, then for each C+D look up -(C+D). Complement lookup on pair
 * sums: O(n^2).
 *
 * | Approach                                  | Time         | Space  |
 * |-------------------------------------------|--------------|--------|
 * | Brute: four loops                         | O(n^4)       | O(1)   |
 * | Better: three loops + hash of D           | O(n^3)       | O(n)   |
 * | Better': sort C+D sums, binary search     | O(n^2 log n) | O(n^2) |
 * | Optimal: hash A+B, look up -(C+D)         | O(n^2)       | O(n^2) |
 * =====================================================================================
 */
public class Q04_FourSumII {

    // =================================================================================
    // * APPROACH 1 — BRUTE
    // =================================================================================
    static int brute(int[] A, int[] B, int[] C, int[] D) {
        int count = 0;
        for (int a : A) for (int b : B) for (int c : C) for (int d : D) if (a + b + c + d == 0) count++;
        return count;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: hash D, loop over A, B, C
    // =================================================================================
    static int better(int[] A, int[] B, int[] C, int[] D) {
        Map<Integer, Integer> fd = new HashMap<>();
        for (int d : D) fd.merge(d, 1, Integer::sum);
        int count = 0;
        for (int a : A) for (int b : B) for (int c : C) count += fd.getOrDefault(-(a + b + c), 0);
        return count;
    }

    // =================================================================================
    // * APPROACH 3 — Sorted pair sums + binary search
    // =================================================================================
    static int sorted(int[] A, int[] B, int[] C, int[] D) {
        int n = C.length;
        int[] cd = new int[n * D.length];
        int k = 0;
        for (int c : C) for (int d : D) cd[k++] = c + d;
        Arrays.sort(cd);
        int count = 0;
        for (int a : A)
            for (int b : B) {
                int want = -(a + b);
                count += upper(cd, want) - lower(cd, want);   // occurrences of want
            }
        return count;
    }

    private static int lower(int[] a, int x) { int lo = 0, hi = a.length; while (lo < hi) { int m = (lo + hi) >>> 1; if (a[m] < x) lo = m + 1; else hi = m; } return lo; }

    private static int upper(int[] a, int x) { int lo = 0, hi = a.length; while (lo < hi) { int m = (lo + hi) >>> 1; if (a[m] <= x) lo = m + 1; else hi = m; } return lo; }

    // =================================================================================
    // * APPROACH 4 — OPTIMAL: HashMap of A+B frequencies
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I store how many (i, j) pairs give each A[i]+B[j]. Then for each (k, l), the tuples
    // ?    completing to zero are exactly the pairs with A+B == -(C[k]+D[l]), so I add that
    // ?    frequency. Two O(n^2) passes."
    //
    // * DRY RUN: A+B sums {-1:1, 0:2, 1:1} ; C+D: -1 -> look up 1 (1) ; 1 -> -1 (1) ; 2 -> -2 (0) ;
    //   4 -> -4 (0) -> total 2
    // * COMPLEXITY: Time O(n^2), Space O(n^2).
    // =================================================================================
    static int optimal(int[] A, int[] B, int[] C, int[] D) {
        Map<Integer, Integer> ab = new HashMap<>();
        for (int a : A) for (int b : B) ab.merge(a + b, 1, Integer::sum);
        int count = 0;
        for (int c : C) for (int d : D) count += ab.getOrDefault(-(c + d), 0);
        return count;
    }

    public static void main(String[] args) {
        int[] A = {1, 2}, B = {-2, -1}, C = {-1, 2}, D = {0, 2};
        System.out.println(brute(A, B, C, D) + " " + better(A, B, C, D) + " " + sorted(A, B, C, D) + " " + optimal(A, B, C, D));   // 2 x4
    }
}
