package a2z.m10_greedy;

import java.util.Arrays;

/**
 * =====================================================================================
 * #271 Candy
 * https://takeuforward.org/practice/dsa/candy
 * =====================================================================================
 *
 * PROBLEM
 *   Children in a line with ratings. Each gets >= 1 candy; a child with a HIGHER rating
 *   than a neighbour gets MORE candies than that neighbour. Minimise the total.
 *     [1, 2, 2]  ->  4   (1, 2, 1)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression:
 *    - Two arrays: left[i] satisfies the left-neighbour rule, right[i] the right-neighbour
 *      rule; answer = sum of max(left[i], right[i]). O(n) time, O(2n) space.
 *    - One array: compute left, then sweep from the right keeping a running 'right'
 *      value. O(n) time, O(n) space.
 *    - Optimal slope method: count lengths of increasing and decreasing runs (peaks and
 *      valleys) in one pass, O(n) time and O(1) space.
 * 2. KEY INSIGHT: "Each child must satisfy two independent constraints (left and right).
 *    Solve each direction greedily, then take the max per child."
 * 3. Approaches at a glance:
 *    | Approach              | Time | Space |
 *    |-----------------------|------|-------|
 *    | left[] + right[]      | O(3n)| O(2n) |
 *    | left[] + running right| O(2n)| O(n)  |
 *    | Slope (up/down runs)  | O(n) | O(1)  |
 * =====================================================================================
 */
public class P271_Candy {

    // =================================================================================
    // * APPROACH 1 — left[] and right[] passes
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "First, a left-to-right pass: everyone starts with 1, and if a child's rating beats
    // ?    the left neighbour's, they get left neighbour + 1. Second, a right-to-left pass
    // ?    for the right neighbour rule. A child must satisfy both, so they get the max of
    // ?    the two values, and I sum those. O(n) time, O(n) space."
    //
    // * DRY RUN ([1, 2, 2])
    //   left  = [1, 2, 1]
    //   right = [1, 1, 1]
    //   max   = [1, 2, 1] -> 4
    //
    // * COMPLEXITY: Time O(3n), Space O(2n).
    // =================================================================================
    static int candyTwoArrays(int[] r) {
        int n = r.length;
        int[] left = new int[n], right = new int[n];
        Arrays.fill(left, 1);
        Arrays.fill(right, 1);
        for (int i = 1; i < n; i++) if (r[i] > r[i - 1]) left[i] = left[i - 1] + 1;
        for (int i = n - 2; i >= 0; i--) if (r[i] > r[i + 1]) right[i] = right[i + 1] + 1;
        int sum = 0;
        for (int i = 0; i < n; i++) sum += Math.max(left[i], right[i]);
        return sum;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: left[] + a running right value
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The right array is only used once per index while sweeping right to left, so I
    // ?    replace it with one running variable. O(n) space for left only."
    // * COMPLEXITY: Time O(2n), Space O(n).
    // =================================================================================
    static int candyOneArray(int[] r) {
        int n = r.length;
        int[] left = new int[n];
        Arrays.fill(left, 1);
        for (int i = 1; i < n; i++) if (r[i] > r[i - 1]) left[i] = left[i - 1] + 1;
        int sum = left[n - 1], right = 1;
        for (int i = n - 2; i >= 0; i--) {
            right = (r[i] > r[i + 1]) ? right + 1 : 1;
            sum += Math.max(left[i], right);
        }
        return sum;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: slope counting (up runs and down runs), O(1) space
    // =================================================================================
    // ? INTUITION
    // ?   Walk the ratings as a mountain range.
    // ?     equal neighbour   -> reset: this child gets 1.
    // ?     increasing run    -> candies 2, 3, ..., peak; add each.
    // ?     decreasing run    -> candies 1, 2, ..., down (counted from the bottom); add each.
    // ?   If the decreasing run is LONGER than the increasing run before it, the peak must be
    // ?   raised: add (down - peak) extra to the peak.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For O(1) space, I count slopes. I start with 1 candy for the first child. When the
    // ?    rating stays equal, the child gets 1 and nothing carries over. On an upward run I
    // ?    give 2, 3, 4 and so on, adding each and remembering the peak value. On a downward
    // ?    run I count its length and add 1, 2, 3, as if building from the bottom. If the
    // ?    downward run gets longer than the peak, the peak child needs one more each time,
    // ?    so I add the difference. Total is O(n) with O(1) space."
    //
    // * DRY RUN ([1, 3, 5, 2, 1])
    //   start sum = 1
    //   up: 3 -> peak=2 sum=3 ; 5 -> peak=3 sum=6
    //   down: 2 -> down=1 sum=7 ; 1 -> down=2 sum=9
    //   down (2) <= peak (3) -> no peak fix  -> 9   (candies: 1,2,3,2,1)
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static int candySlope(int[] r) {
        int n = r.length, sum = 1, i = 1;
        while (i < n) {
            if (r[i] == r[i - 1]) {                  // flat: this child resets to 1
                sum += 1;
                i++;
                continue;
            }
            int peak = 1;
            while (i < n && r[i] > r[i - 1]) {       // climbing
                peak++;
                sum += peak;
                i++;
            }
            int down = 1;
            while (i < n && r[i] < r[i - 1]) {       // descending
                sum += down;
                down++;
                i++;
            }
            if (down > peak) sum += down - peak;     // peak must exceed the longer descent
        }
        return sum;
    }

    public static void main(String[] args) {
        int[][] tests = {{1, 2, 2}, {1, 0, 2}, {1, 3, 5, 2, 1}, {1, 2, 3, 4, 3, 2, 1, 0}};
        for (int[] t : tests) {
            System.out.println(Arrays.toString(t) + " -> " + candyTwoArrays(t) + " " + candyOneArray(t) + " " + candySlope(t));
        }
    }
}
