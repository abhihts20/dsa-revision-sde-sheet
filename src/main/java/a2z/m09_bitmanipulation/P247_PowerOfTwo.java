package a2z.m09_bitmanipulation;

/**
 * =====================================================================================
 * #247 Check if a Number is Power of 2 or Not
 * https://takeuforward.org/practice/dsa/check-if-a-number-is-power-of-2-or-not
 * =====================================================================================
 *
 * PROBLEM
 *   Return true if n is a power of two, without loops/recursion.   64 -> true
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression: "Keep dividing by 2 while even: O(log n). Count set bits == 1:
 *    O(log n). n & (n - 1) == 0: O(1)."
 * 2. KEY INSIGHT: "A power of two has exactly ONE set bit (1000...0). Subtracting 1 flips
 *    that bit to 0 and all lower bits to 1 (0111...1). ANDing gives 0. Any number with 2+
 *    set bits keeps its higher set bits after n - 1, so the AND is non-zero."
 *    Must also check n > 0 (0 & -1 == 0 would wrongly pass).
 * 3. Approaches at a glance:
 *    | Approach              | Time     | Space |
 *    |-----------------------|----------|-------|
 *    | Divide by 2 loop      | O(log n) | O(1)  |
 *    | Popcount == 1         | O(log n) | O(1)  |
 *    | n & (n-1) == 0        | O(1)     | O(1)  |
 * =====================================================================================
 */
public class P247_PowerOfTwo {

    // =================================================================================
    // * APPROACH 1 — BRUTE: divide by 2 while even
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "If n is positive, I keep dividing by 2 while it's even. A power of two ends at
    // ?    exactly 1. O(log n)."
    // * DRY RUN (64): 64,32,16,8,4,2,1 -> true ; (12): 12,6,3 -> 3 != 1 -> false
    // * COMPLEXITY: Time O(log n), Space O(1).
    // =================================================================================
    static boolean isPowerLoop(int n) {
        if (n <= 0) return false;
        while (n % 2 == 0) n /= 2;
        return n == 1;
    }

    // =================================================================================
    // * APPROACH 2 — Count set bits
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Powers of two have exactly one set bit, so I count the set bits and check that
    // ?    the count is 1. Integer.bitCount does this in O(1) on modern CPUs."
    // * COMPLEXITY: Time O(1) with hardware popcount (O(log n) manually), Space O(1).
    // =================================================================================
    static boolean isPowerPopcount(int n) {
        return n > 0 && Integer.bitCount(n) == 1;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: n & (n - 1) == 0
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "n & (n - 1) removes the lowest set bit of n. A power of two has only one set bit,
    // ?    so the result is zero; any other positive number still has a set bit left. I also
    // ?    require n > 0, since zero and negatives aren't powers of two. Constant time."
    //
    // * DRY RUN
    //   n = 64 = 1000000, n-1 = 0111111 -> AND = 0 -> true
    //   n = 12 = 1100,    n-1 = 1011    -> AND = 1000 != 0 -> false
    //
    // * COMPLEXITY: Time O(1), Space O(1).
    // =================================================================================
    static boolean isPowerOfTwo(int n) {
        return n > 0 && (n & (n - 1)) == 0;
    }

    public static void main(String[] args) {
        System.out.println(isPowerLoop(64) + " " + isPowerPopcount(64) + " " + isPowerOfTwo(64)); // true x3
        System.out.println(isPowerOfTwo(12) + " " + isPowerOfTwo(0) + " " + isPowerOfTwo(1));     // false false true
    }
}
