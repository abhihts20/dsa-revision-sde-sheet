package a2z.m17_dp.strings;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * =====================================================================================
 * #482 Word Break
 * https://takeuforward.org/practice/dsa/word-break
 * =====================================================================================
 *
 * PROBLEM
 *     "applepenapple", ["apple","pen"]  ->  true
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * BRUTE: recursion, trying every prefix that's a word and recursing on the rest:
 *   exponential (e.g. "aaaa...b" with words "a","aa","aaa").
 * DP: dp[i] = can s[0..i) be segmented? dp[0] = true; dp[i] = OR over j < i of
 *   dp[j] && s[j..i) in the dictionary. O(n^2) substring checks (O(n^3) with substring
 *   cost). Optimisation: only try lengths up to maxWordLen.
 * =====================================================================================
 */
public class P482_WordBreak {

    // =================================================================================
    // * APPROACH 1 — Plain recursion
    //
    // * DRY RUN (s = "applepenapple", dict = {"apple", "pen"})
    //   From each start position every prefix is tried against the dictionary, and the
    //   first one that both matches AND lets the rest of the string break succeeds.
    //    start | prefixes tried                  | dictionary hit | recurses from
    //      0   | "a", "ap", "app", "appl",       |                |
    //          | "apple"                         |  "apple"       |  5
    //      5   | "p", "pe", "pen"                |  "pen"         |  8
    //      8   | "a" ... "apple"                 |  "apple"       |  13
    //     13   | start == s.length()             |  base case     |  -> true
    //   -> true, the split "apple" + "pen" + "apple".
    //   The dictionary is built into a HashSet once by the wrapper, so each containment
    //   test is O(1) — but the substring() calls are not: each one copies, so a single
    //   start position costs O(n^2) in character copying alone.
    //   The real problem is the re-exploration: on a failing input every start position
    //   is re-reached down many different prefix paths, giving exponential behaviour.
    //   ("catsandog" with {"cats","dog","sand","and","cat"} returns false, and does so
    //   only after exploring "cat"+"sand"+... and "cats"+"and"+... to exhaustion.)
    //
    // =================================================================================
    static boolean recursion(String s, List<String> dict) {
        return rec(0, s, new HashSet<>(dict));
    }

    private static boolean rec(int start, String s, Set<String> dict) {
        if (start == s.length()) return true;
        for (int end = start + 1; end <= s.length(); end++)
            if (dict.contains(s.substring(start, end)) && rec(end, s, dict)) return true;
        return false;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: bottom-up dp with max word length pruning
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "dp[i] is true if the first i characters can be split. For each i, I look back at
    // ?    most maxLen characters: if dp[j] is true and s[j..i) is a word, dp[i] = true.
    // ?    O(n * maxLen * maxLen) with substring cost."
    //
    // * DRY RUN: dp[0]=T ; dp[5] ("apple") T ; dp[8] ("pen") T ; dp[13] ("apple") T -> true
    // =================================================================================
    static boolean optimal(String s, List<String> dict) {
        Set<String> set = new HashSet<>(dict);
        int maxLen = 0;
        for (String w : dict) maxLen = Math.max(maxLen, w.length());
        boolean[] dp = new boolean[s.length() + 1];
        dp[0] = true;
        for (int i = 1; i <= s.length(); i++)
            for (int j = Math.max(0, i - maxLen); j < i && !dp[i]; j++)
                if (dp[j] && set.contains(s.substring(j, i))) dp[i] = true;
        return dp[s.length()];
    }

    public static void main(String[] args) {
        System.out.println(recursion("applepenapple", List.of("apple", "pen")) + " " + optimal("applepenapple", List.of("apple", "pen")));   // true true
        System.out.println(recursion("catsandog", List.of("cats", "dog", "sand", "and", "cat")) + " " + optimal("catsandog", List.of("cats", "dog", "sand", "and", "cat")));   // false false
    }
}
