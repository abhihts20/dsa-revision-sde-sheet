package a2z.m01_beginner.basicmaths;

/**
 * =====================================================================================
 * #44 Count all Digits of a Number
 * https://takeuforward.org/practice/dsa/count-all-digits-of-a-number
 * =====================================================================================
 *
 * PROBLEM
 *   Given a non-negative integer n, return how many digits it has (0 has one digit).
 *     Input : 90210  ->  Output: 5
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying questions: "Can n be 0?" (Yes -> answer 1, a classic edge case.)
 *    "Negative?" (Not here; otherwise use Math.abs, careful with MIN_VALUE.)
 *
 * 2. THE core technique of Basic Maths (say it):
 *    "n % 10 gives the LAST digit, n / 10 REMOVES the last digit. Looping until n is 0
 *     visits every digit right to left." Every problem in this section reuses it.
 *
 * 3. Progression: "String length: O(d) time and space. Division loop: O(d) time, O(1)
 *    space. log10: O(1)."  (d = number of digits = floor(log10 n) + 1)
 *
 * 4. Approaches at a glance:
 *    | Approach        | Time       | Space |
 *    |-----------------|------------|-------|
 *    | String length   | O(log n)   | O(log n) |
 *    | Divide by 10    | O(log n)   | O(1)  |
 *    | floor(log10)+1  | O(1)       | O(1)  |
 * =====================================================================================
 */
public class P044_CountAllDigits {

    // =================================================================================
    // * APPROACH 1 — BRUTE: convert to a string
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The quickest code is to convert the number to a string and return its length.
    // ?    That uses O(d) extra memory for the string, and interviewers usually want the
    // ?    arithmetic version."
    //
    // * DRY RUN: "90210".length() = 5
    // * COMPLEXITY: Time O(d), Space O(d), with d = number of digits.
    // =================================================================================
    static int countByString(int n) {
        return String.valueOf(n).length();          // "0" has length 1 -> handles n = 0
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: strip digits with / 10
    // =================================================================================
    // ? INTUITION
    // ?   Every division by 10 removes exactly one digit. Count the divisions until 0.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Dividing by 10 drops the last digit. So I keep dividing n by 10 and count how
    // ?    many times I can do it before n becomes 0. That's the digit count. I special-
    // ?    case n = 0, because the loop wouldn't run and would return 0. O(number of
    // ?    digits) = O(log10 n) time, O(1) space."
    //
    // * DRY RUN (n = 90210)
    //   n      | count
    //   90210  | 0
    //   9021   | 1
    //   902    | 2
    //   90     | 3
    //   9      | 4
    //   0      | 5   -> stop, answer 5
    //
    // * COMPLEXITY: Time O(log10 n), Space O(1).
    // =================================================================================
    static int countByDivision(int n) {
        if (n == 0) return 1;                       // edge case: loop wouldn't run
        int count = 0;
        while (n > 0) {
            count++;                                // one more digit
            n = n / 10;                             // remove the last digit
        }
        return count;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: logarithm
    // =================================================================================
    // ? INTUITION
    // ?   A d-digit number lies in [10^(d-1), 10^d), so log10(n) lies in [d-1, d).
    // ?   Therefore d = floor(log10(n)) + 1.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Mathematically, a number with d digits is between 10^(d-1) and 10^d - 1, so
    // ?    the integer part of log10(n) is d-1. That gives the answer in O(1). It still
    // ?    needs n = 0 special-cased since log10(0) is undefined, and I'd mention floating-
    // ?    point precision for very large values, though it's fine in int range."
    //
    // * DRY RUN: log10(90210) = 4.955 -> floor 4 -> +1 = 5
    // * COMPLEXITY: Time O(1), Space O(1).
    // =================================================================================
    static int countByLog(int n) {
        if (n == 0) return 1;
        return (int) Math.log10(n) + 1;
    }

    public static void main(String[] args) {
        int n = 90210;
        System.out.println("String  : " + countByString(n));                        // 5
        System.out.println("Division: " + countByDivision(n) + " (n=0 -> " + countByDivision(0) + ")"); // 5 (1)
        System.out.println("Log10   : " + countByLog(n) + " (n=0 -> " + countByLog(0) + ")");           // 5 (1)
    }
}
