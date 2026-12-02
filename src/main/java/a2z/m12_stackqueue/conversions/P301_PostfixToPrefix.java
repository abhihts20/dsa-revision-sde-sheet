package a2z.m12_stackqueue.conversions;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * =====================================================================================
 * #301 Postfix to Prefix Conversion
 * https://takeuforward.org/practice/dsa/postfix-to-prefix-conversion
 * =====================================================================================
 *
 * PROBLEM
 *   Convert postfix to prefix.   "abc*+"  ->  "+a*bc"
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "Left-to-right scan like postfix -> infix; on an operator pop t1 (right) then t2 (left)
 *  and push op + t2 + t1."
 * Complexity: O(n) stack ops, O(n) space.
 *
 * SUMMARY TABLE of all 4 stack-of-strings conversions (good to memorise):
 *   | From    | Scan direction | Pop order        | Push                |
 *   |---------|----------------|------------------|---------------------|
 *   | prefix  | right -> left  | t1=left, t2=right| infix : (t1 op t2)  |
 *   |         |                |                  | postfix: t1 t2 op   |
 *   | postfix | left -> right  | t1=right, t2=left| infix : (t2 op t1)  |
 *   |         |                |                  | prefix : op t2 t1   |
 * =====================================================================================
 */
public class P301_PostfixToPrefix {

    // =================================================================================
    // * APPROACH — left-to-right scan, combine op t2 t1
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Reading the postfix left to right, operands are pushed. When an operator arrives I
    // ?    pop its right operand t1, then its left operand t2, and push operator + t2 + t1,
    // ?    which is prefix order. The last remaining string is the answer."
    //
    // * DRY RUN ("abc*+")
    //   a, b, c ; * -> t1 = c, t2 = b -> "*bc" ; + -> t1 = "*bc", t2 = "a" -> "+a*bc"
    //
    // * COMPLEXITY: Time O(n) stack ops, Space O(n).
    // =================================================================================
    static String postfixToPrefix(String s) {
        Deque<String> st = new ArrayDeque<>();
        for (char c : s.toCharArray()) {
            if (Character.isLetterOrDigit(c)) {
                st.push(String.valueOf(c));
            } else {
                String t1 = st.pop(), t2 = st.pop(); // t1 = right, t2 = left
                st.push(c + t2 + t1);                // operator first
            }
        }
        return st.pop();
    }

    public static void main(String[] args) {
        System.out.println(postfixToPrefix("abc*+"));      // +a*bc
        System.out.println(postfixToPrefix("AB-DE+F*/"));  // /-AB*+DEF
    }
}
