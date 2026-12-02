package patterns.t05_strings;

/**
 * =====================================================================================
 * Q02 Valid Palindrome II                   PATTERN: two pointers with one allowed skip
 * (LeetCode 680)
 * =====================================================================================
 *
 * PROBLEM
 *   Can s become a palindrome after deleting AT MOST one character?
 *     "aba" -> true    "abca" -> true (delete b or c)    "abc" -> false
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * A palindrome check is converging two pointers. At the FIRST mismatch we must delete
 * either s[l] or s[r]; the rest must then be a strict palindrome. Only two branches, each
 * O(n), so the total is O(n). (Generalising to k deletions -> DP / LPS.)
 *
 * | Approach                                   | Time   | Space |
 * |--------------------------------------------|--------|-------|
 * | Brute: try deleting each index             | O(n^2) | O(n)  |
 * | Optimal: two pointers, branch at mismatch  | O(n)   | O(1)  |
 * =====================================================================================
 */
public class Q02_ValidPalindromeII {

    static boolean isPal(String s, int l, int r) {
        while (l < r) if (s.charAt(l++) != s.charAt(r--)) return false;
        return true;
    }

    // =================================================================================
    // * APPROACH 1 — BRUTE
    // =================================================================================
    static boolean brute(String s) {
        if (isPal(s, 0, s.length() - 1)) return true;
        for (int i = 0; i < s.length(); i++) {
            String t = s.substring(0, i) + s.substring(i + 1);
            if (isPal(t, 0, t.length() - 1)) return true;
        }
        return false;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Move l and r inward while the chars match. At the first mismatch, the deletion
    // ?    must be one of these two characters, since everything outside already matches.
    // ?    So return isPal(l+1, r) || isPal(l, r-1). If no mismatch, it's already a
    // ?    palindrome. At most ~2 passes: O(n), O(1)."
    //
    // * DRY RUN ("abca"): a==a ; b vs c mismatch -> isPal("c") or isPal("b") -> true
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static boolean optimal(String s) {
        int l = 0, r = s.length() - 1;
        while (l < r) {
            if (s.charAt(l) != s.charAt(r)) return isPal(s, l + 1, r) || isPal(s, l, r - 1);   // skip one side
            l++;
            r--;
        }
        return true;
    }

    public static void main(String[] args) {
        for (String s : new String[]{"aba", "abca", "abc", "deeee"})
            System.out.print(brute(s) + "/" + optimal(s) + " ");   // true true false true
        System.out.println();
    }
}
