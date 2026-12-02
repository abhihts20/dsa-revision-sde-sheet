package patterns.t10_stackqueue;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * =====================================================================================
 * Q03 Basic Calculator II                   PATTERN: stack evaluation with precedence
 * (LeetCode 227)
 * =====================================================================================
 *
 * PROBLEM
 *   Evaluate a string with non-negative integers, + - * / (integer division towards 0) and
 *   spaces. No parentheses.
 *     "3+2*2" -> 7      " 3/2 " -> 1      " 3+5 / 2 " -> 5
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * Precedence: * and / bind tighter. Keep a stack of TERMS to be summed: for + push num, for
 * - push -num, for * or / pop the last term, combine, and push. The answer is the sum of
 * the stack. The stack can be removed entirely by keeping just the "last term" and a
 * running sum.
 *
 * | Approach                                     | Time | Space |
 * |----------------------------------------------|------|-------|
 * | Two-pass: tokens -> resolve * / -> sum       | O(n) | O(n)  |
 * | Better: one pass with a stack of terms       | O(n) | O(n)  |
 * | Optimal: one pass, lastTerm + result         | O(n) | O(1)  |
 * =====================================================================================
 */
public class Q03_BasicCalculatorII {

    // =================================================================================
    // * APPROACH 1 — Stack of terms
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I read numbers digit by digit. When I hit an operator (or the end), I apply the
    // ?    PREVIOUS operator to the number just read: + pushes it, - pushes its negative,
    //    * and / combine it with the stack top. Finally I sum the stack."
    // =================================================================================
    static int withStack(String s) {
        Deque<Integer> st = new ArrayDeque<>();
        int num = 0;
        char op = '+';
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (Character.isDigit(c)) num = num * 10 + (c - '0');
            if ((!Character.isDigit(c) && c != ' ') || i == s.length() - 1) {
                if (op == '+') st.push(num);
                else if (op == '-') st.push(-num);
                else if (op == '*') st.push(st.pop() * num);
                else st.push(st.pop() / num);
                op = c;
                num = 0;
            }
        }
        int sum = 0;
        for (int v : st) sum += v;
        return sum;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: O(1) space
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The stack's top is the only element ever modified, so keep it as lastTerm and
    // ?    fold everything below it into result. On + or -, the last term is final: result
    // ?    += lastTerm, and the new lastTerm = ±num. On * or /, lastTerm = lastTerm op num.
    // ?    At the end, result + lastTerm. O(n), O(1)."
    //
    // * DRY RUN ("3+2*2"): '+': last=3 ; '*': result=3, last=2 ; end: last = 2*2 = 4 -> 3 + 4 = 7
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static int optimal(String s) {
        int result = 0, last = 0, num = 0;
        char op = '+';
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (Character.isDigit(c)) num = num * 10 + (c - '0');
            if ((!Character.isDigit(c) && c != ' ') || i == s.length() - 1) {
                if (op == '+' || op == '-') {
                    result += last;                   // previous term is complete
                    last = op == '+' ? num : -num;
                } else if (op == '*') last *= num;
                else last /= num;                     // Java truncates towards 0
                op = c;
                num = 0;
            }
        }
        return result + last;
    }

    public static void main(String[] args) {
        for (String s : new String[]{"3+2*2", " 3/2 ", " 3+5 / 2 ", "14-3/2", "2*3*4-10/3"})
            System.out.print(withStack(s) + "/" + optimal(s) + " ");   // 7 1 5 13 21
        System.out.println();
    }
}
