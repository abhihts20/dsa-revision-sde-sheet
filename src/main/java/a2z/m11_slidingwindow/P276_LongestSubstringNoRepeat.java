package a2z.m11_slidingwindow;

import java.util.Arrays;

/**
 * =====================================================================================
 * #276 Longest Substring Without Repeating Characters
 * https://takeuforward.org/practice/dsa/longest-substring-without-repeating-characters
 * =====================================================================================
 *
 * PROBLEM
 *   Length of the longest substring with all distinct characters.
 *     "pwwkew"  ->  3   ("wke")
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression: "Brute: for each start, extend while no repeats (hash of seen chars),
 *    O(n^2). Sliding window with a set, shrinking one by one: O(2n). Optimal: store the
 *    LAST INDEX of each character and JUMP l past the previous occurrence: O(n), each
 *    pointer moves forward only."
 * 2. KEY INSIGHT: "When s[r] was last seen at index p inside the window, every window
 *    starting at or before p contains the duplicate, so l can jump straight to p + 1."
 *    Important: l = max(l, p + 1), never move l backward (p may be left of the window).
 * 3. Approaches at a glance:
 *    | Approach                         | Time   | Space |
 *    |----------------------------------|--------|-------|
 *    | All starts, extend with a set    | O(n^2) | O(256)|
 *    | Window + last-index jump         | O(n)   | O(256)|
 * =====================================================================================
 */
public class P276_LongestSubstringNoRepeat {

    // =================================================================================
    // * APPROACH 1 — BRUTE: from each start, extend until a repeat
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For every start index, I extend to the right with a seen-array of 256 booleans and
    // ?    stop at the first repeated character, recording the length. O(n^2) time."
    //
    // * DRY RUN ("pwwkew"): start 0: "pw" (w repeats) 2 ; start 2: "wke" 3 ; ... -> 3
    // * COMPLEXITY: Time O(n^2), Space O(256).
    // =================================================================================
    static int lengthBrute(String s) {
        int best = 0;
        for (int i = 0; i < s.length(); i++) {
            boolean[] seen = new boolean[256];
            for (int j = i; j < s.length(); j++) {
                char c = s.charAt(j);
                if (seen[c]) break;                  // repeat -> window from i ends here
                seen[c] = true;
                best = Math.max(best, j - i + 1);
            }
        }
        return best;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: sliding window with last-seen indices
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I keep a window [l, r] with no repeats and an array storing the last index of each
    // ?    character. For each r, if s[r] was seen at index p and p >= l, it's inside the
    // ?    window, so I move l to p + 1, skipping straight past the duplicate. Then I update
    // ?    last[s[r]] = r and the answer with r - l + 1. Each index is processed once:
    // ?    O(n) time, O(256) space."
    //
    // * DRY RUN ("pwwkew")
    //   r | ch | last[ch] | l after | window | len | best
    //   0 | p  |   -1     |   0     | p      |  1  |  1
    //   1 | w  |   -1     |   0     | pw     |  2  |  2
    //   2 | w  |    1     |   2     | w      |  1  |  2
    //   3 | k  |   -1     |   2     | wk     |  2  |  2
    //   4 | e  |   -1     |   2     | wke    |  3  |  3
    //   5 | w  |    2     |   3     | kew    |  3  |  3
    //
    // * COMPLEXITY: Time O(n), Space O(256).
    // =================================================================================
    static int lengthOfLongestSubstring(String s) {
        int[] last = new int[256];
        Arrays.fill(last, -1);
        int l = 0, best = 0;
        for (int r = 0; r < s.length(); r++) {
            char c = s.charAt(r);
            if (last[c] >= l) l = last[c] + 1;       // duplicate inside window -> jump past it
            last[c] = r;
            best = Math.max(best, r - l + 1);
        }
        return best;
    }

    public static void main(String[] args) {
        for (String s : new String[]{"pwwkew", "abcabcbb", "bbbbb", "abba", ""}) {
            System.out.println("'" + s + "' -> " + lengthBrute(s) + " " + lengthOfLongestSubstring(s));
        }
    }
}
