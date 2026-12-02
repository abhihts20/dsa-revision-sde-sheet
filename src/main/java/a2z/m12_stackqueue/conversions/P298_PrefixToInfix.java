package a2z.m12_stackqueue.conversions;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * =====================================================================================
 * #298 Prefix to Infix Conversion
 * https://takeuforward.org/practice/dsa/prefix-to-infix-conversion
 * =====================================================================================
 *
 * PROBLEM
 *   Convert prefix to a fully parenthesised infix expression.
 *     "*+abc"  ->  "((a+b)*c)"
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * KEY INSIGHT: "In prefix, an operator comes BEFORE its operands, so scan from RIGHT to
 * LEFT. Operands are pushed. When I meet an operator, both of its operands are already on
 * the stack: pop t1 (left operand, popped first) and t2 (right operand) and push
 * '(' + t1 + op + t2 + ')'."
 * Complexity: O(n) stack operations; O(n^2) in the worst case for string concatenation
 * (O(n) with a rope / builder tree).
 * =====================================================================================
 */
public class P298_PrefixToInfix {

    // =================================================================================
    // * APPROACH — right-to-left scan with a stack of strings
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I traverse the prefix string from the end. Operands are pushed as strings. For an
    // ?    operator, the top of the stack is its first operand and the next is its second,
    // ?    because I'm scanning backwards, so I pop t1 then t2 and push (t1 op t2). At the end
    // ?    the stack holds the full infix expression."
    //
    // * DRY RUN ("*+abc")   scan right to left: c, b, a, +, *
    //   c -> [c] ; b -> [c, b] ; a -> [c, b, a]
    //   + -> t1 = a, t2 = b -> "(a+b)"          stack [c, (a+b)]
    //   * -> t1 = (a+b), t2 = c -> "((a+b)*c)"  stack [((a+b)*c)]
    //
    // * COMPLEXITY: Time O(n) stack ops (+ string building), Space O(n).
    // =================================================================================
    static String prefixToInfix(String s) {
        Deque<String> st = new ArrayDeque<>();
        for (int i = s.length() - 1; i >= 0; i--) {
            char c = s.charAt(i);
            if (Character.isLetterOrDigit(c)) {
                st.push(String.valueOf(c));
            } else {
                String t1 = st.pop(), t2 = st.pop(); // t1 = left operand (scanned later = popped first)
                st.push("(" + t1 + c + t2 + ")");
            }
        }
        return st.pop();
    }

    public static void main(String[] args) {
        System.out.println(prefixToInfix("*+abc"));      // ((a+b)*c)
        System.out.println(prefixToInfix("*-A/BC-/AKL")); // ((A-(B/C))*((A/K)-L))
    }
}
