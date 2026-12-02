package patterns.t08_bitmanipulation;

/**
 * =====================================================================================
 * Q04 Reverse Bits                          PATTERN: bit-by-bit construction / mask swaps
 * (LeetCode 190)
 * =====================================================================================
 *
 * PROBLEM
 *   Reverse the 32 bits of an (unsigned) int.
 *     00000010100101000001111010011100 (43261596)
 *  -> 00111001011110000010100101000000 (964176192)
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * Build the result one bit at a time: shift the result left, append the input's lowest
 * bit, shift the input right (logical >>>). Or divide and conquer: swap halves, then
 * quarters, ..., then adjacent bits, using masks: 5 operations, no loop.
 *
 * | Approach                         | Time  | Space |
 * |----------------------------------|-------|-------|
 * | String reversal (brute)          | O(32) | O(32) |
 * | Bit-by-bit loop                  | O(32) | O(1)  |
 * | Divide & conquer masks           | O(log 32) = 5 ops | O(1) |
 * =====================================================================================
 */
public class Q04_ReverseBits {

    // =================================================================================
    // * APPROACH 1 — BRUTE: via a padded binary string
    // =================================================================================
    static int brute(int n) {
        String s = String.format("%32s", Integer.toBinaryString(n)).replace(' ', '0');
        return (int) Long.parseLong(new StringBuilder(s).reverse().toString(), 2);
    }

    // =================================================================================
    // * APPROACH 2 — Bit-by-bit
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "32 times: res = (res << 1) | (n & 1) ; n >>>= 1. The
    // ?   logical shift avoids sign extension for negative inputs."
    // =================================================================================
    static int loop(int n) {
        int res = 0;
        for (int i = 0; i < 32; i++) {
            res = (res << 1) | (n & 1);               // append the lowest bit of n
            n >>>= 1;
        }
        return res;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: divide and conquer with masks
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Reversing 32 bits = swap the 16-bit halves, then within each half swap the bytes,
    // ?    then the nibbles, then the pairs, then single bits. Each level is one
    // ?    mask-shift-or. 5 steps, no branches. Useful when it's called many times."
    // =================================================================================
    static int masks(int n) {
        n = (n >>> 16) | (n << 16);
        n = ((n & 0xff00ff00) >>> 8) | ((n & 0x00ff00ff) << 8);
        n = ((n & 0xf0f0f0f0) >>> 4) | ((n & 0x0f0f0f0f) << 4);
        n = ((n & 0xcccccccc) >>> 2) | ((n & 0x33333333) << 2);
        n = ((n & 0xaaaaaaaa) >>> 1) | ((n & 0x55555555) << 1);
        return n;
    }

    public static void main(String[] args) {
        int n = 43261596;
        System.out.println(brute(n) + " " + loop(n) + " " + masks(n) + " " + Integer.reverse(n));   // 964176192 x4
        System.out.println(loop(-3) + " " + masks(-3));   // -1073741825 x2
    }
}
