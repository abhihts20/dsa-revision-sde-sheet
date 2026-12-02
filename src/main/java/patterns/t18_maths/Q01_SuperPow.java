package patterns.t18_maths;

import java.math.BigInteger;

/**
 * =====================================================================================
 * Q01 Super Pow                             PATTERN: modular exponentiation with a huge exponent
 * (LeetCode 372)
 * =====================================================================================
 *
 * PROBLEM
 *   a^b mod 1337, where b is given as an array of decimal digits (possibly huge).
 *     a = 2, b = [1,0] -> 1024      a = 2147483647, b = [2,0,0] -> 1198
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * The exponent doesn't fit in any integer, so process its digits like Horner's rule:
 *   a^(10*x + d) = (a^x)^10 * a^d
 * Scanning the digits left to right: res = powMod(res, 10) * powMod(a, d) (all mod 1337).
 *
 * | Approach                                      | Time               | Space |
 * |-----------------------------------------------|--------------------|-------|
 * | Brute: BigInteger exponent + modPow           | O(len * log) big-int | O(len) |
 * | Optimal: digit-by-digit fast exponentiation   | O(len * log 10)    | O(1)  |
 * =====================================================================================
 */
public class Q01_SuperPow {

    static final int MOD = 1337;

    // * APPROACH 1 — library big integers (fine to mention, not what's being tested)
    static int brute(int a, int[] b) {
        StringBuilder sb = new StringBuilder();
        for (int d : b) sb.append(d);
        return BigInteger.valueOf(a).modPow(new BigInteger(sb.toString()), BigInteger.valueOf(MOD)).intValue();
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: Horner over the exponent digits
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "If I've computed r = a^x for the prefix x of b's digits, appending digit d gives
    // ?    a^(10x + d) = r^10 * a^d. Both pieces are small exponents, so binary exponentiation
    // ?    mod 1337 works. One step per digit: O(len)."
    // * DRY RUN (a=2, b=[1,0]): r = 1 -> r = 1^10 * 2^1 = 2 -> r = 2^10 * 2^0 = 1024
    // * COMPLEXITY: Time O(len), Space O(1).
    // =================================================================================
    static int optimal(int a, int[] b) {
        long r = 1;
        for (int d : b) r = PatternGuide.powMod(r, 10, MOD) * PatternGuide.powMod(a, d, MOD) % MOD;
        return (int) r;
    }

    public static void main(String[] args) {
        System.out.println(brute(2, new int[]{1, 0}) + " " + optimal(2, new int[]{1, 0}));                          // 1024 1024
        System.out.println(brute(2147483647, new int[]{2, 0, 0}) + " " + optimal(2147483647, new int[]{2, 0, 0}));   // 1198 1198
    }
}
