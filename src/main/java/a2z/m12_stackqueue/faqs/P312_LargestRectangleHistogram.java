package a2z.m12_stackqueue.faqs;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * =====================================================================================
 * #312 Largest rectangle in a histogram
 * https://takeuforward.org/practice/dsa/largest-rectangle-in-a-histogram
 * =====================================================================================
 *
 * PROBLEM
 *   Bar heights (width 1). Area of the largest rectangle inside the histogram.
 *     [2, 1, 5, 6, 2, 3]  ->  10   (bars 5 and 6, height 5, width 2)
 *     [2, 4]              ->  4
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. KEY INSIGHT: "The optimal rectangle's height equals SOME bar's height. For bar i
 *    used as the height, the rectangle extends left and right until a SHORTER bar.
 *    Let PSE[i] = index of the Previous Smaller Element (nearest bar to the LEFT of i
 *    that is shorter than h[i]; -1 if none) and NSE[i] = index of the Next Smaller
 *    Element (nearest shorter bar to the RIGHT; n if none). The bars strictly between
 *    those two indices are all >= h[i], so the rectangle of height h[i] spans
 *        width = NSE[i] - PSE[i] - 1   (the '-1' excludes the two shorter boundary bars)
 *    and its area is h[i] * width.
 *    Example: h = [2, 1, 5, 6, 2, 3], bar i = 2 (height 5): PSE = 1 (h=1), NSE = 4 (h=2),
 *    width = 4 - 1 - 1 = 2 (bars 2 and 3), area = 5 * 2 = 10, which is the answer."
 * 2. Progression:
 *    - Brute: for every (i, j) pair track the min height: O(n^2).
 *    - Better: PSE and NSE arrays with monotonic stacks: O(n), 3 passes.
 *    - Optimal: ONE pass. When bar i pops bar t from the stack, i is t's NSE and the new
 *      stack top is t's PSE, so compute t's area right then.
 * 3. Approaches at a glance:
 *    | Approach                    | Time   | Space |
 *    |-----------------------------|--------|-------|
 *    | All pairs with running min  | O(n^2) | O(1)  |
 *    | PSE + NSE arrays            | O(3n)  | O(n)  |
 *    | Single-pass stack           | O(n)   | O(n)  |
 * =====================================================================================
 */
public class P312_LargestRectangleHistogram {

    // =================================================================================
    // * APPROACH 1 — BRUTE: every range with its minimum height
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For each start i, I extend j and keep the minimum height in [i..j]. The rectangle
    // ?    over that range has area min * (j - i + 1). I keep the maximum. O(n^2)."
    //
    // * DRY RUN (h = [2, 1, 5, 6, 2, 3])
    //   For a fixed left edge i, mn is the lowest bar seen so far, which is the tallest
    //   rectangle that can span i..j; its area is mn * (j - i + 1). Only the rows where
    //   the best improves are shown.
    //    i | j | bars            | mn | width | area      | best
    //    0 | 0 | [2]             | 2  |   1   |  2*1 =  2 |  2
    //    0 | 2 | [2, 1, 5]       | 1  |   3   |  1*3 =  3 |  3
    //    0 | 3 | [2, 1, 5, 6]    | 1  |   4   |  1*4 =  4 |  4
    //    0 | 4 | ...5 bars       | 1  |   5   |  1*5 =  5 |  5
    //    0 | 5 | all 6 bars      | 1  |   6   |  1*6 =  6 |  6
    //    2 | 3 | [5, 6]          | 5  |   2   |  5*2 = 10 | 10  <- the answer
    //   -> 10, the rectangle of height 5 across bars 5 and 6.
    //   All 21 subarrays are examined. The stack version instead asks, for each bar,
    //   how far it can extend before a shorter bar stops it — one pass, because the
    //   answer is always "some bar's full height times its reach".
    //   ([2, 4] gives 4: the single bar of height 4 beats 2*2.)
    //
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static int largestBrute(int[] h) {
        int best = 0;
        for (int i = 0; i < h.length; i++) {
            int mn = Integer.MAX_VALUE;
            for (int j = i; j < h.length; j++) {
                mn = Math.min(mn, h[j]);
                best = Math.max(best, mn * (j - i + 1));
            }
        }
        return best;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: previous/next smaller element arrays
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "If bar i is the shortest bar of a rectangle, the rectangle can stretch until the
    // ?    previous smaller bar on the left and the next smaller bar on the right. I compute
    // ?    both for all bars with monotonic stacks, then the area for bar i is h[i] *
    // ?    (nse[i] - pse[i] - 1). Three O(n) passes."
    //
    // * DRY RUN ([2, 1, 5, 6, 2, 3])
    //   i | h | pse | nse | width | area
    //   0 | 2 | -1  |  1  |   1   |  2
    //   1 | 1 | -1  |  6  |   6   |  6
    //   2 | 5 |  1  |  4  |   2   | 10   <- best
    //   3 | 6 |  2  |  4  |   1   |  6
    //   4 | 2 |  1  |  6  |   4   |  8
    //   5 | 3 |  4  |  6  |   1   |  3
    //
    // * COMPLEXITY: Time O(3n), Space O(n).
    // =================================================================================
    static int largestPseNse(int[] h) {
        int n = h.length;
        int[] pse = new int[n], nse = new int[n];
        Deque<Integer> st = new ArrayDeque<>();
        for (int i = 0; i < n; i++) {
            while (!st.isEmpty() && h[st.peek()] >= h[i]) st.pop();
            pse[i] = st.isEmpty() ? -1 : st.peek();
            st.push(i);
        }
        st.clear();
        for (int i = n - 1; i >= 0; i--) {
            while (!st.isEmpty() && h[st.peek()] >= h[i]) st.pop();
            nse[i] = st.isEmpty() ? n : st.peek();
            st.push(i);
        }
        int best = 0;
        for (int i = 0; i < n; i++) best = Math.max(best, h[i] * (nse[i] - pse[i] - 1));
        return best;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: single pass monotonic increasing stack
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I keep a stack of indices with increasing heights. When the current bar is
    // ?    shorter than the bar at the top, that top bar can't extend further right, so the
    // ?    current index is its next smaller. After popping it, the new top is its previous
    // ?    smaller. So its width is i - newTop - 1, and I compute its area immediately. At the
    // ?    end I process the remaining bars with i = n as the right boundary. Each index is
    // ?    pushed and popped once: O(n)."
    //
    // * DRY RUN ([2, 1, 5, 6, 2, 3])
    //   i=1 (1): pop 2 (idx0): width = 1 -> area 2
    //   i=4 (2): pop 6 (idx3): left=2 -> width 1 -> 6 ; pop 5 (idx2): left=1 -> width 2 -> 10
    //   end (i=6): pop 3 (idx5): left=4 -> 3 ; pop 2 (idx4): left=1 -> width 4 -> 8 ;
    //              pop 1 (idx1): empty -> width 6 -> 6
    //   best = 10
    //
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static int largestRectangleArea(int[] h) {
        Deque<Integer> st = new ArrayDeque<>();
        int best = 0, n = h.length;
        for (int i = 0; i <= n; i++) {
            int cur = (i == n) ? 0 : h[i];           // sentinel 0 flushes the stack at the end
            while (!st.isEmpty() && h[st.peek()] > cur) {
                int height = h[st.pop()];            // bar whose rectangle is now bounded
                int left = st.isEmpty() ? -1 : st.peek();   // previous smaller
                best = Math.max(best, height * (i - left - 1));   // i = next smaller
            }
            st.push(i);
        }
        return best;
    }

    public static void main(String[] args) {
        int[] a = {2, 1, 5, 6, 2, 3}, b = {2, 4};
        System.out.println(largestBrute(a) + " " + largestPseNse(a) + " " + largestRectangleArea(a));   // 10 x3
        System.out.println(largestBrute(b) + " " + largestPseNse(b) + " " + largestRectangleArea(b));   // 4 x3
    }
}
