package a2z.m12_stackqueue.faqs;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * =====================================================================================
 * #311 Trapping Rainwater
 * https://takeuforward.org/practice/dsa/trapping-rainwater
 * =====================================================================================
 *
 * PROBLEM
 *   Bar heights (width 1). Return how much rain water is trapped.
 *     [4, 2, 0, 3, 2, 5]  ->  9
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. KEY FORMULA: "Water above bar i = min(maxLeft(i), maxRight(i)) - height[i], where
 *    maxLeft/maxRight include i itself. The water level at i is limited by the shorter of
 *    the tallest walls on each side."
 * 2. Progression:
 *    - Brute: compute maxLeft/maxRight by scanning for each i: O(n^2).
 *    - Better: prefix-max and suffix-max arrays: O(n) time, O(n) space.
 *    - Optimal: two pointers, O(n) time and O(1) space. Move the side with the smaller max:
 *      that side's water is decided by its own max, since the other side is guaranteed to
 *      be at least as tall.
 *    - Alternative: monotonic stack, filling water layer by layer between walls, O(n).
 * 3. Approaches at a glance:
 *    | Approach              | Time   | Space |
 *    |-----------------------|--------|-------|
 *    | Scan both sides per i | O(n^2) | O(1)  |
 *    | Prefix/suffix max     | O(n)   | O(n)  |
 *    | Monotonic stack       | O(n)   | O(n)  |
 *    | Two pointers          | O(n)   | O(1)  |
 * =====================================================================================
 */
public class P311_TrappingRainwater {

    // =================================================================================
    // * APPROACH 1 — BRUTE: for each bar, find the tallest walls on both sides
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For each index, I scan left for the maximum height and right for the maximum
    // ?    height, and add min(leftMax, rightMax) - height[i]. O(n^2)."
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static int trapBrute(int[] h) {
        int water = 0;
        for (int i = 0; i < h.length; i++) {
            int lMax = 0, rMax = 0;
            for (int j = i; j >= 0; j--) lMax = Math.max(lMax, h[j]);
            for (int j = i; j < h.length; j++) rMax = Math.max(rMax, h[j]);
            water += Math.min(lMax, rMax) - h[i];
        }
        return water;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: precompute prefix-max and suffix-max arrays
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The repeated scans compute the same maxima. I precompute leftMax[i] for every
    // ?    index going left to right and rightMax[i] going right to left. Then each bar's
    // ?    water is min(leftMax[i], rightMax[i]) - h[i]. Three linear passes, O(n) space."
    //
    // * DRY RUN ([4, 2, 0, 3, 2, 5])
    //   leftMax  = [4, 4, 4, 4, 4, 5]
    //   rightMax = [5, 5, 5, 5, 5, 5]
    //   water    = [0, 2, 4, 1, 2, 0] -> 9
    //
    // * COMPLEXITY: Time O(3n), Space O(2n).
    // =================================================================================
    static int trapPrefix(int[] h) {
        int n = h.length;
        if (n == 0) return 0;
        int[] lMax = new int[n], rMax = new int[n];
        lMax[0] = h[0];
        for (int i = 1; i < n; i++) lMax[i] = Math.max(lMax[i - 1], h[i]);
        rMax[n - 1] = h[n - 1];
        for (int i = n - 2; i >= 0; i--) rMax[i] = Math.max(rMax[i + 1], h[i]);
        int water = 0;
        for (int i = 0; i < n; i++) water += Math.min(lMax[i], rMax[i]) - h[i];
        return water;
    }

    // =================================================================================
    // * APPROACH 3 — Monotonic stack (fill water layer by layer)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I keep a stack of indices with decreasing heights. When a taller bar arrives, it
    // ?    forms a basin with the bar under the popped one: the popped bar is the floor, the
    // ?    new stack top is the left wall, and the current bar is the right wall. Water
    // ?    added = (min(left, right) - floor) * width. This fills horizontal layers. O(n)."
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static int trapStack(int[] h) {
        Deque<Integer> st = new ArrayDeque<>();
        int water = 0;
        for (int i = 0; i < h.length; i++) {
            while (!st.isEmpty() && h[i] > h[st.peek()]) {
                int floor = st.pop();
                if (st.isEmpty()) break;             // no left wall -> water spills out
                int left = st.peek();
                int width = i - left - 1;
                int bounded = Math.min(h[left], h[i]) - h[floor];
                water += width * bounded;
            }
            st.push(i);
        }
        return water;
    }

    // =================================================================================
    // * APPROACH 4 — OPTIMAL: two pointers
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I keep pointers at both ends with running leftMax and rightMax. If leftMax is
    // ?    smaller than rightMax, the water at the left pointer is decided by leftMax: some
    // ?    wall on the right is at least as tall, so the right side won't be the limit. So I
    // ?    add leftMax - h[l] and move l right. Otherwise I do the mirror on the right side.
    // ?    Each step settles one bar: O(n) time, O(1) space."
    //
    // * DRY RUN ([4, 2, 0, 3, 2, 5])
    //   l r | lMax rMax | move  | water added
    //   0 5 |  4    5   | left  | 4-4 = 0
    //   1 5 |  4    5   | left  | 4-2 = 2
    //   2 5 |  4    5   | left  | 4-0 = 4
    //   3 5 |  4    5   | left  | 4-3 = 1
    //   4 5 |  4    5   | left  | 4-2 = 2
    //   l == r stop -> total 9
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static int trap(int[] h) {
        int l = 0, r = h.length - 1, lMax = 0, rMax = 0, water = 0;
        while (l < r) {
            lMax = Math.max(lMax, h[l]);
            rMax = Math.max(rMax, h[r]);
            if (lMax < rMax) {
                water += lMax - h[l];                // left side is the limiting wall
                l++;
            } else {
                water += rMax - h[r];                // right side is the limiting wall
                r--;
            }
        }
        return water;
    }

    public static void main(String[] args) {
        int[] a = {4, 2, 0, 3, 2, 5}, b = {0, 1, 0, 2, 1, 0, 1, 3, 2, 1, 2, 1};
        System.out.println(trapBrute(a) + " " + trapPrefix(a) + " " + trapStack(a) + " " + trap(a));   // 9 x4
        System.out.println(trapBrute(b) + " " + trapPrefix(b) + " " + trapStack(b) + " " + trap(b));   // 6 x4
    }
}
