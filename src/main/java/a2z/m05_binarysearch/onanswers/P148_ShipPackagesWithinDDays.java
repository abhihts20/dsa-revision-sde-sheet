package a2z.m05_binarysearch.onanswers;

/**
 * =====================================================================================
 * #148 Capacity to Ship Packages Within D Days
 * https://takeuforward.org/practice/dsa/capacity-to-ship-packages-within-d-days
 * =====================================================================================
 *
 * PROBLEM
 *   Packages must ship IN ORDER. Each day the ship carries a contiguous group whose
 *   total weight <= capacity. Return the minimum capacity to ship everything in `days`.
 *     Input : weights = [3, 2, 2, 4, 1, 4], days = 3  ->  Output: 6
 *       capacity 6: [3,2] [2,4] [1,4] -> 3 days ✓ ; capacity 5 needs 4 days ✗
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Answer range: [max(weights), sum(weights)].
 *    - Below max: the heaviest package can never be loaded.
 *    - At sum: everything ships in one day.
 * 2. Monotonic: "More capacity -> fewer (or equal) days. Find the smallest capacity whose
 *    day count <= D."
 * 3. Feasibility (greedy): "Load packages in order; when the next one doesn't fit, start
 *    a new day. Greedy filling minimises days for a fixed capacity."
 * 4. Pattern: this 'minimise the maximum load of contiguous groups' shape is the same as
 *    Book Allocation (#152), Painter's Partition (#150), Split Array Largest Sum (#157).
 * 5. Approaches at a glance:
 *    | Approach                    | Time                  | Space |
 *    |-----------------------------|-----------------------|-------|
 *    | Try every capacity max..sum | O((sum - max) * n)    | O(1)  |
 *    | Binary search on capacity   | O(n * log(sum - max)) | O(1)  |
 * =====================================================================================
 */
public class P148_ShipPackagesWithinDDays {

    // =================================================================================
    // * APPROACH 1 — BRUTE: try capacities upward from max(weights)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The capacity must be at least the heaviest package and at most the total weight.
    // ?    I try each capacity from the max upward, simulating the days greedily, and return
    // ?    the first one that needs at most D days."
    //
    // * DRY RUN (weights = [3, 2, 2, 4, 1, 4], days = 3)
    //   The scan starts at max = 4 (a capacity below the heaviest package can never
    //   ship it) and stops at sum = 16 (one day for everything).
    //    cap | greedy split                  | days needed | <= 3 ?
    //     4  | [3][2 2][4][1][4]             |      5      | no
    //     5  | [3 2][2][4 1][4]              |      4      | no
    //     6  | [3 2][2 4][1 4]               |      3      | YES -> return 6
    //   Raising the capacity can only merge days, never split them, so the days-needed
    //   column falls monotonically: the precondition for binary searching the capacity.
    //
    // * COMPLEXITY: Time O((sum - max) * n), Space O(1).
    // =================================================================================
    static int shipWithinDaysLinear(int[] weights, int days) {
        int max = 0, sum = 0;
        for (int w : weights) { max = Math.max(max, w); sum += w; }
        for (int cap = max; cap <= sum; cap++) {
            if (daysNeeded(weights, cap) <= days) return cap;
        }
        return sum;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: binary search on capacity
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I binary search the capacity between max(weights) and sum(weights). For a
    // ?    capacity mid, I simulate greedily: keep adding packages to today's load until the
    // ?    next one would exceed mid, then start a new day. If that takes at most D days,
    // ?    mid is feasible and I try smaller; otherwise larger. The simulation is O(n), so
    // ?    the total is O(n log(sum))."
    //
    // * DRY RUN (weights = [3, 2, 2, 4, 1, 4], days = 3)   range [4, 16], ans = 16
    //   low high mid | greedy loads                     | days | <=3? | action
    //    4   16  10  | [3,2,2] [4,1,4]                  |  2   | yes  | ans=10, high=9
    //    4    9   6  | [3,2] [2,4] [1,4]                |  3   | yes  | ans=6,  high=5
    //    4    5   4  | [3] [2,2] [4] [1] [4]            |  5   | no   | low=5
    //    5    5   5  | [3,2] [2] [4,1] [4]              |  4   | no   | low=6
    //   return 6
    //
    // * COMPLEXITY: Time O(n log(sum - max)), Space O(1).
    // =================================================================================
    static int shipWithinDays(int[] weights, int days) {
        int low = 0, high = 0;
        for (int w : weights) { low = Math.max(low, w); high += w; }
        int ans = high;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (daysNeeded(weights, mid) <= days) {
                ans = mid;                           // feasible; try a smaller ship
                high = mid - 1;
            } else {
                low = mid + 1;
            }
        }
        return ans;
    }

    // Greedy simulation: number of days needed with the given capacity.
    private static int daysNeeded(int[] weights, int cap) {
        int days = 1, load = 0;
        for (int w : weights) {
            if (load + w > cap) {                    // doesn't fit today -> ship tomorrow
                days++;
                load = w;
            } else {
                load += w;
            }
        }
        return days;
    }

    public static void main(String[] args) {
        int[] a = {3, 2, 2, 4, 1, 4};
        System.out.println("Linear: " + shipWithinDaysLinear(a, 3));                          // 6
        System.out.println("Binary: " + shipWithinDays(a, 3) + " " + shipWithinDays(new int[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10}, 5)); // 6 15
    }
}
