package a2z.m07_recursion.implementation;

/**
 * =====================================================================================
 * #171 Pow(x, n)
 * https://takeuforward.org/practice/dsa/pow(x%2Cn)
 * =====================================================================================
 *
 * PROBLEM
 *   Return x^n for a double x and an int n (n may be negative). Aim for O(log n).
 *     Input : x = 3.0, n = -2  ->  Output: 0.111111   (1 / 9)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying / edge cases (mention all of them):
 *    - n negative -> x^n = 1 / x^(-n).
 *    - n = Integer.MIN_VALUE -> -n overflows int, so convert to long first.
 *    - x = 0 with negative n -> infinity (usually excluded by constraints).
 *
 * 2. Progression: "Multiply x n times: O(n), too slow for n ~ 2^31. Binary
 *    exponentiation: x^n = (x^2)^(n/2) for even n and x * x^(n-1) for odd n,
 *    O(log n)."
 *
 * 3. KEY INSIGHT: "Squaring halves the exponent. Write n in binary: x^13 = x^8 * x^4 * x^1
 *    (13 = 1101b). Each step either uses the current power (bit is 1) or not, then squares."
 *
 * 4. Approaches at a glance:
 *    | Approach                        | Time     | Space     |
 *    |---------------------------------|----------|-----------|
 *    | Repeated multiplication         | O(n)     | O(1)      |
 *    | Fast power (recursive)          | O(log n) | O(log n)  |
 *    | Fast power (iterative, binary)  | O(log n) | O(1)      |
 * =====================================================================================
 */
public class P171_PowXN {

    // =================================================================================
    // * APPROACH 1 — BRUTE: multiply |n| times
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Multiply x by itself |n| times, then invert if n is negative. O(n), which is
    // ?    about 2 billion steps for the largest n, so too slow."
    // * COMPLEXITY: Time O(|n|), Space O(1).
    // =================================================================================
    static double powBrute(double x, int n) {
        long e = Math.abs((long) n);                 // long: |MIN_VALUE| doesn't fit in int
        double ans = 1;
        for (long i = 0; i < e; i++) ans *= x;
        return n < 0 ? 1 / ans : ans;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL (recursive): divide the exponent by 2 each call
    // =================================================================================
    // ? INTUITION
    // ?   x^n = (x^(n/2))^2           if n is even
    // ?   x^n = x * x^(n-1)           if n is odd
    // ?   Compute half = pow(x, n/2) ONCE and square it. Calling it twice would make the
    // ?   recursion O(n) again.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Recursively: if n is 0, return 1. Otherwise compute half = pow(x, n / 2) once.
    // ?    If n is even, the answer is half * half; if odd, half * half * x. The exponent
    // ?    halves each call, so there are log n calls. Negative n is handled by computing
    // ?    with |n| as a long and inverting at the end."
    //
    // * DRY RUN (x = 3, n = 5)
    //   p(5) -> half = p(2)
    //           p(2) -> half = p(1)
    //                   p(1) -> half = p(0) = 1 -> odd -> 1*1*3 = 3
    //           p(2) even -> 3*3 = 9
    //   p(5) odd -> 9*9*3 = 243
    //
    // * COMPLEXITY: Time O(log n), Space O(log n) recursion.
    // =================================================================================
    static double powRecursive(double x, int n) {
        long e = n;
        if (e < 0) {
            x = 1 / x;                               // x^-e = (1/x)^e
            e = -e;
        }
        return fastPow(x, e);
    }

    private static double fastPow(double x, long e) {
        if (e == 0) return 1;                        // base case
        double half = fastPow(x, e / 2);             // computed ONCE
        return (e % 2 == 0) ? half * half : half * half * x;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL (iterative): binary exponentiation
    // =================================================================================
    // ? INTUITION
    // ?   Process the bits of e from least significant: if the bit is 1, multiply the
    // ?   answer by the current base; square the base each step; shift e right.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Iteratively, I keep ans = 1 and base = x. While e > 0: if e is odd, I multiply
    // ?    ans by base; then I square base and halve e. This multiplies together exactly the
    // ?    powers x^(2^k) for the set bits of e. O(log n) time and O(1) space."
    //
    // * DRY RUN (x = 3, n = 5 = 101b)
    //   e | e odd? | ans        | base after squaring
    //   5 | yes    | 1*3 = 3    | 9
    //   2 | no     | 3          | 81
    //   1 | yes    | 3*81 = 243 | 6561
    //   0 -> stop -> 243
    //
    // * COMPLEXITY: Time O(log n), Space O(1).
    // =================================================================================
    static double pow(double x, int n) {
        long e = n;
        if (e < 0) {
            x = 1 / x;
            e = -e;
        }
        double ans = 1, base = x;
        while (e > 0) {
            if ((e & 1) == 1) ans *= base;           // this bit contributes base = x^(2^k)
            base *= base;                            // next power of two
            e >>= 1;
        }
        return ans;
    }

    public static void main(String[] args) {
        System.out.printf("Brute    : %.6f%n", powBrute(3.0, -2));        // 0.111111
        System.out.printf("Recursive: %.6f%n", powRecursive(3.0, -2));    // 0.111111
        System.out.printf("Iterative: %.6f %.1f %.6f%n", pow(3.0, -2), pow(3.0, 5), pow(1.0, Integer.MIN_VALUE)); // 0.111111 243.0 1.000000
    }
}
