package a2z.m09_bitmanipulation;

/**
 * =====================================================================================
 * #257 XOR of numbers in a given range
 * https://takeuforward.org/practice/dsa/xor-of-numbers-in-a-given-range
 * =====================================================================================
 *
 * PROBLEM
 *   Return L ^ (L+1) ^ ... ^ R.
 *     L = 1, R = 4  ->  1 ^ 2 ^ 3 ^ 4 = 4
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression: "Loop L..R: O(R - L). Prefix trick: XOR(L..R) = f(R) ^ f(L - 1), where
 *    f(n) = 1 ^ 2 ^ ... ^ n has a period-4 closed form: O(1)."
 * 2. KEY FACT (memorise and explain):
 *      n % 4 == 0 -> f(n) = n
 *      n % 4 == 1 -> f(n) = 1
 *      n % 4 == 2 -> f(n) = n + 1
 *      n % 4 == 3 -> f(n) = 0
 *    Why: every block of 4 starting at a multiple of 4, (4k, 4k+1, 4k+2, 4k+3), XORs to 0
 *    (they share the high bits and the low 2 bits are 00,01,10,11, which XOR to 00).
 * 3. Approaches at a glance:
 *    | Approach              | Time      | Space |
 *    |-----------------------|-----------|-------|
 *    | Loop L..R             | O(R - L)  | O(1)  |
 *    | f(R) ^ f(L-1)         | O(1)      | O(1)  |
 * =====================================================================================
 */
public class P257_XorInRange {

    // =================================================================================
    // * APPROACH 1 — BRUTE: XOR every number in the range
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Loop from L to R XOR-ing everything: O(R - L)."
    // * DRY RUN (1..4): 1 -> 3 -> 0 -> 4
    // * COMPLEXITY: Time O(R - L), Space O(1).
    // =================================================================================
    static long xorRangeBrute(long l, long r) {
        long x = 0;
        for (long i = l; i <= r; i++) x ^= i;
        return x;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: prefix XOR with the period-4 formula
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Like prefix sums, XOR(L..R) = XOR(1..R) ^ XOR(1..L-1), because the common part
    // ?    1..L-1 cancels itself. XOR from 1 to n follows a cycle of 4 based on n mod 4: n,
    // ?    1, n+1, 0. That's because each aligned block of four consecutive numbers XORs to
    // ?    zero. So both prefixes are O(1), and the answer is O(1)."
    //
    // * DRY RUN (L = 1, R = 4)
    //   f(4): 4 % 4 = 0 -> 4 ; f(0): 0 % 4 = 0 -> 0 ; 4 ^ 0 = 4
    // * DRY RUN (L = 3, R = 7): f(7) = 0 (7%4=3), f(2) = 3 (2%4=2 -> 2+1) -> 0 ^ 3 = 3
    //   check: 3^4^5^6^7 = 3 ✓
    //
    // * COMPLEXITY: Time O(1), Space O(1).
    // =================================================================================
    static long xorRange(long l, long r) {
        return prefixXor(r) ^ prefixXor(l - 1);
    }

    private static long prefixXor(long n) {
        if (n < 0) return 0;
        switch ((int) (n % 4)) {
            case 0: return n;
            case 1: return 1;
            case 2: return n + 1;
            default: return 0;                       // n % 4 == 3
        }
    }

    public static void main(String[] args) {
        System.out.println(xorRangeBrute(1, 4) + " " + xorRange(1, 4));     // 4 4
        System.out.println(xorRangeBrute(3, 7) + " " + xorRange(3, 7));     // 3 3
    }
}
