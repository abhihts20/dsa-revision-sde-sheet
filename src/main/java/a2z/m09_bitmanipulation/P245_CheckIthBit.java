package a2z.m09_bitmanipulation;

/**
 * =====================================================================================
 * #245 Check if the i-th bit is Set or Not
 * https://takeuforward.org/practice/dsa/check-if-the-i-th-bit-is-set-or-not
 * =====================================================================================
 *
 * PROBLEM
 *   Return true if bit i (0-indexed from the LSB) of n is 1.
 *     n = 10 (1010), i = 1  ->  true
 *
 * -------------------------------------------------------------------------------------
 * BIT BASICS TO SAY IN AN INTERVIEW (used by the whole module)
 * -------------------------------------------------------------------------------------
 *   1 << i          : a mask with only bit i set.
 *   n & (1 << i)    : non-zero iff bit i of n is 1        (check)
 *   n | (1 << i)    : sets bit i                           (set)
 *   n & ~(1 << i)   : clears bit i                         (clear)
 *   n ^ (1 << i)    : flips bit i                          (toggle)
 *   n >> i          : moves bit i to position 0
 *
 * Approaches at a glance:
 *    | Approach                    | Time      | Space |
 *    |-----------------------------|-----------|-------|
 *    | Convert to binary string    | O(log n)  | O(log n) |
 *    | Left-shift mask (1 << i)    | O(1)      | O(1)  |
 *    | Right-shift n (n >> i) & 1  | O(1)      | O(1)  |
 * =====================================================================================
 */
public class P245_CheckIthBit {

    // =================================================================================
    // * APPROACH 1 — BRUTE: build the binary representation
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I can repeatedly divide by 2 to produce bits from least significant upward and
    // ?    look at the i-th one. That's O(log n) and doesn't use bit operators."
    // * DRY RUN (10, i=1): bits from LSB: 0, 1, 0, 1 -> bit 1 = 1 -> true
    // * COMPLEXITY: Time O(log n), Space O(1).
    // =================================================================================
    static boolean isSetDivision(int n, int i) {
        for (int k = 0; k < i; k++) n /= 2;          // drop the lower i bits
        return n % 2 == 1;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: AND with a left-shifted mask
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "1 << i is a number with only bit i set. ANDing it with n keeps bit i of n and
    // ?    zeroes everything else, so the result is non-zero exactly when bit i is set. O(1)."
    //
    // * DRY RUN (n = 10 = 1010, i = 1)
    //   1 << 1 = 0010 ; 1010 & 0010 = 0010 != 0 -> true
    //
    // * COMPLEXITY: Time O(1), Space O(1).
    // =================================================================================
    static boolean isSetLeftShift(int n, int i) {
        return (n & (1 << i)) != 0;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: right-shift n, check the lowest bit
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Alternatively, shifting n right by i moves bit i into position 0, and & 1 isolates
    // ?    it. Equivalent and also O(1)."
    // * DRY RUN: 1010 >> 1 = 0101 ; & 1 = 1 -> true
    // * COMPLEXITY: Time O(1), Space O(1).
    // =================================================================================
    static boolean isSetRightShift(int n, int i) {
        return ((n >> i) & 1) == 1;
    }

    public static void main(String[] args) {
        System.out.println(isSetDivision(10, 1) + " " + isSetLeftShift(10, 1) + " " + isSetRightShift(10, 1)); // true x3
        System.out.println(isSetLeftShift(10, 2));                                                             // false
    }
}
