package a2z.m07_recursion.hard;

import java.util.ArrayList;
import java.util.List;

/**
 * =====================================================================================
 * #192 Expression Add Operators
 * https://takeuforward.org/practice/dsa/expression-add-operators
 * =====================================================================================
 *
 * PROBLEM
 *   Insert '+', '-' or '*' between the digits of num (operands may be multi-digit, no
 *   leading zeros) so the expression evaluates to target. Return all such expressions.
 *     Input : num = "232", target = 8  ->  ["2*3+2", "2+3*2"]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Brute idea: "Generate every expression (each gap: +, -, *, or 'join digits') and
 *    evaluate it with a parser that respects precedence: O(4^n * n)."
 * 2. Optimal backtracking idea: evaluate ON THE FLY, carrying:
 *      value = value of the expression so far
 *      last  = the last operand added (signed), needed to undo it for '*'
 *    For '*' with operand x:  value = value - last + last * x ; last = last * x
 *    (Because multiplication binds tighter, undo the previous addend and re-add it
 *     multiplied.)
 * 3. Leading zeros: an operand starting with '0' can only be "0" itself.
 * 4. Use long: values can overflow int.
 * 5. Approaches at a glance:
 *    | Approach                                 | Time        | Space |
 *    |------------------------------------------|-------------|-------|
 *    | Generate all + evaluate with precedence  | O(4^n * n)  | O(n)  |
 *    | Backtracking with (value, last) tracking | O(4^n * n)* | O(n)  |
 *      (*no separate evaluation pass; much faster in practice)
 * =====================================================================================
 */
public class P192_ExpressionAddOperators {

    // =================================================================================
    // * APPROACH 1 — BRUTE: build every expression string, then evaluate it
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Between each pair of adjacent digits I have four options: '+', '-', '*', or
    // ?    nothing, which joins the digits into a longer operand. I generate all 4^(n-1)
    // ?    strings, skip those with operands that have leading zeros, and evaluate each with
    // ?    a small precedence-aware evaluator: products are folded first, then summed. Keep
    // ?    those equal to the target."
    // * COMPLEXITY: Time O(4^n * n), Space O(n).
    // =================================================================================
    static List<String> addOperatorsBrute(String num, int target) {
        List<String> res = new ArrayList<>();
        gen(num, 1, new StringBuilder().append(num.charAt(0)), target, res);
        return res;
    }

    private static void gen(String num, int i, StringBuilder expr, int target, List<String> res) {
        if (i == num.length()) {
            String e = expr.toString();
            if (noLeadingZeros(e) && eval(e) == target) res.add(e);
            return;
        }
        for (String op : new String[]{"+", "-", "*", ""}) {
            int len = expr.length();
            expr.append(op).append(num.charAt(i));
            gen(num, i + 1, expr, target, res);
            expr.setLength(len);                     // backtrack
        }
    }

    private static boolean noLeadingZeros(String e) {
        for (String operand : e.split("[+\\-*]")) {
            if (operand.length() > 1 && operand.charAt(0) == '0') return false;
        }
        return true;
    }

    // Evaluates + - * with precedence: keep a running sum and the current product term.
    private static long eval(String e) {
        long sum = 0, term = 0, cur = 0;
        char op = '+';
        for (int i = 0; i <= e.length(); i++) {
            char ch = i < e.length() ? e.charAt(i) : '+';      // sentinel flushes the last number
            if (Character.isDigit(ch)) {
                cur = cur * 10 + (ch - '0');
                continue;
            }
            if (op == '*') term *= cur;
            else {
                sum += term;
                term = op == '+' ? cur : -cur;
            }
            op = ch;
            cur = 0;
        }
        return sum + term;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: backtracking with running value and last operand
    // =================================================================================
    // ? INTUITION
    // ?   dfs(pos, expr, value, last): choose the next operand num[pos..i] for each i.
    // ?     first operand  -> value = x, last = x
    // ?     '+' x          -> value + x,               last = x
    // ?     '-' x          -> value - x,               last = -x
    // ?     '*' x          -> value - last + last * x, last = last * x
    // ?   Stop extending an operand once it starts with '0' and has length > 1.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I build the expression left to right. At position pos I choose how long the next
    // ?    operand is, taking digits pos..i, and skip operands with leading zeros. For the
    // ?    very first operand there's no operator. Otherwise I try plus, minus and times.
    // ?    To evaluate as I go despite precedence, I carry the current value and the last
    // ?    operand I added. For plus and minus that's straightforward. For multiply, the
    // ?    last operand should have been multiplied, so I subtract it and add last * x back,
    // ?    and the new last becomes last * x. When pos reaches the end, I check whether the
    // ?    value equals the target. Exponential, but no separate evaluation step."
    //
    // * DRY RUN (num = "232", target = 8) — the two successful paths
    //   "2"        value 2,  last 2
    //   "2*3"      value 2 - 2 + 2*3 = 6,  last 6
    //   "2*3+2"    value 6 + 2 = 8 ✓
    //   ---
    //   "2+3"      value 5,  last 3
    //   "2+3*2"    value 5 - 3 + 3*2 = 8 ✓
    //
    // * COMPLEXITY: Time O(4^n * n) worst, Space O(n) recursion.
    // =================================================================================
    static List<String> addOperators(String num, int target) {
        List<String> res = new ArrayList<>();
        dfs(num, target, 0, "", 0, 0, res);
        return res;
    }

    private static void dfs(String num, long target, int pos, String expr, long value, long last, List<String> res) {
        if (pos == num.length()) {
            if (value == target) res.add(expr);
            return;
        }
        for (int i = pos; i < num.length(); i++) {
            if (i > pos && num.charAt(pos) == '0') break;            // no operands like "05"
            String part = num.substring(pos, i + 1);
            long x = Long.parseLong(part);
            if (pos == 0) {
                dfs(num, target, i + 1, part, x, x, res);            // first operand
            } else {
                dfs(num, target, i + 1, expr + "+" + part, value + x, x, res);
                dfs(num, target, i + 1, expr + "-" + part, value - x, -x, res);
                dfs(num, target, i + 1, expr + "*" + part, value - last + last * x, last * x, res);
            }
        }
    }

    public static void main(String[] args) {
        System.out.println("Brute  : " + addOperatorsBrute("232", 8));    // [2+3*2, 2*3+2]
        System.out.println("Optimal: " + addOperators("232", 8));         // [2+3*2, 2*3+2]
        System.out.println("Zeros  : " + addOperators("105", 5));         // [1*0+5, 10-5]
    }
}
