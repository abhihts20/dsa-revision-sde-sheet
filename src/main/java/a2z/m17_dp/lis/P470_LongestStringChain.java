package a2z.m17_dp.lis;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * =====================================================================================
 * #470 Longest String Chain
 * https://takeuforward.org/practice/dsa/longest-string-chain
 * =====================================================================================
 *
 * PROBLEM
 *   A is a predecessor of B if inserting exactly one letter into A gives B. Longest chain.
 *     ["a","b","ba","bca","bda","bdca"]  ->  4   (a -> ba -> bda -> bdca)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "Order doesn't matter (we pick words), so sort by LENGTH. Then it's LIS where the
 *  'compatibility' check is isPredecessor(prev, cur): length differs by exactly 1 and a
 *  two-pointer scan allows one skipped char. O(n^2 * L).
 *  OPTIMAL: HashMap dp[word] = longest chain ending at word. For each word (sorted by
 *  length), delete each single character to get a candidate predecessor and look it up.
 *  O(n * L^2)."
 * =====================================================================================
 */
public class P470_LongestStringChain {

    // =================================================================================
    // * APPROACH 1 — Sort by length + LIS with a predecessor check
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "isPred(s, t): |t| == |s| + 1; walk both with pointers; on a mismatch advance only
    // ?    t; at the end all of s must be matched. The LIS dp over sorted words gives
    // ?    the answer."
    // * DRY RUN: dp: a1 b1 ba2 bca3 bda3 bdca4 -> 4
    // =================================================================================
    static int lisStyle(String[] words) {
        String[] w = words.clone();
        Arrays.sort(w, (x, y) -> x.length() - y.length());
        int n = w.length, best = 0;
        int[] dp = new int[n];
        for (int i = 0; i < n; i++) {
            dp[i] = 1;
            for (int j = 0; j < i; j++) if (isPred(w[j], w[i])) dp[i] = Math.max(dp[i], dp[j] + 1);
            best = Math.max(best, dp[i]);
        }
        return best;
    }

    private static boolean isPred(String s, String t) {
        if (t.length() != s.length() + 1) return false;
        int i = 0, j = 0;
        while (j < t.length()) {
            if (i < s.length() && s.charAt(i) == t.charAt(j)) i++;
            j++;                                     // always advance in the longer word
        }
        return i == s.length();
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: HashMap + delete-one-char
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Process words by increasing length. For word w, try removing each position i; if
    // ?    the result exists in the map, dp[w] = max(dp[w], dp[that] + 1). O(n * L^2) (string
    // ?    building), which beats O(n^2 L) when n is large."
    // =================================================================================
    static int optimal(String[] words) {
        String[] w = words.clone();
        Arrays.sort(w, (x, y) -> x.length() - y.length());
        Map<String, Integer> dp = new HashMap<>();
        int best = 0;
        for (String word : w) {
            int cur = 1;
            for (int i = 0; i < word.length(); i++) {
                String pred = word.substring(0, i) + word.substring(i + 1);
                Integer p = dp.get(pred);
                if (p != null) cur = Math.max(cur, p + 1);
            }
            dp.put(word, cur);
            best = Math.max(best, cur);
        }
        return best;
    }

    public static void main(String[] args) {
        String[] w = {"a", "b", "ba", "bca", "bda", "bdca"};
        System.out.println(lisStyle(w) + " " + optimal(w));   // 4 4
    }
}
