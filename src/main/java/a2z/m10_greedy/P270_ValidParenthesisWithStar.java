package a2z.m10_greedy;

/**
 * =====================================================================================
 * #270 Valid Paranthesis Checker (with '*')
 * https://takeuforward.org/practice/dsa/valid-paranthesis-checker
 * =====================================================================================
 *
 * PROBLEM
 *   s has '(', ')' and '*', where '*' can be '(', ')' or empty. Return true if some
 *   interpretation is a valid parentheses string.
 *     "(*)" -> true ; "(*))" -> true ; ")(" -> false
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression:
 *    - Recursion: try all 3 choices per '*' while tracking the open count: O(3^n).
 *    - Memoise on (index, openCount): O(n^2) time and space.
 *    - Optimal greedy: track the RANGE [minOpen, maxOpen] of possible open counts: O(n),
 *      O(1).
 * 2. KEY INSIGHT (greedy): "I don't need to know the exact choice for each '*'. I only
 *    need the set of possible balances, which is always a contiguous range.
 *      '(' -> both +1 ; ')' -> both -1 ; '*' -> min-1, max+1.
 *    If max < 0, too many ')' even in the best case -> false.
 *    Clamp min at 0 (a balance can't go negative; choose differently).
 *    Valid at the end iff min == 0 (balance 0 is achievable)."
 * 3. Approaches at a glance:
 *    | Approach                  | Time    | Space   |
 *    |---------------------------|---------|---------|
 *    | Recursion (3 choices)     | O(3^n)  | O(n)    |
 *    | Memoised recursion        | O(n^2)  | O(n^2)  |
 *    | Greedy min/max open range | O(n)    | O(1)    |
 * =====================================================================================
 */
public class P270_ValidParenthesisWithStar {

    // =================================================================================
    // * APPROACH 1 — BRUTE: recursion over all '*' interpretations
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I process characters left to right with the current open count. '(' adds one,
    // ?    ')' subtracts one, and '*' branches three ways. If the count ever goes negative,
    // ?    that branch fails. At the end the count must be zero. O(3^n) without memoisation."
    // * COMPLEXITY: Time O(3^n), Space O(n).
    // =================================================================================
    static boolean checkRecursive(String s) {
        return rec(s, 0, 0);
    }

    private static boolean rec(String s, int i, int open) {
        if (open < 0) return false;                  // more ')' than '(' so far
        if (i == s.length()) return open == 0;
        char c = s.charAt(i);
        if (c == '(') return rec(s, i + 1, open + 1);
        if (c == ')') return rec(s, i + 1, open - 1);
        return rec(s, i + 1, open + 1) || rec(s, i + 1, open - 1) || rec(s, i + 1, open);   // '*'
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: memoise on (index, open)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The recursion's state is just (index, open count), and open is at most n, so
    // ?    memoising gives O(n^2) time and space."
    // * COMPLEXITY: Time O(n^2), Space O(n^2).
    // =================================================================================
    static boolean checkMemo(String s) {
        Boolean[][] memo = new Boolean[s.length() + 1][s.length() + 1];
        return memo(s, 0, 0, memo);
    }

    private static boolean memo(String s, int i, int open, Boolean[][] dp) {
        if (open < 0 || open > s.length()) return false;
        if (i == s.length()) return open == 0;
        if (dp[i][open] != null) return dp[i][open];
        char c = s.charAt(i);
        boolean r;
        if (c == '(') r = memo(s, i + 1, open + 1, dp);
        else if (c == ')') r = memo(s, i + 1, open - 1, dp);
        else r = memo(s, i + 1, open + 1, dp) || memo(s, i + 1, open - 1, dp) || memo(s, i + 1, open, dp);
        return dp[i][open] = r;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: greedy range of possible open counts
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Rather than tracking every choice, I track the minimum and maximum possible number
    // ?    of unmatched '(' so far. An open bracket raises both; a close bracket lowers both;
    // ?    a star could be any of the three, so it lowers min and raises max. If max ever
    // ?    drops below zero, even treating every star as '(' can't save it, so false. Min
    // ?    can't usefully go below zero, so I clamp it at 0. At the end, if min is 0, a
    // ?    balanced interpretation exists. One pass, O(1) space."
    //
    // * DRY RUN ("(*))")
    //   ch | min | max
    //   (  |  1  |  1
    //   *  |  0  |  2
    //   )  |  0 (clamped from -1) |  1
    //   )  |  0 (clamped)         |  0
    //   end: min == 0 -> true
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static boolean checkValidString(String s) {
        int min = 0, max = 0;
        for (char c : s.toCharArray()) {
            if (c == '(') { min++; max++; }
            else if (c == ')') { min--; max--; }
            else { min--; max++; }                   // '*' could be ')', '(' or empty
            if (max < 0) return false;               // too many ')' in every interpretation
            if (min < 0) min = 0;                    // balance can't be negative; adjust choice
        }
        return min == 0;
    }

    public static void main(String[] args) {
        for (String s : new String[]{"(*)", "(*))", ")(", "(((**", "((*"}) {
            System.out.println(s + " -> " + checkRecursive(s) + " " + checkMemo(s) + " " + checkValidString(s));
        }
    }
}
