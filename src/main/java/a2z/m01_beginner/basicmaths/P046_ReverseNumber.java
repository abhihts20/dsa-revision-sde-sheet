package a2z.m01_beginner.basicmaths;

/**
 * =====================================================================================
 * #46 Reverse a number
 * https://takeuforward.org/practice/dsa/reverse-a-number
 * =====================================================================================
 *
 * PROBLEM
 *   Return the number formed by reversing n's digits (leading zeros of the result drop).
 *     Input : 1200  ->  Output: 21
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying: "Overflow?" Reversing 1,999,999,999 gives 9,999,999,991, which exceeds
 *    int, so use long, or return 0 on overflow (the LeetCode variant). "Negatives?"
 * 2. Progression: "String reverse is O(d) space; building the reversed number
 *    arithmetically is O(1) space."
 * 3. KEY INSIGHT: "rev = rev * 10 + lastDigit. Multiplying by 10 shifts rev one place
 *    left, making room for the new digit at the end."
 * 4. Approaches at a glance:
 *    | Approach            | Time     | Space    |
 *    |---------------------|----------|----------|
 *    | String reverse      | O(log n) | O(log n) |
 *    | Arithmetic build    | O(log n) | O(1)     |
 * =====================================================================================
 */
public class P046_ReverseNumber {

    // =================================================================================
    // * APPROACH 1 — BRUTE: reverse the string, parse back
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Convert to a string, reverse it, and parse it back. Parsing drops leading
    // ?    zeros automatically: '0021' becomes 21. Uses O(d) extra memory."
    //
    // * DRY RUN: "1200" -> "0021" -> 21
    // * COMPLEXITY: Time O(d), Space O(d).
    // =================================================================================
    static long reverseByString(int n) {
        return Long.parseLong(new StringBuilder(String.valueOf(n)).reverse().toString());
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: build the reversed number digit by digit
    // =================================================================================
    // ? INTUITION
    // ?   Pop the last digit of n and push it onto the end of rev. Pushing onto the end of
    // ?   a number = multiply by 10 then add the digit.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I keep rev = 0. While n > 0, I take the last digit with n % 10, append it to
    // ?    rev with rev = rev * 10 + digit, and remove it from n with n /= 10. Leading
    // ?    zeros vanish naturally: appending 0 to rev = 0 keeps it 0. I store rev in a long
    // ?    because the reversed value can overflow an int. O(number of digits) time, O(1)
    // ?    space."
    //
    // * DRY RUN (n = 1200)
    //   n    | digit | rev = rev*10 + digit
    //   1200 |   0   | 0
    //   120  |   0   | 0
    //   12   |   2   | 2
    //   1    |   1   | 21
    //   0    -> stop, answer 21
    //
    // * COMPLEXITY: Time O(log10 n), Space O(1).
    // ! EDGE CASES: n = 0 -> 0; trailing zeros vanish; overflow avoided with long.
    // =================================================================================
    static long reverseByMath(int n) {
        long rev = 0;
        while (n > 0) {
            int digit = n % 10;                     // pop last digit of n
            rev = rev * 10 + digit;                 // push it onto the end of rev
            n /= 10;
        }
        return rev;
    }

    public static void main(String[] args) {
        System.out.println("String: " + reverseByString(1200));          // 21
        System.out.println("Math  : " + reverseByMath(1200));            // 21
        System.out.println("Big   : " + reverseByMath(1999999999));      // 9999999991 (needs long)
    }
}
