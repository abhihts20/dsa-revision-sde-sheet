package a2z.m01_beginner.basicrecursion;

/**
 * =====================================================================================
 * #78 Check if String is Palindrome or Not (recursion)
 * https://takeuforward.org/practice/dsa/check-if-string-is-palindrome-or-not-
 * =====================================================================================
 *
 * PROBLEM
 *   Using recursion return true if s is a palindrome.
 *     "level" -> true ; "hello" -> false
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Recursive definition: "s is a palindrome iff its first and last chars match AND the
 *    inside is a palindrome. Empty or single-char strings are palindromes."
 * 2. Approaches at a glance:
 *    | Approach              | Time | Space        |
 *    |-----------------------|------|--------------|
 *    | Recursion on index i  | O(n) | O(n) stack   |
 *    | Iterative two-pointer | O(n) | O(1)         |
 * =====================================================================================
 */
public class P078_PalindromeRecursive {

    // =================================================================================
    // * APPROACH 1 — Recursion on i with mirror n-1-i
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "check(i) compares s[i] with its mirror s[n-1-i]. If they differ, I return false
    // ?    right away. Otherwise I recurse on i+1. When i reaches the middle, everything
    // ?    matched, so I return true. O(n) time, O(n) stack."
    //
    // * DRY RUN ("level", n = 5)
    //   i=0: 'l' vs 'l' ✓ -> i=1: 'e' vs 'e' ✓ -> i=2 >= 5/2 -> true
    // * DRY RUN ("hello"): i=0: 'h' vs 'o' ✗ -> false
    //
    // * COMPLEXITY: Time O(n), Space O(n) stack.
    // =================================================================================
    static boolean isPalindrome(String s, int i) {
        int n = s.length();
        if (i >= n / 2) return true;                            // crossed the middle
        if (s.charAt(i) != s.charAt(n - 1 - i)) return false;   // outer pair mismatch
        return isPalindrome(s, i + 1);                          // check the inner string
    }

    // =================================================================================
    // * APPROACH 2 — Iterative two pointers (what you'd use in production)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Recursion here is just a loop in disguise. Iteratively, two pointers from both
    // ?    ends give the same O(n) time with O(1) space."
    //
    // * DRY RUN (s = "level")
    //    l | r | s[l] | s[r] | equal ? | action
    //    0 | 4 |  'l' |  'l' |  yes    | l=1, r=3
    //    1 | 3 |  'e' |  'e' |  yes    | l=2, r=2
    //    2 | 2 |  —   |  —   |   —     | l < r fails -> loop ends -> return true
    //   The middle character is never compared, and it never needs to be: it is its
    //   own mirror. ("hello": l=0,r=4 gives 'h' vs 'o' -> false on the first test.)
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static boolean isPalindromeIterative(String s) {
        for (int l = 0, r = s.length() - 1; l < r; l++, r--) {
            if (s.charAt(l) != s.charAt(r)) return false;
        }
        return true;
    }

    public static void main(String[] args) {
        System.out.println("Recursive: " + isPalindrome("level", 0) + " " + isPalindrome("hello", 0)); // true false
        System.out.println("Iterative: " + isPalindromeIterative("level"));                           // true
    }
}
