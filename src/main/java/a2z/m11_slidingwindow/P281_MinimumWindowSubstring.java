package a2z.m11_slidingwindow;

/**
 * =====================================================================================
 * #281 Minimum Window Substring
 * https://takeuforward.org/practice/dsa/minimum-window-substring-
 * =====================================================================================
 *
 * PROBLEM
 *   Return the SHORTEST substring of s containing every character of t (with
 *   multiplicity), or "" if none exists.
 *     s = "ADOBECODEBANC", t = "ABC"  ->  "BANC"
 *     s = "aaflslflsldkalskaaa", t = "aaa" -> "aaa"
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression: "Brute: every substring, check if it covers t with a count array:
 *    O(n^2 * 256) or O(n^2) with incremental counts. Optimal: variable sliding window:
 *    expand r until the window covers t, then shrink l as far as it still covers t,
 *    recording the minimum. O(n + m)."
 * 2. KEY BOOKKEEPING: "need[c] = how many more c's the window still needs (starts as the
 *    count in t). 'missing' = total characters still needed. Adding s[r]: if need[c] > 0
 *    it was useful, so missing--; need[c]-- either way (it can go negative = surplus).
 *    Window covers t iff missing == 0. Removing s[l]: need[c]++; if need[c] > 0 it was
 *    needed, so missing++."
 * 3. Approaches at a glance:
 *    | Approach                     | Time        | Space |
 *    |------------------------------|-------------|-------|
 *    | All starts, extend & check   | O(n^2)      | O(256)|
 *    | Sliding window + need[]      | O(n + m)    | O(256)|
 * =====================================================================================
 */
public class P281_MinimumWindowSubstring {

    // =================================================================================
    // * APPROACH 1 — BRUTE: every start, extend until it covers t
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For each start i, I copy the need-counts of t and extend j, decrementing counts
    // ?    and a 'missing' counter. As soon as missing is 0, s[i..j] is the shortest valid
    // ?    window starting at i, so I compare it with the best and move to the next start.
    // ?    O(n^2)."
    // * COMPLEXITY: Time O(n^2), Space O(256).
    // =================================================================================
    static String minWindowBrute(String s, String t) {
        int[] base = new int[256];
        for (char c : t.toCharArray()) base[c]++;
        int bestLen = Integer.MAX_VALUE, bestStart = -1;
        for (int i = 0; i < s.length(); i++) {
            int[] need = base.clone();
            int missing = t.length();
            for (int j = i; j < s.length(); j++) {
                if (need[s.charAt(j)]-- > 0) missing--;
                if (missing == 0) {
                    if (j - i + 1 < bestLen) { bestLen = j - i + 1; bestStart = i; }
                    break;                           // longer windows from i can't be better
                }
            }
        }
        return bestStart == -1 ? "" : s.substring(bestStart, bestStart + bestLen);
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: expand / shrink sliding window
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I keep need[c], how many more of character c the window needs, initialised from
    // ?    t, and 'missing', the total still needed. I expand r: if need[s[r]] was positive,
    // ?    this character fills a requirement, so missing decreases; I decrement need either
    // ?    way. When missing hits 0, the window covers t, so I try to shrink: record the
    // ?    window if it's the smallest so far, then remove s[l]. Incrementing need[s[l]]
    // ?    back to positive means I just lost a required character, so missing increases and
    // ?    I go back to expanding. Each pointer moves at most n times: O(n + m)."
    //
    // * DRY RUN (s = "ADOBECODEBANC", t = "ABC")   need A1 B1 C1, missing 3
    //   r=0..5 "ADOBEC": A, B, C each fill a need -> missing 0
    //      shrink: record [0..5] len 6 ; drop A -> need A = 1 -> missing 1 (l = 1)
    //   r=6..10 "ODEBA": the second B is surplus (need B -> -1) ; A fills -> missing 0
    //      shrink: [1..10]..[5..10] all len >= 6 (no improvement) ; dropping D,O,B,E keeps
    //      coverage (B goes -1 -> 0) ; dropping C -> missing 1 (l = 6)
    //   r=11..12 "NC": C fills -> missing 0
    //      shrink: [6..12] 7, [7..12] 6, [8..12] 5, [9..12] "BANC" 4 <- best ;
    //      dropping B -> missing 1 -> stop
    //   answer "BANC"
    //
    // * COMPLEXITY: Time O(n + m), Space O(256).
    // =================================================================================
    static String minWindow(String s, String t) {
        int[] need = new int[256];
        for (char c : t.toCharArray()) need[c]++;
        int missing = t.length(), l = 0, bestLen = Integer.MAX_VALUE, bestStart = 0;
        for (int r = 0; r < s.length(); r++) {
            if (need[s.charAt(r)]-- > 0) missing--;  // s[r] satisfied a requirement
            while (missing == 0) {                   // window covers t -> shrink
                if (r - l + 1 < bestLen) { bestLen = r - l + 1; bestStart = l; }
                if (++need[s.charAt(l++)] > 0) missing++;   // lost a required char
            }
        }
        return bestLen == Integer.MAX_VALUE ? "" : s.substring(bestStart, bestStart + bestLen);
    }

    public static void main(String[] args) {
        System.out.println(minWindowBrute("ADOBECODEBANC", "ABC") + " " + minWindow("ADOBECODEBANC", "ABC"));   // BANC BANC
        System.out.println(minWindow("aaflslflsldkalskaaa", "aaa") + " '" + minWindow("a", "aa") + "'");        // aaa ''
    }
}
