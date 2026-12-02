package a2z.m06_strings;

/**
 * =====================================================================================
 * #164 Remove Outermost Parentheses
 * https://takeuforward.org/practice/dsa/remove-outermost-parentheses
 * =====================================================================================
 *
 * PROBLEM
 *   Given a valid parentheses string, split it into PRIMITIVE valid parts (non-empty,
 *   can't be split further) and remove the outermost pair of each part.
 *     Input : "(()())(())"
 *     Parts : "(()())" + "(())"
 *     Output: "()()" + "()" = "()()()"
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. KEY INSIGHT: "Track depth = number of currently open '('. A '(' that raises depth
 *    0 -> 1 is the OUTERMOST opener of a primitive part; a ')' that drops depth 1 -> 0
 *    is its outermost closer. Skip those two and keep everything else."
 * 2. Progression: "Explicitly find primitive boundaries and slice each (two passes),
 *    or do it in one pass with a depth counter. A stack also works but isn't needed:
 *    the counter is the stack's size."
 * 3. Approaches at a glance:
 *    | Approach                         | Time | Space       |
 *    |----------------------------------|------|-------------|
 *    | Split into primitives + slice    | O(n) | O(n)        |
 *    | One pass with depth counter      | O(n) | O(1) extra  |
 * =====================================================================================
 */
public class P164_RemoveOutermostParentheses {

    // =================================================================================
    // * APPROACH 1 — Find each primitive's boundaries, append its inside
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I scan with a balance counter. Each time the balance returns to zero, I've found
    // ?    a complete primitive from 'start' to i. I append the substring without its first
    // ?    and last characters, then set start = i + 1. O(n) time."
    //
    // * DRY RUN ("(()())(())")
    //   balance hits 0 at i=5 -> primitive [0..5] "(()())" -> append "()()"
    //   balance hits 0 at i=9 -> primitive [6..9] "(())"   -> append "()"
    //   -> "()()()"
    //
    // * COMPLEXITY: Time O(n), Space O(n) for the result.
    // =================================================================================
    static String removeOuterSplit(String s) {
        StringBuilder res = new StringBuilder();
        int balance = 0, start = 0;
        for (int i = 0; i < s.length(); i++) {
            balance += s.charAt(i) == '(' ? 1 : -1;
            if (balance == 0) {                      // primitive s[start..i] complete
                res.append(s, start + 1, i);         // drop its first and last char
                start = i + 1;
            }
        }
        return res.toString();
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: one pass with a depth counter
    // =================================================================================
    // ? INTUITION
    // ?   For '(' : append it only if depth > 0 BEFORE incrementing (not the outermost).
    // ?   For ')' : decrement first, then append only if depth > 0 (not the outermost).
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I keep a depth counter. For an opening bracket, if depth is already positive,
    // ?    it's an inner bracket, so I keep it; then I increment depth. For a closing
    // ?    bracket, I decrement depth first, and if it's still positive it's inner, so I
    // ?    keep it. The brackets that take depth from 0 to 1 and from 1 to 0 are exactly
    // ?    the outermost ones, and they're skipped. One pass, O(n) time, O(1) extra space
    // ?    besides the output."
    //
    // * DRY RUN ("(()())(())")
    //   i ch | depth before | keep? | depth after | result
    //   0 (  |      0       |  no   |     1       | ""
    //   1 (  |      1       |  yes  |     2       | "("
    //   2 )  |      2       | 1>0 yes |   1       | "()"
    //   3 (  |      1       |  yes  |     2       | "()("
    //   4 )  |      2       |  yes  |     1       | "()()"
    //   5 )  |      1       | 0 no  |     0       | "()()"
    //   6 (  |      0       |  no   |     1       |
    //   7 (  |      1       |  yes  |     2       | "()()("
    //   8 )  |      2       |  yes  |     1       | "()()()"
    //   9 )  |      1       |  no   |     0       | "()()()"
    //
    // * COMPLEXITY: Time O(n), Space O(1) extra.
    // =================================================================================
    static String removeOuter(String s) {
        StringBuilder res = new StringBuilder();
        int depth = 0;
        for (char ch : s.toCharArray()) {
            if (ch == '(') {
                if (depth > 0) res.append(ch);       // not the outermost opener
                depth++;
            } else {
                depth--;
                if (depth > 0) res.append(ch);       // not the outermost closer
            }
        }
        return res.toString();
    }

    public static void main(String[] args) {
        System.out.println("Split : " + removeOuterSplit("(()())(())"));        // ()()()
        System.out.println("Depth : " + removeOuter("(()())(())") + " | " + removeOuter("()()")); // ()()() | (empty)
    }
}
