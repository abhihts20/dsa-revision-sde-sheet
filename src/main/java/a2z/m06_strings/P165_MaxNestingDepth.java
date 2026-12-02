package a2z.m06_strings;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * =====================================================================================
 * #165 Maximum Nesting Depth of the Parentheses
 * https://takeuforward.org/practice/dsa/maximum-nesting-depth-of-the-parentheses
 * =====================================================================================
 *
 * PROBLEM
 *   Given a valid expression, return the maximum number of parentheses open at once.
 *     Input : "(1+(2*(3+4)))"  ->  Output: 3
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. KEY INSIGHT: "Depth at any moment = number of unmatched '('. Track it with a
 *    counter (a stack's size, without the stack) and record the maximum."
 * 2. Approaches at a glance:
 *    | Approach        | Time | Space |
 *    |-----------------|------|-------|
 *    | Stack size      | O(n) | O(n)  |
 *    | Counter         | O(n) | O(1)  |
 * =====================================================================================
 */
public class P165_MaxNestingDepth {

    // =================================================================================
    // * APPROACH 1 — Stack: push on '(', pop on ')', track max size
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The classic tool for parentheses is a stack. I push on '(' and pop on ')'. The
    // ?    stack size is the current depth, so I track its maximum. O(n) time, O(n) space."
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static int maxDepthStack(String s) {
        Deque<Character> st = new ArrayDeque<>();
        int best = 0;
        for (char ch : s.toCharArray()) {
            if (ch == '(') {
                st.push(ch);
                best = Math.max(best, st.size());
            } else if (ch == ')') {
                st.pop();
            }
        }
        return best;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: counter instead of a stack
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I only need the stack's size, not its contents, so a counter works: +1 on '(',
    // ?    -1 on ')', ignore other characters, and track the maximum. O(n) time, O(1) space."
    //
    // * DRY RUN ("(1+(2*(3+4)))")
    //   ( -> 1 ; ( -> 2 ; ( -> 3 (max 3) ; ) -> 2 ; ) -> 1 ; ) -> 0   -> 3
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static int maxDepth(String s) {
        int depth = 0, best = 0;
        for (char ch : s.toCharArray()) {
            if (ch == '(') best = Math.max(best, ++depth);   // one more level open
            else if (ch == ')') depth--;                      // close a level
        }
        return best;
    }

    public static void main(String[] args) {
        System.out.println("Stack  : " + maxDepthStack("(1+(2*(3+4)))")); // 3
        System.out.println("Counter: " + maxDepth("(1+(2*(3+4)))"));      // 3
    }
}
