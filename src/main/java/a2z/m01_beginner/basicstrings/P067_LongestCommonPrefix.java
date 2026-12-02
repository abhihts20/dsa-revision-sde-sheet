package a2z.m01_beginner.basicstrings;

import java.util.Arrays;

/**
 * =====================================================================================
 * #67 Longest Common Prefix
 * https://takeuforward.org/practice/dsa/longest-common-prefix
 * =====================================================================================
 *
 * PROBLEM
 *   Return the longest prefix shared by all strings, or "".
 *     ["interview", "internet", "interval"] -> "inter"
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying: "Empty array -> ''?" "Any empty string -> ''."
 * 2. Progression: "Horizontal scanning (shrink a candidate prefix), vertical scanning
 *    (compare column by column, stopping at the first mismatch), and the sort trick
 *    (compare only the first and last strings after sorting)."
 * 3. KEY INSIGHT (sort trick): "After lexicographic sorting, the first and last
 *    strings are the most different pair. Their common prefix is shared by everything
 *    in between."
 * 4. Approaches at a glance (n strings, m = length of shortest/LCP):
 *    | Approach        | Time            | Space |
 *    |-----------------|-----------------|-------|
 *    | Horizontal      | O(total chars)  | O(1)  |
 *    | Vertical        | O(n * m)        | O(1)  |
 *    | Sort + compare  | O(n log n * m)  | O(1)* |
 * =====================================================================================
 */
public class P067_LongestCommonPrefix {

    // =================================================================================
    // * APPROACH 1 — Horizontal scanning: shrink a candidate prefix
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I take the first string as the candidate prefix. For each other string, while
    // ?    it doesn't start with the candidate, I chop one character off the candidate.
    // ?    If the candidate becomes empty, there's no common prefix. Each chop removes a
    // ?    character for good, so the total work is bounded by the total characters."
    //
    // * DRY RUN: "interview" vs "internet" -> chop to "inter" ; vs "interval" -> ok -> "inter"
    // * COMPLEXITY: Time O(S), S = total characters. Space O(1) extra.
    // =================================================================================
    static String lcpHorizontal(String[] strs) {
        if (strs.length == 0) return "";
        String prefix = strs[0];
        for (int i = 1; i < strs.length; i++) {
            while (!strs[i].startsWith(prefix)) {
                prefix = prefix.substring(0, prefix.length() - 1);   // drop last char
                if (prefix.isEmpty()) return "";
            }
        }
        return prefix;
    }

    // =================================================================================
    // * APPROACH 2 — Vertical scanning: column by column
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I compare character c of every string at once: take strs[0][c] and check that
    // ?    every other string has the same character at c. The first time a string is too
    // ?    short or has a different character, the prefix ends at c. It stops as early as
    // ?    possible: O(n * m) where m is the prefix length."
    //
    // * DRY RUN (c = column)
    //   c=0 'i' all ✓, c=1 'n' ✓, c=2 't' ✓, c=3 'e' ✓, c=4 'r' ✓,
    //   c=5: 'v' vs 'n' ✗ -> return "inter"
    //
    // * COMPLEXITY: Time O(n * m), Space O(1).
    // =================================================================================
    static String lcpVertical(String[] strs) {
        if (strs.length == 0) return "";
        for (int c = 0; c < strs[0].length(); c++) {
            char ch = strs[0].charAt(c);
            for (int i = 1; i < strs.length; i++) {
                if (c == strs[i].length() || strs[i].charAt(c) != ch) {
                    return strs[0].substring(0, c);              // mismatch at column c
                }
            }
        }
        return strs[0];                                          // whole first string is common
    }

    // =================================================================================
    // * APPROACH 3 — Sort and compare only the first and last strings (Striver)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "If I sort the strings lexicographically, the first and last strings differ the
    // ?    most. Any prefix they share is shared by every string sorted between them. So I
    // ?    only compare those two character by character. Sorting costs O(n log n)
    // ?    comparisons of up to m characters each."
    //
    // * DRY RUN: sorted ["internet", "interval", "interview"] -> compare "internet" &
    //   "interview": i,n,t,e,r match; 'n' vs 'v' -> "inter"
    //
    // * COMPLEXITY: Time O(n log n * m), Space O(1) extra (sorting a copy here).
    // =================================================================================
    static String lcpSort(String[] strs) {
        if (strs.length == 0) return "";
        String[] copy = strs.clone();
        Arrays.sort(copy);
        String first = copy[0], last = copy[copy.length - 1];
        int i = 0;
        while (i < first.length() && i < last.length() && first.charAt(i) == last.charAt(i)) i++;
        return first.substring(0, i);
    }

    public static void main(String[] args) {
        String[] s = {"interview", "internet", "interval"};
        System.out.println("Horizontal: " + lcpHorizontal(s));
        System.out.println("Vertical  : " + lcpVertical(s));
        System.out.println("Sort      : " + lcpSort(s));
    }
}
