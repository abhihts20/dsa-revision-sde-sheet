package a2z.m09_bitmanipulation;

/**
 * =====================================================================================
 * #251 Minimum Bit Flips to Convert Number
 * https://takeuforward.org/practice/dsa/minimum-bit-flips-to-convert-number
 * =====================================================================================
 *
 * PROBLEM
 *   Minimum number of bit flips to turn start into goal.
 *     start = 3 (011), goal = 4 (100)  ->  3
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * KEY INSIGHT: "A bit must be flipped exactly where start and goal DIFFER. XOR marks
 * exactly those positions with 1, so the answer = popcount(start ^ goal)." (This is the
 * Hamming distance.)
 * Approaches: compare bit by bit (O(32)) vs XOR + Kernighan count (O(#differing bits)).
 * =====================================================================================
 */
public class P251_MinBitFlips {

    // =================================================================================
    // * APPROACH 1 — Compare each bit position
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For each of the 32 bit positions, I extract the bit from both numbers and count
    // ?    the positions where they differ. O(32)."
    // * COMPLEXITY: Time O(32), Space O(1).
    // =================================================================================
    static int flipsBitByBit(int start, int goal) {
        int cnt = 0;
        for (int i = 0; i < 32; i++) {
            if (((start >> i) & 1) != ((goal >> i) & 1)) cnt++;
        }
        return cnt;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: popcount of XOR
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "XOR gives 1 exactly where the bits differ, so the number of flips is the number of
    // ?    set bits in start ^ goal. I count them with Brian Kernighan's trick, which loops
    // ?    only over the differing bits."
    //
    // * DRY RUN: 011 ^ 100 = 111 -> 3 set bits -> 3 flips
    // * COMPLEXITY: Time O(#differing bits), Space O(1).
    // =================================================================================
    static int minBitFlips(int start, int goal) {
        int x = start ^ goal;                        // 1s mark the differing positions
        int cnt = 0;
        while (x != 0) {
            x &= x - 1;                              // drop the lowest differing bit
            cnt++;
        }
        return cnt;
    }

    public static void main(String[] args) {
        System.out.println(flipsBitByBit(3, 4) + " " + minBitFlips(3, 4) + " " + minBitFlips(10, 7)); // 3 3 3
    }
}
