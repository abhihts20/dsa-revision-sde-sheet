package a2z.m09_bitmanipulation;

/**
 * =====================================================================================
 * #246 Check if a Number is Odd or Not
 * https://takeuforward.org/practice/dsa/check-if-a-number-is-odd-or-not
 * =====================================================================================
 *
 * PROBLEM
 *   Return true if non-negative n is odd (use n & 1).   14 -> false
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * KEY INSIGHT: "In binary, every bit except bit 0 represents an EVEN power of two
 * (2, 4, 8, ...). So parity is decided solely by bit 0: n & 1 == 1 means odd."
 * Approaches: n % 2 (arithmetic) vs n & 1 (bitwise). Both O(1); the bitwise version
 * also works for negative numbers in two's complement, while n % 2 == 1 fails for
 * negatives in Java (-3 % 2 == -1).
 * =====================================================================================
 */
public class P246_CheckOdd {

    // =================================================================================
    // * APPROACH 1 — Modulo
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The arithmetic way is n % 2 != 0. I compare with != 0 because Java's remainder of
    // ?    a negative odd number is -1."
    // * COMPLEXITY: Time O(1), Space O(1).
    // =================================================================================
    static boolean isOddModulo(int n) {
        return n % 2 != 0;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: lowest bit
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Only the least significant bit contributes an odd amount (2^0 = 1), so n is odd
    // ?    exactly when n & 1 is 1. A single AND instruction."
    // * DRY RUN: 14 = 1110 -> & 1 = 0 -> even ; 7 = 0111 -> & 1 = 1 -> odd
    // * COMPLEXITY: Time O(1), Space O(1).
    // =================================================================================
    static boolean isOdd(int n) {
        return (n & 1) == 1;
    }

    public static void main(String[] args) {
        System.out.println(isOddModulo(14) + " " + isOdd(14) + " " + isOdd(7) + " " + isOdd(-3)); // false false true true
    }
}
