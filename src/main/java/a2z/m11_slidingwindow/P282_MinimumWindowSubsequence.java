package a2z.m11_slidingwindow;

/**
 * =====================================================================================
 * #282 Minimum Window Subsequence
 * https://takeuforward.org/practice/dsa/minimum-window-subsequence
 * =====================================================================================
 *
 * PROBLEM
 *   Return the shortest substring of s1 in which s2 appears as a SUBSEQUENCE (leftmost on
 *   ties), or "" if none.
 *     s1 = "xaybzcab", s2 = "abc"  ->  "aybzc"
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Difference from #281: ORDER matters (subsequence), so counting characters isn't enough.
 * 2. Progression:
 *    - Brute: from every start i where s1[i] == s2[0], walk forward matching s2 greedily;
 *      the end of the match gives the shortest window starting at i. O(n^2).
 *    - Optimal two-pointer (forward + backward): scan forward to find an END where all of
 *      s2 is matched, then walk BACKWARD from that end matching s2 in reverse to find the
 *      latest possible START. That gives the tightest window ending there. Resume from
 *      start + 1. O(n * m) worst case, very fast in practice.
 *    - DP alternative: dp[i][j] = start index of the best window for s2[0..j] ending at
 *      s1[i], O(n * m).
 * 3. Approaches at a glance:
 *    | Approach                      | Time      | Space |
 *    |-------------------------------|-----------|-------|
 *    | Greedy match from each start  | O(n^2)    | O(1)  |
 *    | Forward + backward two-pointer| O(n * m)  | O(1)  |
 * =====================================================================================
 */
public class P282_MinimumWindowSubsequence {

    // =================================================================================
    // * APPROACH 1 — BRUTE: greedy forward match from every possible start
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For each index i where s1[i] equals the first character of s2, I walk forward,
    // ?    matching s2's characters greedily. The earliest index where the whole of s2 is
    // ?    matched gives the shortest window starting at i. I keep the shortest, preferring
    // ?    the leftmost on ties. O(n^2)."
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static String minWindowBrute(String s1, String s2) {
        int bestLen = Integer.MAX_VALUE, bestStart = -1;
        for (int i = 0; i < s1.length(); i++) {
            if (s1.charAt(i) != s2.charAt(0)) continue;
            int k = 0, j = i;
            while (j < s1.length() && k < s2.length()) {
                if (s1.charAt(j) == s2.charAt(k)) k++;
                j++;
            }
            if (k == s2.length() && j - i < bestLen) {   // window s1[i..j-1]
                bestLen = j - i;
                bestStart = i;
            }
        }
        return bestStart == -1 ? "" : s1.substring(bestStart, bestStart + bestLen);
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: forward scan to an end, backward scan to the tightest start
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I scan s1 forward with pointer i and match s2 with pointer j. When j reaches the
    // ?    end of s2, i is a window end. Then I walk backward from that end, matching s2 from
    // ?    its last character to its first; where I finish is the latest start that still
    // ?    contains s2 as a subsequence, the tightest window for this end. I record it if
    // ?    it's shorter, then restart the forward scan from start + 1, so overlapping windows
    // ?    are still considered. Worst case O(n * m)."
    //
    // * DRY RUN (s1 = "xaybzcab", s2 = "abc")
    //   forward from 0: a(1) b(3) c(5) -> end = 5
    //   backward from 5: c(5) b(3) a(1) -> start = 1 -> window [1..5] "aybzc" (len 5)
    //   restart at 2: forward: a(6) b(7) -> c not found -> stop
    //   -> "aybzc"
    //
    // * COMPLEXITY: Time O(n * m) worst, Space O(1).
    // =================================================================================
    static String minWindow(String s1, String s2) {
        int n = s1.length(), m = s2.length();
        int bestLen = Integer.MAX_VALUE, bestStart = -1;
        int i = 0;
        while (i < n) {
            int j = 0;
            while (i < n) {                          // forward: find an end covering s2
                if (s1.charAt(i) == s2.charAt(j)) {
                    j++;
                    if (j == m) break;
                }
                i++;
            }
            if (i == n) break;                       // no more complete matches
            int end = i;
            j = m - 1;
            while (j >= 0) {                         // backward: tightest start for this end
                if (s1.charAt(i) == s2.charAt(j)) j--;
                i--;
            }
            int start = i + 1;
            if (end - start + 1 < bestLen) {         // strict < keeps the leftmost on ties
                bestLen = end - start + 1;
                bestStart = start;
            }
            i = start + 1;                           // continue after this start
        }
        return bestStart == -1 ? "" : s1.substring(bestStart, bestStart + bestLen);
    }

    public static void main(String[] args) {
        System.out.println(minWindowBrute("xaybzcab", "abc") + " " + minWindow("xaybzcab", "abc"));       // aybzc aybzc
        System.out.println(minWindowBrute("abcdebdde", "bde") + " " + minWindow("abcdebdde", "bde"));     // bcde bcde
    }
}
