package a2z.m01_beginner.basicmaths;

import java.math.BigInteger;

/**
 * =====================================================================================
 * #49 Factorial of a given number
 * https://takeuforward.org/practice/dsa/factorial-of-a-given-number-i
 * =====================================================================================
 *
 * PROBLEM
 *   Return n! = 1 * 2 * ... * n, with 0! = 1.
 *     Input : 5  ->  Output: 120
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying: "Range of n?" int overflows after 12!, long after 20!. Beyond that,
 *    use BigInteger or compute modulo a prime (very common in competitive problems).
 * 2. Progression: "Recursion follows the definition but uses O(n) stack. The iterative
 *    product is O(n) time and O(1) space. BigInteger handles the 'n = 100' follow-up."
 * 3. Approaches at a glance:
 *    | Approach     | Time | Space      | Max n with exact answer |
 *    |--------------|------|------------|-------------------------|
 *    | Recursive    | O(n) | O(n) stack | 20 (long)               |
 *    | Iterative    | O(n) | O(1)       | 20 (long)               |
 *    | BigInteger   | O(n * cost of big multiply) | O(digits) | unlimited |
 * =====================================================================================
 */
public class P049_Factorial {

    // =================================================================================
    // * APPROACH 1 — Recursion: n! = n * (n-1)!
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Factorial is defined recursively: n! = n * (n-1)!, with 0! = 1! = 1 as the base
    // ?    case. That maps directly to a recursive function. It's O(n) time, but each call
    // ?    sits on the stack, so O(n) space and a stack overflow risk for huge n."
    //
    // * DRY RUN (5): f(5)=5*f(4)=5*4*f(3)=...=5*4*3*2*f(1)=120
    // * COMPLEXITY: Time O(n), Space O(n) stack.
    // =================================================================================
    static long factorialRecursive(int n) {
        if (n <= 1) return 1;                       // base case: 0! = 1! = 1
        return n * factorialRecursive(n - 1);       // trust recursion for (n-1)!
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: iterative product
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Iteratively, I keep result = 1 and multiply by 2, 3, up to n. After multiplying
    // ?    by i, result equals i!. O(n) time, O(1) space. A long is exact up to 20!."
    //
    // * DRY RUN (5)
    //   i | result
    //   2 | 2
    //   3 | 6
    //   4 | 24
    //   5 | 120
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static long factorialIterative(int n) {
        long result = 1;                            // 0! = 1
        for (int i = 2; i <= n; i++) {
            result *= i;                            // (i-1)! * i = i!
        }
        return result;
    }

    // =================================================================================
    // * APPROACH 3 — BigInteger (follow-up: "what if n = 100?")
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "If n is large, the result doesn't fit in any primitive type; 100! has 158
    // ?    digits. In Java I'd use BigInteger with the same loop. If the problem asks for
    // ?    the answer modulo 1e9+7, I'd take result = result * i % MOD each step instead."
    //
    // * DRY RUN (n = 5)
    //    i | r before | r = r * i | r after
    //    2 |    1     |   1 * 2   |    2
    //    3 |    2     |   2 * 3   |    6
    //    4 |    6     |   6 * 4   |   24
    //    5 |   24     |  24 * 5   |  120
    //   -> 120, the same answer the long version gives. The difference only shows at
    //   n = 21, where 21! = 51090942171709440000 passes Long.MAX_VALUE (about 9.2e18)
    //   and the long version wraps, while BigInteger keeps growing: 100! is 158 digits.
    //
    // * COMPLEXITY: Time O(n * cost of multiplying big numbers), Space O(number of digits).
    // =================================================================================
    static BigInteger factorialBig(int n) {
        BigInteger r = BigInteger.ONE;
        for (int i = 2; i <= n; i++) r = r.multiply(BigInteger.valueOf(i));
        return r;
    }

    public static void main(String[] args) {
        System.out.println("Recursive : " + factorialRecursive(5));  // 120
        System.out.println("Iterative : " + factorialIterative(5));  // 120
        System.out.println("BigInteger: 25! = " + factorialBig(25));
    }
}
