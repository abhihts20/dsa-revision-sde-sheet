package a2z.m12_stackqueue.conversions;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * =====================================================================================
 * #300 Postfix to Infix Conversion
 * https://takeuforward.org/practice/dsa/postfix-to-infix-conversion
 * =====================================================================================
 *
 * PROBLEM
 *   Convert postfix to a parenthesised infix expression.
 *     "abc*+"  ->  "(a+(b*c))"
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * KEY INSIGHT: "In postfix the operator comes AFTER its operands, so scan LEFT to RIGHT.
 * When I see an operator, its operands are the top two stack entries, but in reverse
 * order: pop t1 (RIGHT operand) first, then t2 (LEFT operand), and push
 * '(' + t2 + op + t1 + ')'."
 * The order is the opposite of prefix -> infix; that's the classic bug to avoid.
 * Complexity: O(n) stack ops, O(n) space.
 * =====================================================================================
 */
public class P300_PostfixToInfix {

    // =================================================================================
    // * APPROACH — left-to-right scan with a stack of strings
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I scan left to right, pushing operands. On an operator, the most recent entry is
    // ?    its right operand and the one below is its left operand. So I pop t1 then t2 and
    // ?    push (t2 op t1). At the end the single stack entry is the infix expression."
    //
    // * DRY RUN ("abc*+")
    //   a, b, c pushed ; * -> t1 = c, t2 = b -> "(b*c)" ; + -> t1 = (b*c), t2 = a -> "(a+(b*c))"
    //
    // * COMPLEXITY: Time O(n) stack ops, Space O(n).
    // =================================================================================
    static String postfixToInfix(String s) {
        Deque<String> st = new ArrayDeque<>();
        for (char c : s.toCharArray()) {
            if (Character.isLetterOrDigit(c)) {
                st.push(String.valueOf(c));
            } else {
                String t1 = st.pop(), t2 = st.pop(); // t1 = right operand, t2 = left operand
                st.push("(" + t2 + c + t1 + ")");
            }
        }
        return st.pop();
    }

    public static void main(String[] args) {
        System.out.println(postfixToInfix("abc*+"));     // (a+(b*c))
        System.out.println(postfixToInfix("ab-de+f*/")); // ((a-b)/((d+e)*f))
    }
}
