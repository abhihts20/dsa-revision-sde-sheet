package patterns.t18_maths;

import java.math.BigInteger;

/**
 * =====================================================================================
 * Q03 Factorial Trailing Zeroes             PATTERN: counting by contribution (Legendre)
 * (LeetCode 172)
 * =====================================================================================
 *
 * PROBLEM
 *   Number of trailing zeros in n!.
 *     5 -> 1      25 -> 6      100 -> 24
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * A trailing zero = a factor 10 = 2 x 5. There are always more 2s than 5s, so count the 5s
 * in n!. Count by CONTRIBUTION instead of per number: the multiples of 5 contribute one,
 * multiples of 25 one more, of 125 one more...
 *   zeros = n/5 + n/25 + n/125 + ...   (Legendre's formula)
 *
 * | Approach                                   | Time       | Space |
 * |--------------------------------------------|------------|-------|
 * | Brute: compute n! (BigInteger), count zeros| O(n^2)-ish | O(n)  |
 * | Better: count the factors of 5 in each i   | O(n log n) | O(1)  |
 * | Optimal: Legendre sum                      | O(log n)   | O(1)  |
 * =====================================================================================
 */
public class Q03_FactorialTrailingZeroes {

    // * APPROACH 1 — brute (small n only)
    static int brute(int n) {
        BigInteger f = BigInteger.ONE;
        for (int i = 2; i <= n; i++) f = f.multiply(BigInteger.valueOf(i));
        String s = f.toString();
        int z = 0;
        for (int i = s.length() - 1; i >= 0 && s.charAt(i) == '0'; i--) z++;
        return z;
    }

    // * APPROACH 2 — per-number factor counting
    static int better(int n) {
        int z = 0;
        for (int i = 5; i <= n; i += 5)
            for (int x = i; x % 5 == 0; x /= 5) z++;
        return z;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Each multiple of 5 adds one 5, each multiple of 25 adds a second, and so on. So
    // ?    sum n / 5^k while 5^k <= n. Dividing n by 5 repeatedly avoids overflowing the
    // ?    power: O(log_5 n)."
    // * DRY RUN (100): 100/5 = 20 ; 20/5 = 4 ; 4/5 = 0 -> 24
    // * COMPLEXITY: Time O(log n), Space O(1).
    // =================================================================================
    static int optimal(int n) {
        int z = 0;
        while (n > 0) {
            n /= 5;
            z += n;
        }
        return z;
    }

    public static void main(String[] args) {
        for (int n : new int[]{5, 25, 100})
            System.out.print(brute(n) + "/" + better(n) + "/" + optimal(n) + " ");   // 1 6 24
        System.out.println(optimal(1_000_000_000));   // 249999998
    }
}
