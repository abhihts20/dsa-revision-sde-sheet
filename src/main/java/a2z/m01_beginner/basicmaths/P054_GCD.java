package a2z.m01_beginner.basicmaths;

/**
 * =====================================================================================
 * #54 GCD of Two Numbers
 * https://takeuforward.org/practice/dsa/gcd-of-two-numbers
 * =====================================================================================
 *
 * PROBLEM
 *   Return the greatest common divisor of two positive integers.
 *     Input : 18, 24  ->  Output: 6
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression: "Check every i up to min(a, b): O(min). Check downwards and stop at
 *    the first hit: same worst case but often faster. Euclid's algorithm:
 *    O(log min(a, b))."
 * 2. KEY INSIGHT (Euclid): "gcd(a, b) = gcd(b, a % b). Any common divisor of a and b
 *    also divides a % b, so the set of common divisors doesn't change, but the numbers
 *    shrink fast. When b hits 0, the answer is a."
 * 3. Approaches at a glance:
 *    | Approach            | Time               | Space |
 *    |---------------------|--------------------|-------|
 *    | Upward scan         | O(min(a,b))        | O(1)  |
 *    | Downward scan       | O(min(a,b)) worst  | O(1)  |
 *    | Euclidean algorithm | O(log min(a,b))    | O(1)  |
 * =====================================================================================
 */
public class P054_GCD {

    // =================================================================================
    // * APPROACH 1 — BRUTE: try every i from 1 to min(a, b)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The GCD can't exceed the smaller number, so I test every i from 1 up to
    // ?    min(a, b) and remember the last one that divides both. O(min(a,b)) time."
    // * DRY RUN (18, 24): common divisors 1, 2, 3, 6 -> last = 6
    // * COMPLEXITY: Time O(min(a,b)), Space O(1).
    // =================================================================================
    static int gcdBrute(int a, int b) {
        int g = 1;
        for (int i = 1; i <= Math.min(a, b); i++) {
            if (a % i == 0 && b % i == 0) g = i;    // later i's are larger
        }
        return g;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: scan downward, return the first common divisor
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "If I scan from min(a, b) downwards, the first common divisor I find is the
    // ?    greatest, so I can return immediately. Same worst case (e.g. coprime numbers
    // ?    go all the way to 1), but often much faster."
    // * DRY RUN (18, 24): 18 no, 17..7 no, 6 yes -> 6
    // * COMPLEXITY: Time O(min(a,b)) worst, Space O(1).
    // =================================================================================
    static int gcdDownward(int a, int b) {
        for (int i = Math.min(a, b); i >= 1; i--) {
            if (a % i == 0 && b % i == 0) return i; // first hit is the greatest
        }
        return 1;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: Euclidean algorithm
    // =================================================================================
    // ? INTUITION
    // ?   If d divides a and b, it divides a - b, and hence a - k*b = a % b. Conversely,
    // ?   anything dividing b and a % b divides a. So gcd(a, b) = gcd(b, a % b).
    // ?   Repeat until the second number is 0; gcd(a, 0) = a.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Euclid's algorithm says gcd(a, b) = gcd(b, a mod b), because a and b have exactly
    // ?    the same common divisors as b and a mod b. I repeat: compute the remainder,
    // ?    shift (a, b) to (b, remainder), until b is zero, and then a is the GCD. The
    // ?    remainder at least halves every two steps, so it's O(log min(a, b)). The worst
    // ?    case is consecutive Fibonacci numbers."
    //
    // * DRY RUN (a = 18, b = 24)
    //   a  | b  | a % b
    //   18 | 24 | 18      -> (24, 18)
    //   24 | 18 |  6      -> (18, 6)
    //   18 |  6 |  0      -> (6, 0)
    //    6 |  0 -> stop, gcd = 6
    //
    // * COMPLEXITY: Time O(log min(a,b)), Space O(1).
    // =================================================================================
    static int gcdEuclid(int a, int b) {
        while (b != 0) {
            int r = a % b;                          // remainder
            a = b;                                  // (a, b) -> (b, a % b)
            b = r;
        }
        return a;
    }

    public static void main(String[] args) {
        System.out.println("Brute   : " + gcdBrute(18, 24));    // 6
        System.out.println("Downward: " + gcdDownward(18, 24)); // 6
        System.out.println("Euclid  : " + gcdEuclid(18, 24));   // 6
    }
}
