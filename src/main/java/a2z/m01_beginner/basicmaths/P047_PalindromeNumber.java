package a2z.m01_beginner.basicmaths;

/**
 * =====================================================================================
 * #47 Palindrome Number
 * https://takeuforward.org/practice/dsa/palindrome-number
 * =====================================================================================
 *
 * PROBLEM
 *   Return true if integer n reads the same forwards and backwards.
 *     4554 -> true, 121 -> true, -121 -> false ("-121" vs "121-"), 10 -> false
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying: "Negatives are never palindromes?" (Yes, because of the sign.)
 *    "Can I convert to a string?" (Often the follow-up says NO.)
 * 2. Progression: "String compare: O(d) space. Reverse the whole number and compare:
 *    O(1) space but risks overflow (use long). Reverse only HALF the digits: no
 *    overflow possible, half the work."
 * 3. KEY INSIGHT (optimal): "Stop reversing once the reversed half is >= the remaining
 *    half. Then compare the halves, dropping the middle digit for odd lengths."
 * 4. Approaches at a glance:
 *    | Approach              | Time     | Space    | Overflow risk |
 *    |-----------------------|----------|----------|---------------|
 *    | String vs reverse     | O(log n) | O(log n) | no            |
 *    | Full reversal (long)  | O(log n) | O(1)     | handled       |
 *    | Half reversal         | O(log n)/2 | O(1)   | none          |
 * =====================================================================================
 */
public class P047_PalindromeNumber {

    // =================================================================================
    // * APPROACH 1 — BRUTE: compare the string with its reverse
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Convert to a string and compare it with its reverse. The minus sign makes
    // ?    negatives fail automatically. O(d) time and space."
    //
    // * DRY RUN (n = 4554)
    //   s                                  = "4554"
    //   new StringBuilder(s).reverse()     = "4554"
    //   s.equals(reversed)                 -> true
    //
    //   (n = -121: s = "-121", reversed = "121-", not equal -> false. The sign lands
    //   at the wrong end, which is exactly why negatives are never palindromes.)
    //
    // * COMPLEXITY: Time O(d), Space O(d).
    // =================================================================================
    static boolean isPalindromeString(int n) {
        String s = String.valueOf(n);
        return s.equals(new StringBuilder(s).reverse().toString());
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: reverse the entire number arithmetically
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Without strings: reject negatives, then reverse the number with the
    // ?    rev = rev * 10 + n % 10 loop and compare it with the original. I keep rev in a
    // ?    long because reversing a large int can overflow. O(d) time, O(1) space."
    //
    // * DRY RUN (4554): rev 4 -> 45 -> 455 -> 4554 == 4554 -> true
    // * COMPLEXITY: Time O(d), Space O(1).
    // =================================================================================
    static boolean isPalindromeFullReverse(int n) {
        if (n < 0) return false;                    // sign only on the left -> never a palindrome
        int original = n;
        long rev = 0;
        while (n > 0) {
            rev = rev * 10 + n % 10;                // append last digit to rev
            n /= 10;
        }
        return rev == original;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: reverse only half of the digits
    // =================================================================================
    // ? INTUITION
    // ?   Move digits from the end of n onto rev until rev >= n. Now rev holds the
    // ?   reversed second half and n holds the first half.
    // ?     even length: 1221 -> n=12, rev=12       -> n == rev
    // ?     odd length : 12321 -> n=12, rev=123     -> n == rev / 10 (drop the middle 3)
    // ?   Edge: a number ending in 0 can only be a palindrome if it is 0 itself.
    // ?   Without this check, 10 would give n=1, rev=0... then n=0, rev=1, and 0 == 1/10.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I only need to compare the first half with the reversed second half. I peel
    // ?    digits off the end of n and push them onto rev until rev becomes at least n.
    // ?    At that point I've processed half the digits. For even length, n should equal
    // ?    rev; for odd length, rev has the middle digit as its last digit, so n should
    // ?    equal rev / 10. Numbers ending in zero other than 0 itself are rejected upfront.
    // ?    rev never exceeds about half the digits, so overflow is impossible, and it does
    // ?    half the iterations."
    //
    // * DRY RUN (n = 12321)
    //   n     | rev
    //   12321 | 0
    //   1232  | 1
    //   123   | 12
    //   12    | 123    -> rev >= n, stop
    //   odd length: n (12) == rev/10 (12) -> true
    //
    // * COMPLEXITY: Time O(d/2) = O(log n), Space O(1).
    // =================================================================================
    static boolean isPalindromeHalf(int n) {
        if (n < 0 || (n % 10 == 0 && n != 0)) return false;   // negatives & trailing zeros
        int rev = 0;
        while (n > rev) {
            rev = rev * 10 + n % 10;                // move last digit of n onto rev
            n /= 10;
        }
        return n == rev || n == rev / 10;           // even length || odd length
    }

    public static void main(String[] args) {
        for (int n : new int[]{4554, 121, 10, -121, 0, 12321}) {
            System.out.println(n + " -> string=" + isPalindromeString(n)
                    + " full=" + isPalindromeFullReverse(n) + " half=" + isPalindromeHalf(n));
        }
    }
}
