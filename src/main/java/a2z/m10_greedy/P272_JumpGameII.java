package a2z.m10_greedy;

import java.util.Arrays;

/**
 * =====================================================================================
 * #272 Jump Game II
 * https://takeuforward.org/practice/dsa/jump-game-ii
 * =====================================================================================
 *
 * PROBLEM
 *   nums[i] = max jump from i. Return the MINIMUM number of jumps to reach the last index
 *   (always reachable).
 *     [2, 3, 0, 1, 4]  ->  2   (0 -> 1 -> 4)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression: "Recursion trying all jumps: exponential. DP: dp[i] = min jumps to reach
 *    i, O(n^2). Greedy BFS-by-levels: O(n)."
 * 2. KEY INSIGHT (greedy): "Think of BFS levels. All indices reachable with k jumps form a
 *    contiguous window [l, r]. The next window is [r + 1, max(i + nums[i]) for i in
 *    [l, r]]. Count how many windows I need until r covers the last index."
 * 3. Approaches at a glance:
 *    | Approach              | Time       | Space |
 *    |-----------------------|------------|-------|
 *    | Recursion             | exponential| O(n)  |
 *    | DP (min jumps to i)   | O(n^2)     | O(n)  |
 *    | Greedy level windows  | O(n)       | O(1)  |
 * =====================================================================================
 */
public class P272_JumpGameII {

    // =================================================================================
    // * APPROACH 1 — BRUTE: recursion over every jump length
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "From index i, try every jump length and take 1 + the minimum over the results. At
    // ?    or past the last index, 0 more jumps are needed. Exponential time."
    // * COMPLEXITY: Time exponential, Space O(n).
    // =================================================================================
    static int jumpRecursive(int[] nums, int i) {
        if (i >= nums.length - 1) return 0;
        int best = Integer.MAX_VALUE;
        for (int step = 1; step <= nums[i]; step++) {
            int sub = jumpRecursive(nums, i + step);
            if (sub != Integer.MAX_VALUE) best = Math.min(best, 1 + sub);
        }
        return best;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: DP forward
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "dp[i] is the minimum jumps to reach i, with dp[0] = 0. From each reachable i, I
    // ?    relax every index i+1 .. i+nums[i] with dp[i] + 1. O(n^2) time, O(n) space."
    // * DRY RUN ([2,3,0,1,4]): dp = [0,1,1,2,2] -> 2
    // * COMPLEXITY: Time O(n^2), Space O(n).
    // =================================================================================
    static int jumpDp(int[] nums) {
        int n = nums.length;
        int[] dp = new int[n];
        Arrays.fill(dp, Integer.MAX_VALUE);
        dp[0] = 0;
        for (int i = 0; i < n; i++) {
            if (dp[i] == Integer.MAX_VALUE) continue;
            for (int j = i + 1; j <= Math.min(n - 1, i + nums[i]); j++) {
                dp[j] = Math.min(dp[j], dp[i] + 1);
            }
        }
        return dp[n - 1];
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: greedy BFS levels (window [l, r])
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I think of it as BFS where each level is a range of indices reachable with the
    // ?    same number of jumps. Start with the range [0, 0] and 0 jumps. While the range's
    // ?    right end hasn't reached the last index, I compute the farthest index reachable
    // ?    from any index in the current range; the next range is r + 1 to that farthest
    // ?    point, and the jump count goes up by one. Each index is scanned once: O(n) time,
    // ?    O(1) space."
    //
    // * DRY RUN ([2, 3, 0, 1, 4])
    //   jumps | window [l, r] | farthest from window
    //     0   |   [0, 0]      | 0 + 2 = 2
    //     1   |   [1, 2]      | max(1+3, 2+0) = 4
    //     2   |   [3, 4]      | r = 4 >= last -> stop  -> 2 jumps
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static int jump(int[] nums) {
        int jumps = 0, l = 0, r = 0, n = nums.length;
        while (r < n - 1) {
            int farthest = 0;
            for (int i = l; i <= r; i++) farthest = Math.max(farthest, i + nums[i]);
            l = r + 1;                               // next level starts after this window
            r = farthest;
            jumps++;
        }
        return jumps;
    }

    public static void main(String[] args) {
        int[] a = {2, 3, 0, 1, 4}, b = {2, 3, 1, 1, 4};
        System.out.println(jumpRecursive(a, 0) + " " + jumpDp(a) + " " + jump(a));   // 2 2 2
        System.out.println(jumpRecursive(b, 0) + " " + jumpDp(b) + " " + jump(b));   // 2 2 2
    }
}
