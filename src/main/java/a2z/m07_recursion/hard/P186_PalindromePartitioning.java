package a2z.m07_recursion.hard;

import java.util.ArrayList;
import java.util.List;

/**
 * =====================================================================================
 * #186 Palindrome partitioning
 * https://takeuforward.org/practice/dsa/palindrome-partitioning
 * =====================================================================================
 *
 * PROBLEM
 *   Return every way to split s into substrings that are all palindromes.
 *     Input : "aab"  ->  Output: [["a","a","b"], ["aa","b"]]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Recursion idea: "From index start, try every END position. If s[start..end] is a
 *    palindrome, take it as the next piece and recurse from end + 1. When start reaches
 *    n, the pieces form a valid partition."
 * 2. Progression: "Plain backtracking checks each candidate with two pointers, O(n) per
 *    check. Optimisation: precompute isPal[i][j] with DP in O(n^2), making each check
 *    O(1)."
 * 3. Complexity: up to 2^(n-1) partitions (every cut is optional, e.g. "aaaa"), each
 *    copied in O(n) -> O(n * 2^n).
 * 4. Approaches at a glance:
 *    | Approach                         | Time          | Space            |
 *    |----------------------------------|---------------|------------------|
 *    | Backtracking + 2-pointer check   | O(n * 2^n)*   | O(n) recursion   |
 *    | Backtracking + precomputed DP    | O(n * 2^n)    | O(n^2) table     |
 *    (*with an extra O(n) factor for checks in the worst case)
 * =====================================================================================
 */
public class P186_PalindromePartitioning {

    // =================================================================================
    // * APPROACH 1 — Backtracking with an on-the-fly palindrome check
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "My recursion takes a start index. I try each possible end from start to n-1; if
    // ?    s[start..end] is a palindrome, which I check with two pointers, I add it to the
    // ?    current partition, recurse from end + 1, and remove it afterwards. When start
    // ?    equals n, I've partitioned the whole string, so I record a copy. The number of
    // ?    partitions can be exponential, so the time is O(n * 2^n)."
    //
    // * DRY RUN ("aab")
    //   start=0: "a" ✓ -> start=1: "a" ✓ -> start=2: "b" ✓ -> start=3 -> record [a,a,b]
    //                               "ab" ✗
    //            "aa" ✓ -> start=2: "b" ✓ -> start=3 -> record [aa,b]
    //            "aab" ✗
    //
    // * COMPLEXITY: Time O(n * 2^n) (times an O(n) check factor), Space O(n) recursion.
    // =================================================================================
    static List<List<String>> partition(String s) {
        List<List<String>> res = new ArrayList<>();
        backtrack(s, 0, new ArrayList<>(), res, null);
        return res;
    }

    // =================================================================================
    // * APPROACH 2 — Backtracking with a precomputed palindrome table
    // =================================================================================
    // ? INTUITION
    // ?   isPal[i][j] = s[i] == s[j] && (j - i < 2 || isPal[i+1][j-1]).
    // ?   Fill i from n-1 down to 0 so isPal[i+1][...] is ready.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The same palindrome checks repeat across branches, so I precompute a table
    // ?    isPal[i][j] in O(n^2): a substring is a palindrome if its ends match and the
    // ?    inside is a palindrome. Then the backtracking checks are O(1)."
    //
    // * COMPLEXITY: Time O(n^2 + n * 2^n), Space O(n^2).
    // =================================================================================
    static List<List<String>> partitionDp(String s) {
        int n = s.length();
        boolean[][] isPal = new boolean[n][n];
        for (int i = n - 1; i >= 0; i--) {
            for (int j = i; j < n; j++) {
                isPal[i][j] = s.charAt(i) == s.charAt(j) && (j - i < 2 || isPal[i + 1][j - 1]);
            }
        }
        List<List<String>> res = new ArrayList<>();
        backtrack(s, 0, new ArrayList<>(), res, isPal);
        return res;
    }

    private static void backtrack(String s, int start, List<String> cur, List<List<String>> res, boolean[][] isPal) {
        if (start == s.length()) {
            res.add(new ArrayList<>(cur));           // whole string partitioned
            return;
        }
        for (int end = start; end < s.length(); end++) {
            boolean pal = isPal != null ? isPal[start][end] : isPalindrome(s, start, end);
            if (pal) {
                cur.add(s.substring(start, end + 1));   // take this palindromic piece
                backtrack(s, end + 1, cur, res, isPal);
                cur.remove(cur.size() - 1);             // try a different end
            }
        }
    }

    private static boolean isPalindrome(String s, int l, int r) {
        while (l < r) if (s.charAt(l++) != s.charAt(r--)) return false;
        return true;
    }

    public static void main(String[] args) {
        System.out.println("Backtracking: " + partition("aab"));    // [[a, a, b], [aa, b]]
        System.out.println("With DP     : " + partitionDp("aab"));  // [[a, a, b], [aa, b]]
    }
}
