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
    //
    // * DRY RUN (h = [4, 2, 0, 3, 2, 5])
    //   Water above bar i is bounded by the tallest wall on each side:
    //   min(lMax, rMax) - h[i], where lMax and rMax INCLUDE bar i itself, which is what
    //   keeps the result at 0 rather than negative for a bar that is its own wall.
    //    i | h[i] | lMax | rMax | min - h[i]    | water
    //    0 |  4   |  4   |  5   | 4 - 4 = 0     |  0
    //    1 |  2   |  4   |  5   | 4 - 2 = 2     |  2
    //    2 |  0   |  4   |  5   | 4 - 0 = 4     |  6
    //    3 |  3   |  4   |  5   | 4 - 3 = 1     |  7
    //    4 |  2   |  4   |  5   | 4 - 2 = 2     |  9
    //    5 |  5   |  5   |  5   | 5 - 5 = 0     |  9
    //   -> 9. Each bar rescans the entire array to both sides, so the same two maxima
    //   are recomputed n times; precomputing the prefix and suffix maxima once turns
    //   this into O(n).
    //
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
    //
    // * DRY RUN (h = [4, 2, 0, 3, 2, 5]; the stack holds INDICES, top first)
    //   This one fills water in horizontal layers: a bar taller than the stack top
    //   closes a basin whose floor is the popped bar and whose left wall is the new top.
    //    i | stack before | action
    //    0 | []           | push 0                            -> [0]
    //    1 | [0]          | 2 > 4 ? no, push 1                -> [1, 0]
    //    2 | [1, 0]       | 0 > 2 ? no, push 2                -> [2, 1, 0]
    //    3 | [2, 1, 0]    | 3 > 0 -> floor 2 (h=0), left 1 (h=2),
    //      |              |   width 3-1-1 = 1, bounded min(2,3)-0 = 2, += 2  (water 2)
    //      | [1, 0]       | 3 > 2 -> floor 1 (h=2), left 0 (h=4),
    //      |              |   width 3-0-1 = 2, bounded min(4,3)-2 = 1, += 2  (water 4)
    //      | [0]          | 3 > 4 ? no, push 3                -> [3, 0]
    //    4 | [3, 0]       | 2 > 3 ? no, push 4                -> [4, 3, 0]
    //    5 | [4, 3, 0]    | 5 > 2 -> floor 4 (h=2), left 3 (h=3),
    //      |              |   width 5-3-1 = 1, bounded min(3,5)-2 = 1, += 1  (water 5)
    //      | [3, 0]       | 5 > 3 -> floor 3 (h=3), left 0 (h=4),
    //      |              |   width 5-0-1 = 4, bounded min(4,5)-3 = 1, += 4  (water 9)
    //      | [0]          | 5 > 4 -> floor 0, stack now EMPTY -> break (no left wall,
    //      |              |   so that water spills off the left edge), push 5
    //   -> 9, the same total the other approaches give, but accumulated in layers
    //   rather than column by column. The empty-stack break is the case to mention:
    //   without it, a bar with nothing to its left would be treated as a basin.
    //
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
