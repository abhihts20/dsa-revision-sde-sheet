package a2z.m20_maths;

import java.util.ArrayList;
import java.util.List;

/**
 * =====================================================================================
 * #508 Print all primes till N (Sieve of Eratosthenes)
 * https://takeuforward.org/practice/dsa/print-all-primes-till-n
 * =====================================================================================
 *
 * PROBLEM
 *     n = 20  ->  [2, 3, 5, 7, 11, 13, 17, 19]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * BRUTE: trial-divide each number up to sqrt(i): O(n sqrt n).
 * SIEVE: assume all are prime; for each prime p (p*p <= n), cross out its multiples
 *   starting at p*p (smaller multiples were already crossed out by smaller primes).
 *   O(n log log n) time, O(n) space.
 * WHY START AT p*p? "Any multiple k*p with k < p has a smaller prime factor and was already
 * marked."
 * =====================================================================================
 */
public class P508_SieveOfEratosthenes {

    // =================================================================================
    // * APPROACH 1 — Trial division
    // =================================================================================
    static List<Integer> brute(int n) {
        List<Integer> res = new ArrayList<>();
        for (int i = 2; i <= n; i++) {
            boolean prime = true;
            for (int d = 2; (long) d * d <= i && prime; d++) if (i % d == 0) prime = false;
            if (prime) res.add(i);
        }
        return res;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: Sieve of Eratosthenes
    // =================================================================================
    // * DRY RUN (n = 20): p=2 crosses 4,6,...,20 ; p=3 crosses 9,12,15,18 ; p=5: 25 > 20 stop
    //   remaining: 2 3 5 7 11 13 17 19
    // =================================================================================
    static List<Integer> sieve(int n) {
        boolean[] composite = new boolean[n + 1];
        for (int p = 2; (long) p * p <= n; p++) {
            if (composite[p]) continue;
            for (int m = p * p; m <= n; m += p) composite[m] = true;   // cross out multiples
        }
        List<Integer> res = new ArrayList<>();
        for (int i = 2; i <= n; i++) if (!composite[i]) res.add(i);
        return res;
    }

    public static void main(String[] args) {
        System.out.println(brute(20) + " " + sieve(20));   // [2, 3, 5, 7, 11, 13, 17, 19] x2
    }
}
