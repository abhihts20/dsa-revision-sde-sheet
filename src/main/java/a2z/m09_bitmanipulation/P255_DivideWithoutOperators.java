package a2z.m09_bitmanipulation;

/**
 * =====================================================================================
 * #255 Divide two numbers without multiplication and division
 * https://takeuforward.org/practice/dsa/divide-two-numbers-without-multiplication-and-division
 * =====================================================================================
 *
 * PROBLEM
 *   Divide two integers without *, / or %, truncating toward zero, clamping the result
 *   to the 32-bit signed range.
 *     dividend = 7, divisor = -3  ->  -2
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression: "Brute: subtract divisor repeatedly and count, O(quotient), which is up
 *    to 2^31 steps. Optimal: subtract the LARGEST shifted divisor (divisor << k) that
 *    fits, adding 2^k to the quotient each time. Like long division in binary: O(log^2)
 *    or O(32) per bit."
 * 2. Edge cases to call out:
 *    - sign: negative iff exactly one operand is negative.
 *    - overflow: MIN_VALUE / -1 = 2^31 doesn't fit -> clamp to MAX_VALUE.
 *    - use long for absolute values (|MIN_VALUE| doesn't fit in int).
 * 3. Approaches at a glance:
 *    | Approach                  | Time            | Space |
 *    |---------------------------|-----------------|-------|
 *    | Repeated subtraction      | O(quotient)     | O(1)  |
 *    | Doubling (bit shifts)     | O(log^2 n)      | O(1)  |
 * =====================================================================================
 */
public class P255_DivideWithoutOperators {

    // =================================================================================
    // * APPROACH 1 — BRUTE: repeated subtraction
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Division asks how many times the divisor fits into the dividend. Working with
    // ?    absolute values, I subtract the divisor until what's left is smaller, counting
    // ?    the subtractions, then apply the sign. That's O(quotient), which can be about two
    // ?    billion steps."
    // * DRY RUN (7, -3): |7| - 3 = 4 (1), 4 - 3 = 1 (2), 1 < 3 stop -> 2 -> sign negative -> -2
    // * COMPLEXITY: Time O(quotient), Space O(1).
    // =================================================================================
    static int divideBrute(int dividend, int divisor) {
        if (dividend == Integer.MIN_VALUE && divisor == -1) return Integer.MAX_VALUE;
        boolean negative = (dividend < 0) ^ (divisor < 0);
        long n = Math.abs((long) dividend), d = Math.abs((long) divisor);
        long q = 0;
        while (n >= d) {
            n -= d;
            q++;
        }
        return (int) (negative ? -q : q);
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: subtract the largest power-of-two multiple each time
    // =================================================================================
    // ? INTUITION
    // ?   Any quotient is a sum of powers of two. While n >= d, find the largest k with
    // ?   (d << k) <= n, subtract d << k, and add (1 << k) to the quotient. Each round at
    // ?   least halves the remaining value relative to d, so there are at most ~32 rounds
    // ?   of up to ~32 doublings.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Instead of subtracting the divisor once at a time, I subtract the biggest multiple
    // ?    of the form divisor times 2^k that still fits, using left shifts to double. Each
    // ?    time I add 2^k to the answer. Repeating until the remainder is less than the
    // ?    divisor builds the quotient bit by bit, like binary long division. I compute the
    // ?    sign separately with XOR of the signs, work with long absolute values, and
    // ?    special-case MIN_VALUE divided by -1, which overflows."
    //
    // * DRY RUN (dividend = 22, divisor = 3)
    //   n=22: 3<<2 = 12 <= 22, 3<<3 = 24 > 22 -> k=2 ; n = 22-12 = 10 ; q = 4
    //   n=10: 3<<1 = 6 <= 10, 3<<2 = 12 > 10 -> k=1 ; n = 4 ; q = 6
    //   n=4 : 3<<0 = 3 <= 4                -> k=0 ; n = 1 ; q = 7
    //   n=1 < 3 stop -> 7
    //
    // * COMPLEXITY: Time O((log n)^2), Space O(1).
    // =================================================================================
    static int divide(int dividend, int divisor) {
        if (dividend == Integer.MIN_VALUE && divisor == -1) return Integer.MAX_VALUE;  // overflow
        boolean negative = (dividend < 0) ^ (divisor < 0);
        long n = Math.abs((long) dividend), d = Math.abs((long) divisor);
        long q = 0;
        while (n >= d) {
            int k = 0;
            while (n >= (d << (k + 1))) k++;         // largest shift that still fits
            n -= d << k;                             // subtract d * 2^k
            q += 1L << k;                            // add 2^k to the quotient
        }
        q = negative ? -q : q;
        if (q > Integer.MAX_VALUE) return Integer.MAX_VALUE;
        if (q < Integer.MIN_VALUE) return Integer.MIN_VALUE;
        return (int) q;
    }

    public static void main(String[] args) {
        System.out.println(divideBrute(7, -3) + " " + divide(7, -3) + " " + divide(22, 3));          // -2 -2 7
        System.out.println(divide(Integer.MIN_VALUE, -1) + " " + divide(Integer.MIN_VALUE, 1));     // 2147483647 -2147483648
    }
}
