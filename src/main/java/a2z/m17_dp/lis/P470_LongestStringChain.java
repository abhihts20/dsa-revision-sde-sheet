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
    //
    // * DRY RUN (words = ["a", "b", "ba", "bca", "bda", "bdca"])
    //   Sorting by length first guarantees every possible predecessor is already in the
    //   map by the time a word is processed. Then, instead of comparing against all
    //   earlier words, each word GENERATES its candidate predecessors by deleting one
    //   character at a time and looks each up.
    //    word   | predecessors generated and found     | dp
    //    "a"    | "" — not present                     |  1
    //    "b"    | "" — not present                     |  1
    //    "ba"   | "a" (dp 1), "b" (dp 1)               |  2
    //    "bca"  | "ca", "ba" (dp 2), "bc"              |  3
    //    "bda"  | "da", "ba" (dp 2), "bd"              |  3
    //    "bdca" | "dca", "bca" (dp 3), "bda" (dp 3),   |
    //           | "bdc"                                |  4
    //   -> 4, the chain "a" -> "ba" -> "bca" -> "bdca" (or via "bda").
    //   The cost difference is the point: the LIS-style version compares every pair of
    //   words and runs a predecessor check on each, O(n^2 * L). This generates only L
    //   candidate strings per word and hashes them, O(n * L^2) — better whenever the
    //   word list is long relative to the word length.
    //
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
