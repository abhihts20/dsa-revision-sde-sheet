package a2z.m01_beginner.basicmaths;

/**
 * =====================================================================================
 * #51 Check for Perfect Number
 * https://takeuforward.org/practice/dsa/check-for-perfect-number
 * =====================================================================================
 *
 * PROBLEM
 *   n is perfect if the sum of its PROPER divisors (all divisors except n) equals n.
 *     28 -> 1 + 2 + 4 + 7 + 14 = 28 -> true
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying: "n = 1?" (Its only proper divisor sum is 0 -> false.)
 * 2. Progression: "Check every number below n: O(n). Only up to n/2: still O(n) but
 *    half. Divisor pairs up to sqrt(n): O(sqrt n)."
 * 3. KEY INSIGHT (used in MANY maths problems):
 *    "Divisors come in PAIRS (i, n/i). One of each pair is <= sqrt(n), so looping to
 *     sqrt(n) finds all of them."
 * 4. Approaches at a glance:
 *    | Approach            | Time      | Space |
 *    |---------------------|-----------|-------|
 *    | i in [1, n-1]       | O(n)      | O(1)  |
 *    | i in [1, n/2]       | O(n/2)    | O(1)  |
 *    | divisor pairs ≤ √n  | O(√n)     | O(1)  |
 * =====================================================================================
 */
public class P051_PerfectNumber {

    // =================================================================================
    // * APPROACH 1 — BRUTE: try every i from 1 to n-1
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I loop i from 1 to n-1, add i whenever it divides n, and compare the sum with n.
    // ?    O(n) time, O(1) space."
    // * DRY RUN (28): divisors 1,2,4,7,14 -> sum 28 -> true
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static boolean isPerfectBrute(int n) {
        if (n <= 1) return false;
        long sum = 0;
        for (int i = 1; i < n; i++) {
            if (n % i == 0) sum += i;               // i is a proper divisor
        }
        return sum == n;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: only up to n/2
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "A proper divisor can't be larger than n/2, since the next one up would be n
    // ?    itself. So I can stop at n/2. Still linear, just half the work."
    //
    // * DRY RUN (n = 28, so the loop runs i = 1 .. 14)
    //    i | 28 % i | divisor ? | sum after
    //    1 |   0    | yes       |    1
    //    2 |   0    | yes       |    3
    //    3 |   1    | no        |    3
    //    4 |   0    | yes       |    7
    //    5 |   3    | no        |    7
    //    6 |   4    | no        |    7
    //    7 |   0    | yes       |   14
    //   8..13 | nonzero | no    |   14
    //   14 |   0    | yes       |   28
    //   sum == 28 -> true. Stopping at n/2 is safe because no number above n/2 can
    //   divide n except n itself, which a proper divisor sum must exclude anyway.
    //
    // * COMPLEXITY: Time O(n/2) = O(n), Space O(1).
    // =================================================================================
    static boolean isPerfectHalf(int n) {
        if (n <= 1) return false;
        long sum = 0;
        for (int i = 1; i <= n / 2; i++) {
            if (n % i == 0) sum += i;
        }
        return sum == n;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: divisor pairs up to sqrt(n)
    // =================================================================================
    // ? INTUITION
    // ?   If i divides n, so does n/i. For i <= sqrt(n) the partner n/i >= sqrt(n).
    // ?   Sum both members of each pair. Careful:
    // ?     - When i == n/i (perfect square), add it once.
    // ?     - Exclude n itself, which is the partner of 1. Start sum at 1 and loop from 2.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Divisors come in pairs: if i divides n then n/i does too, and one of them is
    // ?    at most sqrt(n). So I loop i from 2 while i*i <= n. When i divides n, I add both
    // ?    i and n/i, unless they're equal, in which case I add it once. I start the sum at
    // ?    1 to include the divisor 1 but not its partner n, since n isn't a proper
    // ?    divisor. That's O(sqrt n) time and O(1) space."
    //
    // * DRY RUN (n = 28, sqrt ≈ 5.29)
    //   start sum = 1
    //   i | 28 % i | pair      | sum
    //   2 |   0    | 2, 14     | 17
    //   3 |   1    | -         | 17
    //   4 |   0    | 4, 7      | 28
    //   5 |   3    | -         | 28
    //   i=6: 36 > 28 stop -> sum 28 == 28 -> true
    //
    // * COMPLEXITY: Time O(√n), Space O(1).
    // =================================================================================
    static boolean isPerfectSqrt(int n) {
        if (n <= 1) return false;
        long sum = 1;                               // 1 is always a proper divisor for n > 1
        for (int i = 2; (long) i * i <= n; i++) {   // long avoids i*i overflow
            if (n % i == 0) {
                sum += i;                           // the small divisor
                if (i != n / i) sum += n / i;       // its partner (skip duplicate for squares)
            }
        }
        return sum == n;
    }

    public static void main(String[] args) {
        for (int n : new int[]{6, 28, 496, 12, 1}) {
            System.out.println(n + " -> brute=" + isPerfectBrute(n) + " half=" + isPerfectHalf(n) + " sqrt=" + isPerfectSqrt(n));
        }
    }
}
