package patterns.t17_stringalgorithms;

import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;

/**
 * =====================================================================================
 * Q03 Longest Duplicate Substring           PATTERN: binary search on length + rolling hash
 * (LeetCode 1044)
 * =====================================================================================
 *
 * PROBLEM
 *   The longest substring occurring at least twice (occurrences may overlap); "" if none.
 *     "banana" -> "ana"      "abcd" -> ""
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * MONOTONICITY: if some length-L substring repeats, so does a length-(L-1) one (its
 * prefix). So binary search L. For a fixed L, "does any window repeat?" means rolling-hash
 * all windows in O(n) and look for a repeated hash (verifying the actual strings on
 * collision). Total O(n log n). (A suffix array + LCP solves it in O(n log n) too.)
 *
 * | Approach                                         | Time         | Space |
 * |--------------------------------------------------|--------------|-------|
 * | Brute: all pairs of starts, extend               | O(n^3)/O(n^2)| O(1)  |
 * | Better: DP of the longest common suffix (i, j)   | O(n^2)       | O(n)  |
 * | Optimal: binary search + rolling hash            | O(n log n)   | O(n)  |
 * =====================================================================================
 */
public class Q03_LongestDuplicateSubstring {

    // * APPROACH 1 — brute
    static String brute(String s) {
        String best = "";
        for (int i = 0; i < s.length(); i++)
            for (int j = i + 1; j < s.length(); j++) {
                int k = 0;
                while (j + k < s.length() && s.charAt(i + k) == s.charAt(j + k)) k++;
                if (k > best.length()) best = s.substring(i, i + k);
            }
        return best;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: DP like the longest common substring of s with itself
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "dp[i][j] = the length of the common substring ending at
    // ?   i and j (i < j): dp = dp[i-1][j-1] + 1 on a match. One rolling row. O(n^2)."
    // =================================================================================
    static String better(String s) {
        int n = s.length(), bestLen = 0, bestEnd = 0;
        int[] prev = new int[n + 1];
        for (int i = 1; i <= n; i++) {
            int[] cur = new int[n + 1];
            for (int j = i + 1; j <= n; j++)
                if (s.charAt(i - 1) == s.charAt(j - 1)) {
                    cur[j] = prev[j - 1] + 1;
                    if (cur[j] > bestLen) { bestLen = cur[j]; bestEnd = i; }
                }
            prev = cur;
        }
        return s.substring(bestEnd - bestLen, bestEnd);
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: binary search the length, rolling hash per length
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Precompute prefix hashes once. check(L) slides all windows of length L, mapping
    // ?    hash -> list of starts. On a hash hit, I compare the actual substrings to rule out
    // ?    collisions, and return the start if equal. Binary search the largest L with a
    // ?    duplicate. O(n log n) expected."
    //
    // * DRY RUN ("banana"): L=3 -> "ana" at 1 and 3 -> ok ; L=4 -> anan/nana unique -> fail -> "ana"
    // * COMPLEXITY: Time O(n log n) expected, Space O(n).
    // =================================================================================
    static String optimal(String s) {
        PatternGuide.Hasher h = new PatternGuide.Hasher(s);
        int lo = 1, hi = s.length() - 1, bestStart = -1, bestLen = 0;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            int start = check(s, h, mid);
            if (start >= 0) { bestStart = start; bestLen = mid; lo = mid + 1; }   // try longer
            else hi = mid - 1;
        }
        return bestStart < 0 ? "" : s.substring(bestStart, bestStart + bestLen);
    }

    private static int check(String s, PatternGuide.Hasher h, int L) {
        Map<Long, List<Integer>> seen = new HashMap<>();
        for (int i = 0; i + L <= s.length(); i++) {
            List<Integer> starts = seen.computeIfAbsent(h.hash(i, i + L), k -> new ArrayList<>());
            for (int j : starts) if (s.regionMatches(i, s, j, L)) return i;   // verified duplicate
            starts.add(i);
        }
        return -1;
    }

    public static void main(String[] args) {
        for (String s : new String[]{"banana", "abcd", "aaaaa"})
            System.out.print("[" + brute(s) + "|" + better(s) + "|" + optimal(s) + "] ");   // ana, "", aaaa
        System.out.println();
    }
}
