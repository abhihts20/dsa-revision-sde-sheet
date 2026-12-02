package a2z.m20_maths;

import java.util.Arrays;

/**
 * =====================================================================================
 * #510 Count primes in range L to R
 * https://takeuforward.org/practice/dsa/count-primes-in-range-l-to-r
 * =====================================================================================
 *
 * PROBLEM
 *     queries [[1,10],[10,20]]  ->  [4, 4]   ({2,3,5,7}, {11,13,17,19})
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * BRUTE: test each number in [L, R] by trial division per query: O(Q * (R-L) * sqrt R).
 * OPTIMAL: sieve up to maxR (the largest R over all queries) once, then build a prefix
 *   count array cnt[i] = number of primes in 1..i. A query [L, R] (inclusive range) is
 *   then "primes up to R" minus "primes up to L-1":
 *       answer = cnt[R] - cnt[L-1]          (O(1) per query)
 *   Example: cnt[1..10] = [0,1,2,2,3,3,4,4,4,4] (the primes are 2,3,5,7).
 *     [1,10]:  cnt[10] - cnt[0] = 4 - 0 = 4
 *     [4,10]:  cnt[10] - cnt[3] = 4 - 2 = 2  (5 and 7)
 *   Total O(N log log N + Q).
 * (For huge L, R with a small R - L, mention the SEGMENTED sieve.)
 * =====================================================================================
 */
public class P510_CountPrimesInRange {

    // =================================================================================
    // * APPROACH 1 — BRUTE
    // =================================================================================
    static int[] brute(int[][] queries) {
        int[] res = new int[queries.length];
        for (int q = 0; q < queries.length; q++)
            for (int x = queries[q][0]; x <= queries[q][1]; x++) if (isPrime(x)) res[q]++;
        return res;
    }

    private static boolean isPrime(int x) {
        if (x < 2) return false;
        for (int d = 2; (long) d * d <= x; d++) if (x % d == 0) return false;
        return true;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: sieve + prefix counts
    // =================================================================================
    // * DRY RUN: cnt[10] = 4, cnt[9] = 4, cnt[0] = 0 -> [1,10] = 4 - 0 = 4 ; [10,20] = 8 - 4 = 4
    // =================================================================================
    static int[] optimal(int[][] queries) {
        int max = 2;
        for (int[] q : queries) max = Math.max(max, q[1]);
        boolean[] composite = new boolean[max + 1];
        composite[0] = composite[1] = true;
        for (int p = 2; (long) p * p <= max; p++)
            if (!composite[p]) for (int m = p * p; m <= max; m += p) composite[m] = true;
        int[] cnt = new int[max + 1];
        for (int i = 1; i <= max; i++) cnt[i] = cnt[i - 1] + (composite[i] ? 0 : 1);   // prefix count
        int[] res = new int[queries.length];
        for (int q = 0; q < queries.length; q++) {
            int L = queries[q][0], R = queries[q][1];
            res[q] = cnt[R] - (L > 0 ? cnt[L - 1] : 0);
        }
        return res;
    }

    public static void main(String[] args) {
        int[][] q = {{1, 10}, {10, 20}};
        System.out.println(Arrays.toString(brute(q)) + " " + Arrays.toString(optimal(q)));   // [4, 4] x2
    }
}
