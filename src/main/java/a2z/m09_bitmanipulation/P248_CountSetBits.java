package a2z.m09_bitmanipulation;

/**
 * =====================================================================================
 * #248 Count the Number of Set Bits
 * https://takeuforward.org/practice/dsa/count-the-number-of-set-bits
 * =====================================================================================
 *
 * PROBLEM
 *   Return how many 1 bits n has.   13 = 1101 -> 3
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression: "Check every bit: O(number of bits). Brian Kernighan's trick: each
 *    n &= n - 1 clears the lowest set bit, so the loop runs once per SET bit, which is
 *    O(popcount) and faster for sparse numbers."
 * 2. Use >>> (unsigned shift) for negatives in the bit-by-bit approach, otherwise the sign
 *    bit keeps shifting in and the loop never ends.
 * 3. Approaches at a glance:
 *    | Approach                  | Time            | Space |
 *    |---------------------------|-----------------|-------|
 *    | Check each bit (n & 1)    | O(log n) / O(32)| O(1)  |
 *    | Brian Kernighan n&(n-1)   | O(#set bits)    | O(1)  |
 *    | Integer.bitCount          | O(1) hardware   | O(1)  |
 * =====================================================================================
 */
public class P248_CountSetBits {

    // =================================================================================
    // * APPROACH 1 — Check every bit
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I look at the lowest bit with n & 1, add it to the count, then shift n right by
    // ?    one with the unsigned shift, until n becomes 0. O(number of bits)."
    // * DRY RUN (1101): +1 -> 110 ; +0 -> 11 ; +1 -> 1 ; +1 -> 0  => 3
    // * COMPLEXITY: Time O(32), Space O(1).
    // =================================================================================
    static int countBitByBit(int n) {
        int cnt = 0;
        while (n != 0) {
            cnt += n & 1;                            // add the lowest bit
            n >>>= 1;                                // unsigned shift (safe for negatives)
        }
        return cnt;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: Brian Kernighan's algorithm
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "n - 1 flips the lowest set bit to 0 and all bits below it to 1, so n & (n - 1)
    // ?    deletes exactly the lowest set bit. I repeat until n is 0 and count the
    // ?    iterations; that's the number of set bits. The loop runs only as many times as
    // ?    there are ones."
    //
    // * DRY RUN (n = 13 = 1101)
    //   1101 & 1100 = 1100  (cnt 1)
    //   1100 & 1011 = 1000  (cnt 2)
    //   1000 & 0111 = 0000  (cnt 3)  -> 3
    //
    // * COMPLEXITY: Time O(#set bits), Space O(1).
    // =================================================================================
    static int countKernighan(int n) {
        int cnt = 0;
        while (n != 0) {
            n &= (n - 1);                            // clear the lowest set bit
            cnt++;
        }
        return cnt;
    }

    public static void main(String[] args) {
        System.out.println(countBitByBit(13) + " " + countKernighan(13) + " " + Integer.bitCount(13)); // 3 3 3
        System.out.println(countKernighan(-1));                                                        // 32
    }
}
