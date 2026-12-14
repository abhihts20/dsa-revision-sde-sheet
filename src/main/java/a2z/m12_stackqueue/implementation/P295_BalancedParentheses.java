package a2z.m12_stackqueue.implementation;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * =====================================================================================
 * #295 Balanced Paranthesis
 * https://takeuforward.org/practice/dsa/balanced-paranthesis
 * =====================================================================================
 *
 * PROBLEM
 *   String of ()[]{}: return true if every bracket is closed by the matching type in the
 *   correct order.
 *     "{[()]}("  ->  false     "()[]{}" -> true     "(]" -> false
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression: "Brute: repeatedly delete adjacent matching pairs '()', '[]', '{}' until
 *    nothing changes, O(n^2). Optimal: a stack. The most recent unmatched opener must be
 *    closed first (LIFO), O(n)."
 * 2. Three failure cases to mention: a closer with an empty stack, a closer whose type
 *    doesn't match the top, and openers left on the stack at the end.
 * 3. Approaches at a glance:
 *    | Approach                | Time   | Space |
 *    |-------------------------|--------|-------|
 *    | Repeated pair removal   | O(n^2) | O(n)  |
 *    | Stack                   | O(n)   | O(n)  |
 * =====================================================================================
 */
public class P295_BalancedParentheses {

    // =================================================================================
    // * APPROACH 1 — BRUTE: repeatedly remove adjacent matching pairs
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "A balanced string always has an innermost adjacent pair like '()' somewhere.
    // ?    Removing all such pairs repeatedly reduces any balanced string to empty. Each round
    // ?    is O(n) and there can be n/2 rounds: O(n^2)."
    //
    // * DRY RUN (s = "{[()]}(")
    //   Each pass strips every adjacent matching pair, which exposes the pair that was
    //   wrapped around it; the loop stops when a pass changes nothing.
    //   pass | s before   | after removing "()", "[]", "{}" | changed ?
    //    1   | "{[()]}("  | "{[]}("                         | yes
    //    2   | "{[]}("    | "{}("                           | yes
    //    3   | "{}("      | "("                             | yes
    //    4   | "("        | "("                             | no -> loop ends
    //   s is "(", not empty -> return false. Correct: that trailing "(" never closes.
    //   ("([{}])" collapses to "" over three passes -> true; "(]" never matches any
    //   pair, so the first pass already changes nothing -> false.)
    //   Why not to write it: each pass rebuilds the whole string, so it is O(n^2) in
    //   time and allocates on every pass, where one stack pass is O(n).
    //
    // * COMPLEXITY: Time O(n^2), Space O(n).
    // =================================================================================
    static boolean isBalancedBrute(String s) {
        String prev;
        do {
            prev = s;
            s = s.replace("()", "").replace("[]", "").replace("{}", "");
        } while (!s.equals(prev));
        return s.isEmpty();
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: stack of openers
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I scan left to right. Openers go on a stack. For a closer, the stack must be
    // ?    non-empty and its top must be the matching opener; if so I pop, otherwise it's
    // ?    unbalanced. At the end the stack must be empty, or some opener was never closed.
    // ?    O(n) time, O(n) space."
    //
    // * DRY RUN ("{[()]}(")
    //   { push ; [ push ; ( push ; ) matches ( pop ; ] matches [ pop ; } matches { pop ;
    //   ( push -> end: stack has "(" -> false
    //
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static boolean isBalanced(String s) {
        Deque<Character> st = new ArrayDeque<>();
        for (char c : s.toCharArray()) {
            if (c == '(' || c == '[' || c == '{') {
                st.push(c);
            } else {
                if (st.isEmpty()) return false;      // closer with nothing to close
                char open = st.pop();
                if ((c == ')' && open != '(') || (c == ']' && open != '[') || (c == '}' && open != '{')) {
                    return false;                    // wrong type
                }
            }
        }
        return st.isEmpty();                         // leftover openers -> unbalanced
    }

    public static void main(String[] args) {
        for (String s : new String[]{"{[()]}(", "()[]{}", "(]", "([{}])"}) {
            System.out.println(s + " -> " + isBalancedBrute(s) + " " + isBalanced(s));
        }
    }
}
