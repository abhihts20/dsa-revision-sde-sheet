package a2z.m11_slidingwindow;

/**
 * =====================================================================================
 * #280 Longest Repeating Character Replacement
 * https://takeuforward.org/practice/dsa/longest-repeating-character-replacement
 * =====================================================================================
 *
 * PROBLEM
 *   Change up to k characters of s (uppercase) to any letter. Return the length of the
 *   longest substring of ONE repeated letter achievable.
 *     s = "AABABBA", k = 1  ->  4   ("AABA" -> "AAAA" or "ABBB" -> "BBBB")
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. KEY INSIGHT: "A window can be made uniform iff
 *        (window length) - (count of its most frequent letter) <= k
 *    because we keep the majority letter and replace everything else."
 * 2. Progression: "Brute: all substrings with a frequency array, O(26 n^2) or O(n^2).
 *    Sliding window with a while-shrink, recomputing maxFreq: O(26 n). Optimal: never
 *    decrease maxFreq and shrink by at most one: O(n)."
 * 3. Why a stale (too-large) maxFreq is fine in the optimal: "The answer only grows when a
 *    window has a NEW higher maxFreq. A stale maxFreq just keeps the window at the best
 *    size found so far and never produces a wrong larger answer."
 * 4. Approaches at a glance:
 *    | Approach                           | Time       | Space |
 *    |------------------------------------|------------|-------|
 *    | All starts + freq array            | O(n^2)     | O(26) |
 *    | Window, while-shrink, recompute max| O(26 n)    | O(26) |
 *    | Window, if-shrink, monotone max    | O(n)       | O(26) |
 * =====================================================================================
 */
public class P280_LongestRepeatingCharReplacement {

    // =================================================================================
    // * APPROACH 1 — BRUTE: every start, extend while replacements needed <= k
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For each start, I extend right while tracking letter counts and the max count. The
    // ?    replacements needed is length - maxCount; while that's at most k I record the
    // ?    length, and once it exceeds k I stop. O(n^2)."
    // * COMPLEXITY: Time O(n^2), Space O(26).
    // =================================================================================
    static int characterReplacementBrute(String s, int k) {
        int best = 0;
        for (int i = 0; i < s.length(); i++) {
            int[] f = new int[26];
            int maxF = 0;
            for (int j = i; j < s.length(); j++) {
                maxF = Math.max(maxF, ++f[s.charAt(j) - 'A']);
                if ((j - i + 1) - maxF > k) break;   // too many replacements needed
                best = Math.max(best, j - i + 1);
            }
        }
        return best;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: sliding window, shrink with while, recompute max frequency
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I keep a window with letter counts. After adding s[r], while length - maxFreq > k,
    // ?    I remove s[l] and recompute maxFreq over the 26 counts. Then the window is valid.
    // ?    O(26 n)."
    // * COMPLEXITY: Time O(26 n), Space O(26).
    // =================================================================================
    static int characterReplacementWindow(String s, int k) {
        int[] f = new int[26];
        int l = 0, best = 0, maxF = 0;
        for (int r = 0; r < s.length(); r++) {
            maxF = Math.max(maxF, ++f[s.charAt(r) - 'A']);
            while ((r - l + 1) - maxF > k) {
                f[s.charAt(l++) - 'A']--;
                maxF = 0;
                for (int c : f) maxF = Math.max(maxF, c);   // exact max of the shrunk window
            }
            best = Math.max(best, r - l + 1);
        }
        return best;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: maxFreq never decreases, shrink by at most one
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Key trick: the answer can only improve if some window has a larger maxFreq than
    // ?    ever before. So I keep maxFreq as the best ever seen and never decrease it. When
    // ?    length - maxFreq > k, I move l by one, which slides the window and keeps its size.
    // ?    The window size only grows when a genuinely better maxFreq appears. Each step is
    // ?    O(1): O(n) total."
    //
    // * DRY RUN ("AABABBA", k = 1)
    //   r | ch | counts A/B | maxF | len - maxF | action      | best
    //   0 | A  | 1/0        |  1   |   0        |             |  1
    //   1 | A  | 2/0        |  2   |   0        |             |  2
    //   2 | B  | 2/1        |  2   |   1        |             |  3
    //   3 | A  | 3/1        |  3   |   1        |             |  4
    //   4 | B  | 3/2        |  3   |   2 > 1    | drop A, l=1 |  4
    //   5 | B  | 2/3        |  3   |   2 > 1    | drop A, l=2 |  4
    //   6 | A  | 2/3        |  3   |   2 > 1    | drop B, l=3 |  4
    //
    // * COMPLEXITY: Time O(n), Space O(26).
    // =================================================================================
    static int characterReplacement(String s, int k) {
        int[] f = new int[26];
        int l = 0, best = 0, maxF = 0;
        for (int r = 0; r < s.length(); r++) {
            maxF = Math.max(maxF, ++f[s.charAt(r) - 'A']);   // never decreases
            if ((r - l + 1) - maxF > k) {
                f[s.charAt(l++) - 'A']--;            // slide window by one
            }
            best = Math.max(best, r - l + 1);
        }
        return best;
    }

    public static void main(String[] args) {
        System.out.println(characterReplacementBrute("AABABBA", 1) + " " + characterReplacementWindow("AABABBA", 1)
                + " " + characterReplacement("AABABBA", 1));   // 4 4 4
        System.out.println(characterReplacement("ABAB", 2));   // 4
    }
}
