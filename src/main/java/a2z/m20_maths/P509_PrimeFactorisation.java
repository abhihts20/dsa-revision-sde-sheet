package a2z.m20_maths;

import java.util.ArrayList;
import java.util.List;

/**
 * =====================================================================================
 * #509 Prime factorisation of a Number (many queries)
 * https://takeuforward.org/practice/dsa/prime-factorisation-of-a-number
 * =====================================================================================
 *
 * PROBLEM
 *     queries [12, 7, 30]  ->  [[2,2,3], [7], [2,3,5]]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * BRUTE: trial division per query, O(sqrt(x)) each: O(Q sqrt(maxX)).
 * OPTIMAL for many queries: precompute SPF[x] = smallest prime factor with a sieve
 *   (O(N log log N)). Then factorise x by repeatedly dividing by SPF[x]: O(log x) per
 *   query, since each division at least halves x.
 * =====================================================================================
 */
public class P509_PrimeFactorisation {

    // =================================================================================
    // * APPROACH 1 — Trial division
    // =================================================================================
    static List<Integer> trial(int x) {
        List<Integer> f = new ArrayList<>();
        for (int d = 2; (long) d * d <= x; d++)
            while (x % d == 0) { f.add(d); x /= d; }
        if (x > 1) f.add(x);                         // leftover prime > sqrt
        return f;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: smallest-prime-factor sieve
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "spf[i] = i initially. For each prime p with p*p <= N, for multiples m from p*p, if
    // ?    spf[m] is still m, set it to p. A query: while x > 1, record spf[x], x /= spf[x]."
    // * DRY RUN (30): spf 2 -> 15 ; spf 3 -> 5 ; spf 5 -> 1 -> [2, 3, 5]
    // =================================================================================
    static int[] spfSieve(int N) {
        int[] spf = new int[N + 1];
        for (int i = 0; i <= N; i++) spf[i] = i;
        for (int p = 2; (long) p * p <= N; p++) {
            if (spf[p] != p) continue;               // not prime
            for (int m = p * p; m <= N; m += p) if (spf[m] == m) spf[m] = p;
        }
        return spf;
    }

    static List<List<Integer>> factorAll(int[] queries) {
        int max = 2;
        for (int q : queries) max = Math.max(max, q);
        int[] spf = spfSieve(max);
        List<List<Integer>> res = new ArrayList<>();
        for (int x : queries) {
            List<Integer> f = new ArrayList<>();
            while (x > 1) {
                f.add(spf[x]);
                x /= spf[x];
            }
            res.add(f);
        }
        return res;
    }

    public static void main(String[] args) {
        int[] q = {12, 7, 30};
        List<List<Integer>> t = new ArrayList<>();
        for (int x : q) t.add(trial(x));
        System.out.println(t + " " + factorAll(q));   // [[2, 2, 3], [7], [2, 3, 5]] x2
    }
}
