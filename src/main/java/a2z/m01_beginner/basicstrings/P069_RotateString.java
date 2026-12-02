package a2z.m01_beginner.basicstrings;

/**
 * =====================================================================================
 * #69 Rotate String
 * https://takeuforward.org/practice/dsa/rotate-string
 * =====================================================================================
 *
 * PROBLEM
 *   Return true if s can become goal after some number of left shifts (moving the first
 *   character to the end).
 *     "waterbottle", "erbottlewat" -> true
 *     "abcde", "abced"             -> false
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying: "Lengths must match. Empty strings -> true?"
 * 2. Progression: "Try all n rotations: O(n^2). Observe that every rotation of s is a
 *    substring of s + s, so a substring search is enough. With KMP that's
 *    guaranteed O(n)."
 * 3. KEY INSIGHT: "s + s contains every rotation of s as a contiguous window of length
 *    n. 'abcd' + 'abcd' = 'abcdabcd' contains 'bcda', 'cdab', 'dabc'."
 * 4. Approaches at a glance:
 *    | Approach                    | Time              | Space |
 *    |-----------------------------|-------------------|-------|
 *    | All rotations               | O(n^2)            | O(n)  |
 *    | (s + s).contains(goal)      | O(n^2) worst*     | O(n)  |  (*fast in practice)
 *    | KMP on s + s                | O(n)              | O(n)  |
 * =====================================================================================
 */
public class P069_RotateString {

    // =================================================================================
    // * APPROACH 1 — BRUTE: build every rotation
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "There are only n distinct rotations. Rotation k is s.substring(k) followed by
    // ?    s.substring(0, k). I build each one and compare with goal. Each build and
    // ?    compare is O(n), so O(n^2) total."
    //
    // * DRY RUN ("abcde" vs "cdeab"): k=0 abcde ✗, k=1 bcdea ✗, k=2 cdeab ✓
    // * COMPLEXITY: Time O(n^2), Space O(n).
    // =================================================================================
    static boolean rotateBrute(String s, String goal) {
        if (s.length() != goal.length()) return false;
        if (s.isEmpty()) return true;
        for (int k = 0; k < s.length(); k++) {
            String rotated = s.substring(k) + s.substring(0, k);  // left-rotate by k
            if (rotated.equals(goal)) return true;
        }
        return false;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: goal must be a substring of s + s
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Concatenating s with itself lays out every rotation as a window of length n. So
    // ?    goal is a rotation of s iff the lengths match and goal appears inside s + s.
    // ?    It's a one-liner with contains, which is fast in practice but not guaranteed
    // ?    linear."
    //
    // * DRY RUN: "waterbottle" + "waterbottle" = "waterbottlewaterbottle" contains "erbottlewat" ✓
    // * COMPLEXITY: Time O(n*m) worst for naive search, Space O(n).
    // =================================================================================
    static boolean rotateConcat(String s, String goal) {
        return s.length() == goal.length() && (s + s).contains(goal);
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: KMP search for goal inside s + s
    // =================================================================================
    // ? INTUITION
    // ?   KMP never re-reads text characters. On a mismatch, the LPS array (longest proper
    // ?   prefix that is also a suffix) says how far the pattern can safely shift.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "To guarantee linear time I search with KMP. First I build the LPS array for
    // ?    goal: lps[i] is the length of the longest proper prefix of goal[0..i] that's
    // ?    also its suffix. Then I scan the text s + s. On a match both pointers advance.
    // ?    On a mismatch I fall back in the pattern using lps instead of moving back in the
    // ?    text. If the pattern pointer reaches m, goal was found. O(n) time and O(n) space."
    //
    // * DRY RUN (LPS of "aabaa"): [0,1,0,1,2]
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static boolean rotateKmp(String s, String goal) {
        if (s.length() != goal.length()) return false;
        if (s.isEmpty()) return true;
        int m = goal.length();
        int[] lps = new int[m];
        for (int i = 1, len = 0; i < m; ) {          // build LPS for the pattern
            if (goal.charAt(i) == goal.charAt(len)) {
                lps[i++] = ++len;                    // extend current border
            } else if (len > 0) {
                len = lps[len - 1];                  // try a shorter border
            } else {
                lps[i++] = 0;
            }
        }
        String text = s + s;
        for (int i = 0, j = 0; i < text.length(); ) {   // KMP scan
            if (text.charAt(i) == goal.charAt(j)) {
                i++;
                j++;
                if (j == m) return true;             // full pattern matched
            } else if (j > 0) {
                j = lps[j - 1];                      // shift pattern, keep text pointer
            } else {
                i++;
            }
        }
        return false;
    }

    public static void main(String[] args) {
        System.out.println("Brute : " + rotateBrute("waterbottle", "erbottlewat"));  // true
        System.out.println("Concat: " + rotateConcat("waterbottle", "erbottlewat")); // true
        System.out.println("KMP   : " + rotateKmp("waterbottle", "erbottlewat"));    // true
        System.out.println("KMP   : " + rotateKmp("abcde", "abced"));                // false
    }
}
