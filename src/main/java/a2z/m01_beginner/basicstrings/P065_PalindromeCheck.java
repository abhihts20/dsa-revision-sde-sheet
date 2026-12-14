package a2z.m01_beginner.basicstrings;

/**
 * =====================================================================================
 * #65 Palindrome Check
 * https://takeuforward.org/practice/dsa/palindrome-check
 * =====================================================================================
 *
 * PROBLEM
 *   Return true if s reads the same forwards and backwards.
 *     "racecar" -> true ; "abca" -> false
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying: "Case-sensitive? Ignore non-alphanumerics?" (The 'Valid Palindrome'
 *    variant skips them: advance pointers past non-letters, compare lower-cased.)
 * 2. Progression: "Build the reverse and compare: O(n) space. Two pointers: O(1) space
 *    and an early exit on the first mismatch."
 * 3. Approaches at a glance:
 *    | Approach              | Time | Space |
 *    |-----------------------|------|-------|
 *    | Compare with reverse  | O(n) | O(n)  |
 *    | Two pointers          | O(n) | O(1)  |
 * =====================================================================================
 */
public class P065_PalindromeCheck {

    // =================================================================================
    // * APPROACH 1 — BRUTE: compare with the reversed string
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "A palindrome equals its reverse, so I build the reversed string and compare.
    // ?    O(n) time, but O(n) extra space and no early exit."
    //
    // * DRY RUN (s = "racecar")
    //   new StringBuilder("racecar").reverse() = "racecar"
    //   s.equals(reversed)                     -> true
    //
    //   ("abca": reversed is "acba", not equal -> false.)
    //   One pass to build the reversal plus one to compare it, and an O(n) buffer to
    //   hold it — whereas two pointers settle "abca" after a single character test.
    //
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static boolean isPalindromeReverse(String s) {
        return s.equals(new StringBuilder(s).reverse().toString());
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: two pointers from both ends
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I compare the first and last characters, then the second and second-last, and
    // ?    so on, moving two pointers inward. On the first mismatch I return false. If
    // ?    they meet, it's a palindrome. O(n) time, O(1) space."
    //
    // * DRY RUN ("racecar")
    //   l=0 'r' vs r=6 'r' ✓ ; l=1 'a' vs r=5 'a' ✓ ; l=2 'c' vs r=4 'c' ✓ ; l=3=r -> true
    // * DRY RUN ("abca"): 'a'='a' ✓ ; 'b' vs 'c' ✗ -> false
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static boolean isPalindrome(String s) {
        int l = 0, r = s.length() - 1;
        while (l < r) {
            if (s.charAt(l) != s.charAt(r)) return false;   // mirror characters differ
            l++;
            r--;
        }
        return true;
    }

    public static void main(String[] args) {
        System.out.println("Reverse : " + isPalindromeReverse("racecar")); // true
        System.out.println("Pointers: " + isPalindrome("racecar"));        // true
        System.out.println("Pointers: " + isPalindrome("abca"));           // false
    }
}
