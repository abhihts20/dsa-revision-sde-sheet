package a2z.m01_beginner.basicmaths;

import java.util.Arrays;

/**
 * =====================================================================================
 * #48 Return the Largest Digit in a Number
 * https://takeuforward.org/practice/dsa/return-the-largest-digit-in-a-number
 * =====================================================================================
 *
 * PROBLEM
 *   Given non-negative n, return its largest digit.
 *     Input : 30472  ->  Output: 7
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying: "n = 0?" (-> 0.)
 * 2. Progression: "Sort the digits: O(d log d). A single digit-extraction pass with a
 *    running max: O(d), with an early exit at 9."
 * 3. KEY INSIGHT: "Running maximum over the digits, the same as 'largest element in an
 *    array' where the array is the digits."
 * 4. Approaches at a glance:
 *    | Approach              | Time        | Space |
 *    |-----------------------|-------------|-------|
 *    | Sort digit chars      | O(d log d)  | O(d)  |
 *    | Digit loop + max      | O(d)        | O(1)  |
 * =====================================================================================
 */
public class P048_LargestDigit {

    // =================================================================================
    // * APPROACH 1 — BRUTE: sort the digit characters
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Convert to a char array, sort it, and the last char is the largest digit.
    // ?    Sorting is overkill: O(d log d) when I only need the max."
    // * DRY RUN: "30472" -> sorted "02347" -> '7' -> 7
    // * COMPLEXITY: Time O(d log d), Space O(d).
    // =================================================================================
    static int largestBySort(int n) {
        char[] cs = String.valueOf(n).toCharArray();
        Arrays.sort(cs);
        return cs[cs.length - 1] - '0';             // last char is the biggest digit
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: one pass with a running max
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I extract digits with % 10 and keep the maximum seen. If I ever see a 9 I can
    // ?    stop immediately, since no digit is larger. O(d) time, O(1) space. Starting max
    // ?    at 0 also makes n = 0 return 0."
    //
    // * DRY RUN (30472)
    //   n     | digit | max
    //   30472 |   2   | 2
    //   3047  |   7   | 7
    //   304   |   4   | 7
    //   30    |   0   | 7
    //   3     |   3   | 7      -> answer 7
    //
    // * COMPLEXITY: Time O(log10 n), Space O(1).
    // =================================================================================
    static int largestByDivision(int n) {
        int max = 0;                                // correct answer for n = 0 too
        while (n > 0) {
            max = Math.max(max, n % 10);            // compare with last digit
            if (max == 9) break;                    // can't beat 9 -> early exit
            n /= 10;
        }
        return max;
    }

    public static void main(String[] args) {
        System.out.println("Sort    : " + largestBySort(30472));     // 7
        System.out.println("Division: " + largestByDivision(30472)); // 7
    }
}
