package a2z.m12_stackqueue.faqs;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;

/**
 * =====================================================================================
 * #314 Stock span problem
 * https://takeuforward.org/practice/dsa/stock-span-problem
 * =====================================================================================
 *
 * PROBLEM
 *   For each day, the span = number of consecutive days ending today with price <= today's.
 *     [100, 80, 60, 70, 60, 75, 85]  ->  [1, 1, 1, 2, 1, 4, 6]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * KEY INSIGHT: "span[i] = i - (index of the PREVIOUS GREATER element). That's a monotonic
 * decreasing stack of indices scanned from the left."
 * (The online version, StockSpanner.next(price), keeps (price, span) pairs on the stack
 * and merges popped spans.)
 * Approaches: brute O(n^2); monotonic stack O(n).
 * =====================================================================================
 */
public class P314_StockSpan {

    // =================================================================================
    // * APPROACH 1 — BRUTE: walk back from each day
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "For each day, count backwards while prices are <= today's. O(n^2)."
    //
    // * DRY RUN (prices = [100, 80, 60, 70, 60, 75, 85])
    //   The span of day i is how many consecutive days up to and including i had a
    //   price no higher than p[i]. The walk starts AT i (so p[i] <= p[i] always holds,
    //   giving every day a span of at least 1) and steps back while the test holds.
    //    i | p[i] | walks back while p[j] <= p[i] | stops at j | span = i - j
    //    0 | 100  | j = 0, then off the array     |    -1      | 0 - (-1) = 1
    //    1 |  80  | j = 1, stops at 100           |     0      | 1 - 0 = 1
    //    2 |  60  | j = 2, stops at 80            |     1      | 2 - 1 = 1
    //    3 |  70  | j = 3, 2 (60 <= 70)           |     1      | 3 - 1 = 2
    //    4 |  60  | j = 4, stops at 70            |     3      | 4 - 3 = 1
    //    5 |  75  | j = 5, 4, 3, 2                |     1      | 5 - 1 = 4
    //    6 |  85  | j = 6, 5, 4, 3, 2, 1          |     0      | 6 - 0 = 6
    //   -> [1, 1, 1, 2, 1, 4, 6].
    //   Day 6 re-walks the same six cells days 3 and 5 already covered. A monotonic
    //   stack keeps only the days that can still be a blocker and reuses the spans
    //   already computed, so each day is pushed and popped once.
    //
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static int[] spanBrute(int[] p) {
        int[] res = new int[p.length];
        for (int i = 0; i < p.length; i++) {
            int j = i;
            while (j >= 0 && p[j] <= p[i]) j--;
            res[i] = i - j;
        }
        return res;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: previous greater element via a monotonic stack
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The span ends at the most recent day with a strictly higher price, the previous
    // ?    greater element. I keep a stack of indices with decreasing prices. For day i, I pop
    // ?    all indices with price <= p[i]; they're inside today's span and blocked for the
    // ?    future. The remaining top is the previous greater, so the span is i - top, or i + 1
    // ?    if the stack is empty. Then I push i. O(n)."
    //
    // * DRY RUN ([100, 80, 60, 70, 60, 75, 85])
    //   i | p   | popped        | prev greater | span
    //   0 | 100 |               |  -1          | 1
    //   1 | 80  |               |   0          | 1
    //   2 | 60  |               |   1          | 1
    //   3 | 70  | 60            |   1          | 2
    //   4 | 60  |               |   3          | 1
    //   5 | 75  | 60, 70        |   1          | 4
    //   6 | 85  | 75, 80        |   0          | 6
    //
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static int[] stockSpan(int[] p) {
        int[] res = new int[p.length];
        Deque<Integer> st = new ArrayDeque<>();      // indices, prices strictly decreasing
        for (int i = 0; i < p.length; i++) {
            while (!st.isEmpty() && p[st.peek()] <= p[i]) st.pop();
            res[i] = st.isEmpty() ? i + 1 : i - st.peek();
            st.push(i);
        }
        return res;
    }

    public static void main(String[] args) {
        int[] p = {100, 80, 60, 70, 60, 75, 85};
        System.out.println(Arrays.toString(spanBrute(p)) + " " + Arrays.toString(stockSpan(p)));
    }
}
