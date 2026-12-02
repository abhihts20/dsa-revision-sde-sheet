package a2z.m10_greedy;

/**
 * =====================================================================================
 * #262 Jump Game - I
 * https://takeuforward.org/practice/dsa/jump-game---i
 * =====================================================================================
 *
 * PROBLEM
 *   nums[i] = maximum jump length from i. Starting at index 0, can you reach the last
 *   index?
 *     [3, 2, 1, 0, 4]  ->  false   (every path gets stuck at index 3)
 *     [2, 3, 1, 1, 4]  ->  true
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression: "Recursion trying every jump length: exponential. DP / memo: can[i] =
 *    any reachable j in (i, i+nums[i]] with can[j], O(n^2). Greedy: track the furthest
 *    index reachable so far, O(n)."
 * 2. KEY INSIGHT: "If I can reach index i, I can reach every index before it. So the set
 *    of reachable indices is a prefix [0, maxReach]. Walk i forward; if i ever exceeds
 *    maxReach, I'm stuck."
 * 3. Approaches at a glance:
 *    | Approach              | Time    | Space |
 *    |-----------------------|---------|-------|
 *    | Recursion             | O(2^n)* | O(n)  |
 *    | DP from the right     | O(n^2)  | O(n)  |
 *    | Greedy max reach      | O(n)    | O(1)  |
 * =====================================================================================
 */
public class P262_JumpGameI {

    // =================================================================================
    // * APPROACH 1 — BRUTE: recursion over all jump lengths
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "From index i, try every jump of length 1..nums[i] and recurse. If any path reaches
    // ?    the last index, return true. Exponential without memoisation."
    // * COMPLEXITY: Time exponential, Space O(n) recursion.
    // =================================================================================
    static boolean canJumpRecursive(int[] nums, int i) {
        if (i >= nums.length - 1) return true;
        for (int step = 1; step <= nums[i]; step++) {
            if (canJumpRecursive(nums, i + step)) return true;
        }
        return false;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: DP from the right
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "good[i] means the end is reachable from i. good[last] is true. Going right to
    // ?    left, good[i] is true if any j within nums[i] steps has good[j]. O(n^2) time,
    // ?    O(n) space."
    // * COMPLEXITY: Time O(n^2), Space O(n).
    // =================================================================================
    static boolean canJumpDp(int[] nums) {
        int n = nums.length;
        boolean[] good = new boolean[n];
        good[n - 1] = true;
        for (int i = n - 2; i >= 0; i--) {
            for (int j = i + 1; j <= Math.min(n - 1, i + nums[i]); j++) {
                if (good[j]) { good[i] = true; break; }
            }
        }
        return good[0];
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: greedy maximum reach
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I keep maxReach, the furthest index I can reach so far. Walking i from 0: if i is
    // ?    beyond maxReach, I can't even stand on i, so I return false. Otherwise I update
    // ?    maxReach = max(maxReach, i + nums[i]). If I get through the array, or maxReach
    // ?    covers the last index, the answer is true. One pass, O(1) space."
    //
    // * DRY RUN ([3, 2, 1, 0, 4])
    //   i | i > maxReach? | maxReach
    //   0 | no            | 3
    //   1 | no            | max(3, 3) = 3
    //   2 | no            | max(3, 3) = 3
    //   3 | no            | max(3, 3) = 3
    //   4 | 4 > 3 YES     -> false
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static boolean canJump(int[] nums) {
        int maxReach = 0;
        for (int i = 0; i < nums.length; i++) {
            if (i > maxReach) return false;          // index i is unreachable
            maxReach = Math.max(maxReach, i + nums[i]);
            if (maxReach >= nums.length - 1) return true;
        }
        return true;
    }

    public static void main(String[] args) {
        int[] a = {3, 2, 1, 0, 4}, b = {2, 3, 1, 1, 4};
        System.out.println(canJumpRecursive(a, 0) + " " + canJumpDp(a) + " " + canJump(a)); // false x3
        System.out.println(canJumpRecursive(b, 0) + " " + canJumpDp(b) + " " + canJump(b)); // true x3
    }
}
