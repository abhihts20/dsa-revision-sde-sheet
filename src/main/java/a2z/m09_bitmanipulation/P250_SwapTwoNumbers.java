package a2z.m09_bitmanipulation;

import java.util.Arrays;

/**
 * =====================================================================================
 * #250 Swap Two Numbers
 * https://takeuforward.org/practice/dsa/swap-two-numbers
 * =====================================================================================
 *
 * PROBLEM
 *   Swap two integers without a temporary variable.   a = 3, b = 9 -> a = 9, b = 3
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Approaches: temp variable (baseline), arithmetic (a = a + b; b = a - b; a = a - b),
 *    and XOR (a ^= b; b ^= a; a ^= b).
 * 2. Caveats to mention: arithmetic can overflow (Java ints wrap, so it still works by
 *    modular arithmetic, but in C it's undefined for signed ints); XOR fails if a and b
 *    are the SAME memory location (it zeroes it). In practice the temp variable is
 *    clearest.
 * 3. Java detail: primitives are passed by value, so the swap is demonstrated on an
 *    array of two elements.
 * =====================================================================================
 */
public class P250_SwapTwoNumbers {

    // =================================================================================
    // * APPROACH 1 — Temporary variable (baseline)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Save a in temp, copy b into a, put temp into b."
    // * COMPLEXITY: Time O(1), Space O(1).
    // =================================================================================
    static void swapTemp(int[] p) {
        int t = p[0];
        p[0] = p[1];
        p[1] = t;
    }

    // =================================================================================
    // * APPROACH 2 — Arithmetic
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "a = a + b stores the sum; b = a - b recovers the old a; a = a - b recovers the old
    // ?    b. In Java, int overflow wraps consistently, so it still works, but it's a
    // ?    language-specific detail."
    // * DRY RUN (3, 9): a = 12 ; b = 12 - 9 = 3 ; a = 12 - 3 = 9
    // * COMPLEXITY: Time O(1), Space O(1).
    // =================================================================================
    static void swapArithmetic(int[] p) {
        p[0] = p[0] + p[1];
        p[1] = p[0] - p[1];
        p[0] = p[0] - p[1];
    }

    // =================================================================================
    // * APPROACH 3 — XOR swap
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Using x ^ x = 0 and x ^ 0 = x: a = a ^ b; b = a ^ b, which is (a^b)^b = a;
    // ?    a = a ^ b, which is (a^b)^a = b. No overflow possible. It breaks only if both
    // ?    variables are the same storage location."
    // * DRY RUN (3 = 0011, 9 = 1001)
    //   a = 0011 ^ 1001 = 1010 ; b = 1010 ^ 1001 = 0011 (3) ; a = 1010 ^ 0011 = 1001 (9)
    // * COMPLEXITY: Time O(1), Space O(1).
    // =================================================================================
    static void swapXor(int[] p) {
        p[0] ^= p[1];
        p[1] ^= p[0];
        p[0] ^= p[1];
    }

    public static void main(String[] args) {
        int[] a = {3, 9}, b = {3, 9}, c = {3, 9};
        swapTemp(a);
        swapArithmetic(b);
        swapXor(c);
        System.out.println(Arrays.toString(a) + " " + Arrays.toString(b) + " " + Arrays.toString(c)); // [9, 3] x3
    }
}
