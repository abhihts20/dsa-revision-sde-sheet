package a2z.m19_stringsadvanced;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * =====================================================================================
 * #499 Minimum number of bracket reversals to make an expression balanced
 * https://takeuforward.org/practice/dsa/minimum-number-of-bracket-reversals-to-make-an-expression-balanced
 * =====================================================================================
 *
 * PROBLEM
 *   Minimum flips ('(' <-> ')') to balance the string, or -1.
 *     ")(((("  ->  -1   (odd length)        "))((" -> 2      ")(" -> 2
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "Odd length is impossible, so -1. Otherwise cancel all matched pairs (stack or counter).
 *  What remains looks like ')))...(((': c closes then o opens. Each pair of '))' needs
 *  one flip, and each pair of '((' needs one flip; a leftover ')(' needs 2.
 *  Answer = ceil(c/2) + ceil(o/2)."
 * Stack version O(n) space; counter version O(1) space.
 * =====================================================================================
 */
public class P499_MinBracketReversals {

    // =================================================================================
    // * APPROACH 1 — Stack to cancel pairs
    // =================================================================================
    static int stack(String s) {
        if (s.length() % 2 == 1) return -1;
        Deque<Character> st = new ArrayDeque<>();
        for (char ch : s.toCharArray()) {
            if (ch == ')' && !st.isEmpty() && st.peek() == '(') st.pop();   // matched pair
            else st.push(ch);
        }
        int open = 0, close = 0;
        for (char ch : st) if (ch == '(') open++; else close++;
        return (close + 1) / 2 + (open + 1) / 2;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: counters
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "open = unmatched '(' so far; close = unmatched ')'. On '(' open++. On ')', if
    // ?    open > 0, match it (open--), else close++. Answer ceil(open/2) + ceil(close/2). O(1)
    // ?    space."
    // * DRY RUN ("))(("): close 2, open 2 -> 1 + 1 = 2
    // =================================================================================
    static int optimal(String s) {
        if (s.length() % 2 == 1) return -1;
        int open = 0, close = 0;
        for (char ch : s.toCharArray()) {
            if (ch == '(') open++;
            else if (open > 0) open--;
            else close++;
        }
        return (open + 1) / 2 + (close + 1) / 2;
    }

    public static void main(String[] args) {
        for (String s : new String[]{")((((", "))((", ")(", "(((("})
            System.out.print(stack(s) + "/" + optimal(s) + " ");   // -1/-1 2/2 2/2 2/2
        System.out.println();
    }
}
