package a2z.m12_stackqueue.conversions;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * =====================================================================================
 * #299 Prefix to Postfix Conversion
 * https://takeuforward.org/practice/dsa/prefix-to-postfix-conversion
 * =====================================================================================
 *
 * PROBLEM
 *   Convert prefix to postfix.   "*+abc"  ->  "ab+c*"
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "Same right-to-left scan as prefix -> infix, but combine as t1 + t2 + op (operator
 *  AFTER its operands) and no parentheses are needed."
 * Complexity: O(n) stack operations, O(n) space.
 * =====================================================================================
 */
public class P299_PrefixToPostfix {

    // =================================================================================
    // * APPROACH — right-to-left scan, combine t1 t2 op
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Scanning the prefix from right to left, I push operands. For an operator I pop the
    // ?    first operand t1 and the second t2, then push t1 + t2 + operator, which is postfix
    // ?    order. The final stack element is the answer."
    //
    // * DRY RUN ("*+abc")
    //   c, b, a pushed ; + -> "ab+" ; * -> t1 = "ab+", t2 = "c" -> "ab+c*"
    //
    // * COMPLEXITY: Time O(n) stack ops, Space O(n).
    // =================================================================================
    static String prefixToPostfix(String s) {
        Deque<String> st = new ArrayDeque<>();
        for (int i = s.length() - 1; i >= 0; i--) {
            char c = s.charAt(i);
            if (Character.isLetterOrDigit(c)) {
                st.push(String.valueOf(c));
            } else {
                String t1 = st.pop(), t2 = st.pop();
                st.push(t1 + t2 + c);                // operator after its operands
            }
        }
        return st.pop();
    }

    public static void main(String[] args) {
        System.out.println(prefixToPostfix("*+abc"));         // ab+c*
        System.out.println(prefixToPostfix("/-AB*+DEF"));     // AB-DE+F*/
    }
}
