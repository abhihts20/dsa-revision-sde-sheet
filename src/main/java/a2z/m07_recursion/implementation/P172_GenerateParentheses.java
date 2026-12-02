package a2z.m07_recursion.implementation;

import java.util.ArrayList;
import java.util.List;

/**
 * =====================================================================================
 * #172 Generate Parentheses
 * https://takeuforward.org/practice/dsa/generate-parentheses
 * =====================================================================================
 *
 * PROBLEM
 *   Return all strings of n pairs of well-formed parentheses.
 *     Input : n = 2  ->  Output: ["(())", "()()"]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression:
 *    "Brute: generate all 2^(2n) strings of '(' and ')' and keep the valid ones.
 *     Optimal: backtracking that never builds an invalid prefix. Add '(' if open < n,
 *     and ')' only if close < open."
 * 2. KEY INSIGHT: "A prefix can still be completed to a valid string iff
 *    #close <= #open <= n at every point. Enforcing that while building means every
 *    leaf of the recursion is a valid answer, with no wasted work."
 * 3. Complexity: the number of answers is the n-th Catalan number C(n) ~ 4^n / (n^1.5),
 *    each of length 2n. So the optimal is O(C(n) * n).
 * 4. Approaches at a glance:
 *    | Approach                    | Time               | Space (stack) |
 *    |-----------------------------|--------------------|---------------|
 *    | All 2^(2n) strings + check  | O(2^(2n) * n)      | O(n)          |
 *    | Backtracking with counts    | O(Catalan(n) * n)  | O(n)          |
 * =====================================================================================
 */
public class P172_GenerateParentheses {

    // =================================================================================
    // * APPROACH 1 — BRUTE: generate every string, filter valid ones
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Each of the 2n positions can be '(' or ')', so recursively I can generate all
    // ?    2^(2n) strings and check each with a balance counter. Most are invalid, so that's
    // ?    a lot of wasted work: O(2^(2n) * n)."
    // * COMPLEXITY: Time O(2^(2n) * n), Space O(n) recursion.
    // =================================================================================
    static List<String> generateBrute(int n) {
        List<String> res = new ArrayList<>();
        buildAll(new char[2 * n], 0, res);
        return res;
    }

    private static void buildAll(char[] cur, int pos, List<String> res) {
        if (pos == cur.length) {
            if (valid(cur)) res.add(new String(cur));
            return;
        }
        cur[pos] = '(';
        buildAll(cur, pos + 1, res);
        cur[pos] = ')';
        buildAll(cur, pos + 1, res);
    }

    private static boolean valid(char[] s) {
        int bal = 0;
        for (char c : s) {
            bal += c == '(' ? 1 : -1;
            if (bal < 0) return false;               // closed more than opened
        }
        return bal == 0;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: backtracking with open/close counts
    // =================================================================================
    // ? INTUITION
    // ?   State = (current string, open used, close used). Two choices:
    // ?     - add '(' if open < n
    // ?     - add ')' if close < open  (there's an unmatched '(' to close)
    // ?   When the length is 2n, the string is valid by construction.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I build the string one character at a time and only make choices that keep it
    // ?    valid. I can add an opening bracket if I've used fewer than n, and a closing
    // ?    bracket only if there are more opens than closes so far. When the string reaches
    // ?    length 2n, it's guaranteed well-formed, so I add it. Every path leads to a valid
    // ?    answer, so the work is proportional to the output: Catalan(n) strings of length
    // ?    2n."
    //
    // * DRY RUN (n = 2) — recursion tree (open, close)
    //   "" (0,0)
    //    └─ "(" (1,0)
    //        ├─ "((" (2,0) ── "(()" (2,1) ── "(())" ✓
    //        └─ "()" (1,1) ── "()(" (2,1) ── "()()" ✓
    //
    // * COMPLEXITY: Time O(Catalan(n) * n), Space O(n) recursion (+ output).
    // =================================================================================
    static List<String> generate(int n) {
        List<String> res = new ArrayList<>();
        backtrack(new StringBuilder(), 0, 0, n, res);
        return res;
    }

    private static void backtrack(StringBuilder cur, int open, int close, int n, List<String> res) {
        if (cur.length() == 2 * n) {                 // complete & valid by construction
            res.add(cur.toString());
            return;
        }
        if (open < n) {                              // can still open
            cur.append('(');
            backtrack(cur, open + 1, close, n, res);
            cur.deleteCharAt(cur.length() - 1);      // undo (backtrack)
        }
        if (close < open) {                          // there is something to close
            cur.append(')');
            backtrack(cur, open, close + 1, n, res);
            cur.deleteCharAt(cur.length() - 1);
        }
    }

    public static void main(String[] args) {
        System.out.println("Brute    : " + generateBrute(2)); // [(()), ()()]
        System.out.println("Backtrack: " + generate(2));      // [(()), ()()]
        System.out.println("n=3      : " + generate(3));      // 5 strings
    }
}
