package a2z.m12_stackqueue.conversions;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * =====================================================================================
 * #297 Infix to Prefix Conversion
 * https://takeuforward.org/practice/dsa/infix-to-prefix-conversion
 * =====================================================================================
 *
 * PROBLEM
 *   Convert infix (letters, + - * / ^, parentheses) to prefix.
 *     "a+b*c"  ->  "+a*bc"
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * The classic 3-step trick:
 *   1. REVERSE the infix string and SWAP '(' with ')'.
 *   2. Convert to postfix with a modified rule: because the string is reversed,
 *      associativity flips. Pop on STRICTLY higher precedence for left-assoc operators,
 *      and pop equal precedence for '^'.
 *   3. REVERSE the result -> prefix.
 * Alternative: two stacks (operators + operand strings), building "op A B" whenever an
 * operator is applied. Same O(n) idea as evaluation.
 * Complexity: O(n) time, O(n) space.
 * =====================================================================================
 */
public class P297_InfixToPrefix {

    static int prec(char c) {
        if (c == '^') return 3;
        if (c == '*' || c == '/') return 2;
        if (c == '+' || c == '-') return 1;
        return -1;
    }

    // =================================================================================
    // * APPROACH 1 — Reverse, modified infix->postfix, reverse
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I reverse the expression and swap the brackets, so the rightmost operand is read
    // ?    first. Then I run infix-to-postfix with one tweak: for normal left-associative
    // ?    operators I only pop strictly higher precedence, because reversing flips
    // ?    associativity, while for '^' I pop equal precedence too. Reversing that output
    // ?    gives the prefix expression. O(n)."
    //
    // * DRY RUN ("a+b*c")
    //   reversed: "c*b+a"
    //   postfix of it: c -> out c ; * push ; b -> cb ; + (prec 1 < 2) -> pop * -> cb* ; push + ;
    //                  a -> cb*a ; end pop + -> "cb*a+"
    //   reverse -> "+a*bc"
    //
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static String infixToPrefix(String s) {
        StringBuilder rev = new StringBuilder();
        for (int i = s.length() - 1; i >= 0; i--) {
            char c = s.charAt(i);
            rev.append(c == '(' ? ')' : c == ')' ? '(' : c);   // reverse + swap brackets
        }
        StringBuilder out = new StringBuilder();
        Deque<Character> st = new ArrayDeque<>();
        for (char c : rev.toString().toCharArray()) {
            if (Character.isLetterOrDigit(c)) {
                out.append(c);
            } else if (c == '(') {
                st.push(c);
            } else if (c == ')') {
                while (!st.isEmpty() && st.peek() != '(') out.append(st.pop());
                st.pop();
            } else {
                while (!st.isEmpty() && st.peek() != '('
                        && (prec(st.peek()) > prec(c) || (prec(st.peek()) == prec(c) && c == '^'))) {
                    out.append(st.pop());            // flipped associativity rule
                }
                st.push(c);
            }
        }
        while (!st.isEmpty()) out.append(st.pop());
        return out.reverse().toString();
    }

    // =================================================================================
    // * APPROACH 2 — Two stacks: operators and operand-expressions
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Without reversing, I can use two stacks: one of operators, one of partial prefix
    // ?    strings. Operands are pushed as strings. Whenever an operator is applied, I pop
    // ?    two operand strings B and A and push op + A + B. The precedence handling is the
    // ?    same as infix-to-postfix. O(n) stack operations, though string concatenation adds
    // ?    copying cost."
    //
    // * DRY RUN (s = "a+b*c")
    //   Two stacks run side by side: ops holds operators, vals holds finished
    //   sub-EXPRESSIONS (not single operands). apply() pops one operator and two
    //   expressions and pushes "op + right + left" — prefix puts the operator first,
    //   and the two operands come off the stack in reverse order.
    //    char | test                          | ops | vals
    //     a   | operand                       | []  | [a]
    //     +   | ops empty, nothing to apply   | [+] | [a]
    //     b   | operand                       | [+] | [b, a]
    //     *   | prec(+) = 1 > prec(*) = 2 ? no|     |
    //         | equal ? no -> just push       | [*, +] | [b, a]
    //     c   | operand                       | [*, +] | [c, b, a]
    //   end of input, so drain ops:
    //     apply(*): pops c and b -> "*bc"     | [+] | [*bc, a]
    //     apply(+): pops *bc and a -> "+a*bc" | []  | [+a*bc]
    //   -> "+a*bc". The precedence test at '*' is what keeps * inside +: a lower
    //   operator must wait until the tighter one below it has been resolved.
    //   The c != '^' clause handles associativity — equal precedence applies the
    //   pending operator first (left-associative), except for ^, which binds right.
    //   ("(a-b/c)*(a/k-l)" comes out as "*-a/bc-/akl", with ')' draining back to '('.)
    //
    // * COMPLEXITY: Time O(n^2) worst (string building), Space O(n).
    // =================================================================================
    static String infixToPrefixTwoStacks(String s) {
        Deque<Character> ops = new ArrayDeque<>();
        Deque<String> vals = new ArrayDeque<>();
        for (char c : s.toCharArray()) {
            if (Character.isLetterOrDigit(c)) {
                vals.push(String.valueOf(c));
            } else if (c == '(') {
                ops.push(c);
            } else if (c == ')') {
                while (ops.peek() != '(') apply(ops, vals);
                ops.pop();
            } else {
                while (!ops.isEmpty() && ops.peek() != '('
                        && (prec(ops.peek()) > prec(c) || (prec(ops.peek()) == prec(c) && c != '^'))) {
                    apply(ops, vals);
                }
                ops.push(c);
            }
        }
        while (!ops.isEmpty()) apply(ops, vals);
        return vals.pop();
    }

    private static void apply(Deque<Character> ops, Deque<String> vals) {
        char op = ops.pop();
        String b = vals.pop(), a = vals.pop();       // right operand popped first
        vals.push(op + a + b);
    }

    public static void main(String[] args) {
        System.out.println(infixToPrefix("a+b*c") + " " + infixToPrefixTwoStacks("a+b*c"));                 // +a*bc +a*bc
        System.out.println(infixToPrefix("(a-b/c)*(a/k-l)") + " " + infixToPrefixTwoStacks("(a-b/c)*(a/k-l)")); // *-a/bc-/akl x2
    }
}
