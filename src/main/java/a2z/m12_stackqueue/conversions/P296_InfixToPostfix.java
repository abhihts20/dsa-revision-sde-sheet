package a2z.m12_stackqueue.conversions;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * =====================================================================================
 * #296 Infix to Postfix Conversion
 * https://takeuforward.org/practice/dsa/infix-to-postfix-conversion
 * =====================================================================================
 *
 * PROBLEM
 *   Convert an infix expression (single-char operands, + - * / ^, parentheses) to postfix.
 *     "a*(b+c)-d"  ->  "abc+*d-"
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW (Shunting-yard, simplified)
 * -------------------------------------------------------------------------------------
 * 1. Why postfix: no parentheses or precedence rules are needed to evaluate it; a single
 *    stack evaluates it left to right.
 * 2. Rules (say them in order):
 *    - Operand            -> append to output immediately.
 *    - '('                -> push.
 *    - ')'                -> pop to output until '(' ; discard the '('.
 *    - Operator op        -> while top is an operator with HIGHER precedence, or EQUAL
 *                            precedence and op is LEFT-associative, pop it to output;
 *                            then push op.
 *      '^' is RIGHT-associative: a^b^c = a^(b^c), so an equal-precedence '^' is NOT popped.
 *    - End                -> pop everything remaining to output.
 * 3. Precedence: ^ (3) > * / (2) > + - (1).
 * Complexity: O(n) time (each char pushed/popped at most once), O(n) space.
 * =====================================================================================
 */
public class P296_InfixToPostfix {

    static int prec(char c) {
        if (c == '^') return 3;
        if (c == '*' || c == '/') return 2;
        if (c == '+' || c == '-') return 1;
        return -1;                                   // '(' or non-operator
    }

    // =================================================================================
    // * APPROACH — operator stack with precedence & associativity (optimal)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I scan left to right, keeping an operator stack. Operands go straight to the
    // ?    output. An opening bracket is pushed. A closing bracket pops operators to the
    // ?    output until the matching opening bracket, which is discarded. For an operator, I
    // ?    first pop every operator on the stack that should be applied before it: those with
    // ?    higher precedence, or equal precedence when the new operator is left-associative,
    // ?    which excludes '^'. Then I push it. At the end I pop whatever remains. Each
    // ?    character is pushed and popped at most once: O(n)."
    //
    // * DRY RUN ("a*(b+c)-d")
    //   ch | action                          | stack | output
    //   a  | operand                         |       | a
    //   *  | push                            | *     | a
    //   (  | push                            | * (   | a
    //   b  | operand                         | * (   | ab
    //   +  | top '(' -> push                 | * ( + | ab
    //   c  | operand                         | * ( + | abc
    //   )  | pop until '('                   | *     | abc+
    //   -  | '*' has higher prec -> pop      | -     | abc+*
    //   d  | operand                         | -     | abc+*d
    //   end| pop all                         |       | abc+*d-
    //
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static String infixToPostfix(String s) {
        StringBuilder out = new StringBuilder();
        Deque<Character> st = new ArrayDeque<>();
        for (char c : s.toCharArray()) {
            if (Character.isLetterOrDigit(c)) {
                out.append(c);                       // operand
            } else if (c == '(') {
                st.push(c);
            } else if (c == ')') {
                while (!st.isEmpty() && st.peek() != '(') out.append(st.pop());
                st.pop();                            // discard '('
            } else {                                 // operator
                while (!st.isEmpty() && st.peek() != '('
                        && (prec(st.peek()) > prec(c) || (prec(st.peek()) == prec(c) && c != '^'))) {
                    out.append(st.pop());            // apply earlier/stronger operators first
                }
                st.push(c);
            }
        }
        while (!st.isEmpty()) out.append(st.pop());
        return out.toString();
    }

    public static void main(String[] args) {
        System.out.println(infixToPostfix("a*(b+c)-d"));           // abc+*d-
        System.out.println(infixToPostfix("a+b*(c^d-e)^(f+g*h)-i")); // abcd^e-fgh*+^*+i-
        System.out.println(infixToPostfix("a^b^c"));               // abc^^ (right-assoc)
    }
}
