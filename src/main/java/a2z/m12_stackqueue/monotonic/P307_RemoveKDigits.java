package a2z.m12_stackqueue.monotonic;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * =====================================================================================
 * #307 Remove K Digits
 * https://takeuforward.org/practice/dsa/remove-k-digits
 * =====================================================================================
 *
 * PROBLEM
 *   Remove k digits from the number string to make the SMALLEST possible number (no
 *   leading zeros; "0" if empty).
 *     "1432219", k = 3  ->  "1219"
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. KEY GREEDY INSIGHT: "The leftmost digits matter most. Whenever a digit is LARGER than
 *    the digit right after it, removing it makes the number smaller (a 'peak'). Remove
 *    the first such peak, repeat k times."
 * 2. Progression: "Brute: k rounds, each finds and removes the first peak, O(n*k).
 *    Optimal: a monotonic INCREASING stack does all removals in one pass: pop the top
 *    while it's bigger than the current digit and removals remain. O(n)."
 * 3. Cleanup steps to mention: if k remains after the scan (digits non-decreasing), remove
 *    from the end; strip leading zeros; return "0" if nothing is left.
 * 4. Approaches at a glance:
 *    | Approach                  | Time    | Space |
 *    |---------------------------|---------|-------|
 *    | Remove first peak k times | O(n*k)  | O(n)  |
 *    | Monotonic stack           | O(n)    | O(n)  |
 * =====================================================================================
 */
public class P307_RemoveKDigits {

    // =================================================================================
    // * APPROACH 1 — BRUTE: k times, delete the first digit greater than its successor
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "In each of the k rounds I scan for the first index i where s[i] > s[i+1] and delete
    // ?    it; if the string is non-decreasing, I delete the last digit. Each round is O(n):
    // ?    O(n*k) total."
    // * DRY RUN ("1432219", k=3): remove 4 -> "132219" ; remove 3 -> "12219" ; remove 2 -> "1219"
    // * COMPLEXITY: Time O(n * k), Space O(n).
    // =================================================================================
    static String removeKdigitsBrute(String num, int k) {
        StringBuilder sb = new StringBuilder(num);
        for (int r = 0; r < k; r++) {
            int i = 0;
            while (i + 1 < sb.length() && sb.charAt(i) <= sb.charAt(i + 1)) i++;   // first peak
            sb.deleteCharAt(i);
        }
        return clean(sb);
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: monotonic increasing stack
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I build the answer on a stack. For each digit, while I still have removals left
    // ?    and the top of the stack is bigger than this digit, I pop it. A bigger digit to the
    // ?    left of a smaller one should be removed to make the number smaller. Then I push the
    // ?    digit. If removals remain at the end, the stack is non-decreasing, so I remove from
    // ?    the top, which are the largest trailing digits. Finally I strip leading zeros and
    // ?    return '0' if empty. Each digit is pushed and popped once: O(n)."
    //
    // * DRY RUN ("1432219", k = 3)
    //   d | pops (top > d, k>0) | stack   | k
    //   1 |                     | 1       | 3
    //   4 |                     | 14      | 3
    //   3 | pop 4               | 13      | 2
    //   2 | pop 3               | 12      | 1
    //   2 |                     | 122     | 1
    //   1 | pop 2               | 121     | 0
    //   9 |                     | 1219    | 0
    //   -> "1219"
    //
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static String removeKdigits(String num, int k) {
        Deque<Character> st = new ArrayDeque<>();
        for (char d : num.toCharArray()) {
            while (k > 0 && !st.isEmpty() && st.peek() > d) {
                st.pop();                            // bigger digit before a smaller one -> remove
                k--;
            }
            st.push(d);
        }
        while (k-- > 0 && !st.isEmpty()) st.pop();   // still need removals: drop from the end
        StringBuilder sb = new StringBuilder();
        while (!st.isEmpty()) sb.append(st.pollLast());   // bottom -> top = left -> right
        return clean(sb);
    }

    private static String clean(StringBuilder sb) {
        int i = 0;
        while (i < sb.length() - 1 && sb.charAt(i) == '0') i++;   // strip leading zeros
        String res = sb.substring(i);
        return res.isEmpty() ? "0" : res;
    }

    public static void main(String[] args) {
        System.out.println(removeKdigitsBrute("1432219", 3) + " " + removeKdigits("1432219", 3));   // 1219 1219
        System.out.println(removeKdigitsBrute("10200", 1) + " " + removeKdigits("10200", 1));       // 200 200
        System.out.println(removeKdigitsBrute("10", 2) + " " + removeKdigits("10", 2));             // 0 0
    }
}
