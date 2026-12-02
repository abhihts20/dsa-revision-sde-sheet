package a2z.m11_slidingwindow;

/**
 * =====================================================================================
 * #283 Number of Substrings Containing All Three Characters
 * https://takeuforward.org/practice/dsa/number-of-substrings-containing-all-three-characters
 * =====================================================================================
 *
 * PROBLEM
 *   s has only 'a', 'b', 'c'. Count substrings containing at least one of each.
 *     "aaacb"  ->  3   ("aaacb", "aacb", "acb")
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression: "Brute: all substrings with a seen-array, O(n^2) (break early: once a
 *    substring from i contains all three, every longer one does too, so add n - j).
 *    Optimal: for each END r, the substrings ending at r that are valid are exactly those
 *    starting at or before min(lastSeen[a], lastSeen[b], lastSeen[c]). Count =
 *    1 + that minimum. O(n)."
 * 2. KEY INSIGHT: "If the window ending at r contains all three, I can extend it LEFT
 *    freely. The latest valid start is the smallest of the three last-seen positions."
 * 3. Approaches at a glance:
 *    | Approach                        | Time   | Space |
 *    |---------------------------------|--------|-------|
 *    | All substrings (early break)    | O(n^2) | O(1)  |
 *    | Last-seen indices per end       | O(n)   | O(1)  |
 * =====================================================================================
 */
public class P283_SubstringsWithAllThreeChars {

    // =================================================================================
    // * APPROACH 1 — BRUTE: all starts, add every extension once valid
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For each start i, I extend j and mark which letters are seen. As soon as all three
    // ?    are seen at j, every substring s[i..j], s[i..j+1], ..., s[i..n-1] is valid, so I
    // ?    add n - j and break. O(n^2) worst case."
    // * DRY RUN ("aaacb"): i=0 -> valid at j=4 -> +1 ; i=1 -> +1 ; i=2 -> +1 ; others none -> 3
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static int countBrute(String s) {
        int n = s.length(), cnt = 0;
        for (int i = 0; i < n; i++) {
            boolean[] seen = new boolean[3];
            for (int j = i; j < n; j++) {
                seen[s.charAt(j) - 'a'] = true;
                if (seen[0] && seen[1] && seen[2]) {
                    cnt += n - j;                    // all extensions are valid too
                    break;
                }
            }
        }
        return cnt;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: count by end position using last-seen indices
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I track the most recent index of 'a', 'b' and 'c'. For each end index r, once all
    // ?    three have appeared, any start from 0 up to the minimum of those three indices
    // ?    gives a substring containing all three. That's min + 1 substrings ending at r, so I
    // ?    add that. One pass, O(n) time, O(1) space."
    //
    // * DRY RUN ("aaacb")
    //   r | ch | last a,b,c   | min | add | total
    //   0 | a  | 0,-1,-1      | -1  |  0  |  0
    //   1 | a  | 1,-1,-1      | -1  |  0  |  0
    //   2 | a  | 2,-1,-1      | -1  |  0  |  0
    //   3 | c  | 2,-1,3       | -1  |  0  |  0
    //   4 | b  | 2,4,3        |  2  |  3  |  3
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static int count(String s) {
        int[] last = {-1, -1, -1};
        int total = 0;
        for (int r = 0; r < s.length(); r++) {
            last[s.charAt(r) - 'a'] = r;
            int minLast = Math.min(last[0], Math.min(last[1], last[2]));
            total += minLast + 1;                    // starts 0..minLast are valid (0 if some char unseen)
        }
        return total;
    }

    public static void main(String[] args) {
        System.out.println(countBrute("aaacb") + " " + count("aaacb"));       // 3 3
        System.out.println(countBrute("abcabc") + " " + count("abcabc"));     // 10 10
    }
}
