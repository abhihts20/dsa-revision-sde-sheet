package a2z.m01_beginner.basicmaths;

/**
 * =====================================================================================
 * #45 Count number of odd digits in a number
 * https://takeuforward.org/practice/dsa/count-number-of-odd-digits-in-a-number
 * =====================================================================================
 *
 * PROBLEM
 *   Given non-negative n, return how many of its digits are odd.
 *     Input : 13586  ->  Output: 3   (1, 3, 5)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying: "n = 0?" (0 is even -> 0 odd digits.)
 * 2. Progression: "String scan uses O(d) memory; digit extraction with % 10 and / 10
 *    uses O(1)."
 * 3. KEY INSIGHT: "Extract each digit with % 10. A digit is odd iff digit % 2 == 1,
 *    or equivalently (digit & 1) == 1."
 * 4. Approaches at a glance:
 *    | Approach          | Time     | Space    |
 *    |-------------------|----------|----------|
 *    | String scan       | O(log n) | O(log n) |
 *    | Digit extraction  | O(log n) | O(1)     |
 * =====================================================================================
 */
public class P045_CountOddDigits {

    // =================================================================================
    // * APPROACH 1 — BRUTE: string scan
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I can convert to a string, and for each character subtract '0' to get the digit
    // ?    value, then check if it's odd. Simple, but it uses O(d) extra memory."
    //
    // * DRY RUN: "13586" -> 1 odd, 3 odd, 5 odd, 8 even, 6 even -> 3
    // * COMPLEXITY: Time O(d), Space O(d).
    // =================================================================================
    static int countByString(int n) {
        int count = 0;
        for (char c : String.valueOf(n).toCharArray()) {
            if ((c - '0') % 2 == 1) count++;        // char -> digit value, check odd
        }
        return count;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: digit extraction
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Using the standard digit loop: while n > 0, I take digit = n % 10, check if it's
    // ?    odd with digit & 1, increment the counter if so, and drop the digit with
    // ?    n /= 10. That's O(number of digits) time and O(1) space."
    //
    // * DRY RUN (n = 13586)
    //   n     | digit | odd? | count
    //   13586 |   6   |  no  |  0
    //   1358  |   8   |  no  |  0
    //   135   |   5   |  yes |  1
    //   13    |   3   |  yes |  2
    //   1     |   1   |  yes |  3
    //   0     -> stop, answer 3
    //
    // * COMPLEXITY: Time O(log10 n), Space O(1).
    // =================================================================================
    static int countByDivision(int n) {
        int count = 0;
        while (n > 0) {
            int digit = n % 10;                     // last digit
            if ((digit & 1) == 1) count++;          // lowest bit set -> odd
            n /= 10;                                // remove last digit
        }
        return count;                               // n = 0 -> 0 (0 is even)
    }

    public static void main(String[] args) {
        System.out.println("String  : " + countByString(13586));   // 3
        System.out.println("Division: " + countByDivision(13586)); // 3
    }
}
