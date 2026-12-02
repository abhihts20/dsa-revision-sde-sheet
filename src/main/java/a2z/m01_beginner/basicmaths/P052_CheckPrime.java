package a2z.m01_beginner.basicmaths;

/**
 * =====================================================================================
 * #52 Check for Prime Number
 * https://takeuforward.org/practice/dsa/check-for-prime-number
 * =====================================================================================
 *
 * PROBLEM
 *   Return true if n has exactly two divisors: 1 and itself.
 *     29 -> true, 49 -> false (7 * 7), 1 -> false
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying: "0 and 1 are not prime; 2 is the only even prime."
 * 2. Progression: "Count all divisors: O(n). Trial division up to sqrt(n): O(√n).
 *    The 6k ± 1 optimisation keeps O(√n) but checks about 1/3 as many candidates.
 *    For MANY queries, precompute with a sieve (#53, #508)."
 * 3. KEY INSIGHT: "If n = a * b with a <= b, then a <= √n. So if nothing in [2, √n]
 *    divides n, nothing does."
 * 4. Approaches at a glance:
 *    | Approach            | Time   | Space |
 *    |---------------------|--------|-------|
 *    | Count divisors 1..n | O(n)   | O(1)  |
 *    | Trial division ≤ √n | O(√n)  | O(1)  |
 *    | 6k ± 1              | O(√n)/3| O(1)  |
 * =====================================================================================
 */
public class P052_CheckPrime {

    // =================================================================================
    // * APPROACH 1 — BRUTE: count every divisor from 1 to n
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "By definition, a prime has exactly two divisors. I count how many i in 1..n
    // ?    divide n and check whether the count is 2. O(n) time, O(1) space."
    // * DRY RUN (29): only 1 and 29 divide -> count 2 -> prime
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static boolean isPrimeBrute(int n) {
        int count = 0;
        for (int i = 1; i <= n; i++) {
            if (n % i == 0) count++;
        }
        return count == 2;                          // exactly 1 and n
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: trial division up to sqrt(n)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Any factorisation n = a * b has one factor at most sqrt(n). So I only test
    // ?    divisors from 2 while i*i <= n. The moment one divides n, it's composite and I
    // ?    return false. I use long for i*i to avoid overflow near Integer.MAX_VALUE.
    // ?    O(sqrt n) time, O(1) space."
    //
    // * DRY RUN
    //   n = 29: i=2,3,4,5 (25 <= 29), i=6 -> 36 > 29 stop. No divisor -> prime
    //   n = 49: i=2..6 no ; i=7 -> 49 % 7 == 0 -> composite
    //
    // * COMPLEXITY: Time O(√n), Space O(1).
    // =================================================================================
    static boolean isPrimeSqrt(int n) {
        if (n < 2) return false;                    // 0, 1 (and negatives) aren't prime
        for (int i = 2; (long) i * i <= n; i++) {
            if (n % i == 0) return false;           // found a factor <= sqrt(n)
        }
        return true;
    }

    // =================================================================================
    // * APPROACH 3 — 6k ± 1 optimisation
    // =================================================================================
    // ? INTUITION
    // ?   Every integer is 6k, 6k+1, ..., 6k+5. 6k, 6k+2, 6k+4 are divisible by 2, and
    // ?   6k+3 by 3. So after checking 2 and 3, any prime factor must be 6k-1 or 6k+1.
    // ?   Test i and i+2 for i = 5, 11, 17, ...
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "To speed up the constant factor: after ruling out divisibility by 2 and 3, every
    // ?    remaining candidate factor has the form 6k-1 or 6k+1. So I step i by 6 starting
    // ?    at 5 and test i and i+2. Still O(sqrt n), but about a third of the checks."
    //
    // * DRY RUN (n = 97): not divisible by 2/3 ; i=5: 97%5, 97%7 no ; i=11: 121 > 97 stop -> prime
    // * COMPLEXITY: Time O(√n) with ~1/3 checks, Space O(1).
    // =================================================================================
    static boolean isPrime6k(int n) {
        if (n < 2) return false;
        if (n < 4) return true;                     // 2 and 3
        if (n % 2 == 0 || n % 3 == 0) return false;
        for (long i = 5; i * i <= n; i += 6) {
            if (n % i == 0 || n % (i + 2) == 0) return false;   // 6k-1 and 6k+1
        }
        return true;
    }

    public static void main(String[] args) {
        for (int n : new int[]{1, 2, 29, 49, 97, 100}) {
            System.out.println(n + " -> brute=" + isPrimeBrute(n) + " sqrt=" + isPrimeSqrt(n) + " 6k=" + isPrime6k(n));
        }
    }
}
