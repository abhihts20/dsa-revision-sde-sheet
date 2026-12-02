package a2z.m01_beginner.basicmaths;

/**
 * =====================================================================================
 * #50 Check if the Number is Armstrong
 * https://takeuforward.org/practice/dsa/check-if-the-number-if-armstrong
 * =====================================================================================
 *
 * PROBLEM
 *   n is an Armstrong number if it equals the sum of its digits each raised to the
 *   power k, where k = number of digits.
 *     370 -> 3^3 + 7^3 + 0^3 = 27 + 343 + 0 = 370 -> true
 *     9474 -> 9^4 + 4^4 + 7^4 + 4^4 = 9474 -> true
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying: "The power is the digit COUNT, not always 3?" (Yes, a common mistake.)
 * 2. Approach: "Two passes over the digits: first count them (k), then sum digit^k.
 *    Use integer power instead of Math.pow to avoid floating-point rounding."
 * 3. Approaches at a glance:
 *    | Approach                    | Time        | Space |
 *    |-----------------------------|-------------|-------|
 *    | String + Math.pow           | O(d)        | O(d)  |
 *    | Two digit loops + int power | O(d^2)≈O(1) | O(1)  |  (d <= 10 for int)
 * =====================================================================================
 */
public class P050_ArmstrongNumber {

    // =================================================================================
    // * APPROACH 1 — BRUTE: string digits + Math.pow
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The string's length gives the digit count k. For each character I raise its
    // ?    digit value to the k-th power with Math.pow and add it up. Then I compare with
    // ?    n. It works, but Math.pow returns a double, which can round in edge cases."
    //
    // * DRY RUN (370): k=3 -> 27 + 343 + 0 = 370 -> true
    // * COMPLEXITY: Time O(d), Space O(d).
    // =================================================================================
    static boolean isArmstrongString(int n) {
        String s = String.valueOf(n);
        int k = s.length();                         // power = number of digits
        long sum = 0;
        for (char c : s.toCharArray()) sum += (long) Math.pow(c - '0', k);
        return sum == n;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: digit loops with integer power
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Without strings: the first digit loop counts the digits, k. The second loop
    // ?    extracts each digit with % 10, computes digit^k by multiplying k times in
    // ?    integer arithmetic, and adds it to a long sum. If the sum equals n, it's an
    // ?    Armstrong number. With at most 10 digits in an int, this is effectively
    // ?    constant time, and O(1) space."
    //
    // * DRY RUN (370), k = 3
    //   digit | digit^3 | sum
    //     0   |    0    |  0
    //     7   |   343   | 343
    //     3   |    27   | 370   == 370 -> true
    //
    // * COMPLEXITY: Time O(d * k) = O(d^2), tiny for ints. Space O(1).
    // =================================================================================
    static boolean isArmstrongMath(int n) {
        int k = 0;
        for (int t = n; t > 0; t /= 10) k++;        // pass 1: count digits
        if (n == 0) k = 1;
        long sum = 0;
        for (int t = n; t > 0; t /= 10) {           // pass 2: add digit^k
            int digit = t % 10;
            long p = 1;
            for (int i = 0; i < k; i++) p *= digit; // integer power (no rounding)
            sum += p;
        }
        return sum == n;
    }

    public static void main(String[] args) {
        for (int n : new int[]{370, 153, 9474, 123, 0}) {
            System.out.println(n + " -> string=" + isArmstrongString(n) + " math=" + isArmstrongMath(n));
        }
    }
}
