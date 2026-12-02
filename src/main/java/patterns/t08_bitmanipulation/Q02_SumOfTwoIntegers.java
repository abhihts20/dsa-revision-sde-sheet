package patterns.t08_bitmanipulation;

/**
 * =====================================================================================
 * Q02 Sum of Two Integers (without + or -)  PATTERN: bit-by-bit construction (XOR + carry)
 * (LeetCode 371)
 * =====================================================================================
 *
 * PROBLEM
 *     a = 2, b = 3 -> 5      a = -2, b = 3 -> 1
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * Binary addition per bit: the sum bit = a XOR b (ignoring the carry); the carry bit =
 * a AND b, which moves one position left. Repeat with (sum, carry << 1) until the carry is
 * 0. Two's complement makes negatives work automatically: Java ints wrap at 32 bits, so
 * the loop ends in at most 32 iterations.
 *
 * | Approach                             | Time  | Space |
 * |--------------------------------------|-------|-------|
 * | Ripple-carry simulation bit by bit   | O(32) | O(1)  |
 * | Optimal: XOR/AND carry loop          | O(32) | O(1)  |
 * =====================================================================================
 */
public class Q02_SumOfTwoIntegers {

    // =================================================================================
    // * APPROACH 1 — Ripple-carry adder, one bit at a time (closest to hardware)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "For each bit i: x = bit of a, y = bit of b, c = carry ;
    // ?   sum bit = x ^ y ^ c ; new carry = (x & y) | (c & (x ^ y))."
    // =================================================================================
    static int ripple(int a, int b) {
        int res = 0, carry = 0;
        for (int i = 0; i < 32; i++) {
            int x = (a >>> i) & 1, y = (b >>> i) & 1;
            res |= (x ^ y ^ carry) << i;
            carry = (x & y) | (carry & (x ^ y));
        }
        return res;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: whole-word XOR + carry
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "a ^ b adds every bit position at once, ignoring carries. (a & b) << 1 is exactly
    // ?    the carries. Their sum is the answer, so repeat with a = a ^ b, b = carry until no
    // ?    carry remains. Each round the carry chain moves left, so at most 32 rounds."
    //
    // * DRY RUN (2 + 3): a=010, b=011 -> xor 001, carry 100 -> xor 101, carry 000 -> 5
    // * COMPLEXITY: Time O(32), Space O(1).
    // =================================================================================
    static int optimal(int a, int b) {
        while (b != 0) {
            int carry = (a & b) << 1;
            a = a ^ b;                                // sum without carries
            b = carry;
        }
        return a;
    }

    public static void main(String[] args) {
        System.out.println(ripple(2, 3) + " " + optimal(2, 3));       // 5 5
        System.out.println(ripple(-2, 3) + " " + optimal(-2, 3));     // 1 1
        System.out.println(ripple(-7, -8) + " " + optimal(-7, -8));   // -15 -15
    }
}
