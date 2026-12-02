package a2z.m07_recursion.subsequences;

/**
 * =====================================================================================
 * #178 Count all subsequences with sum K
 * https://takeuforward.org/practice/dsa/count-all-subsequences-with-sum-k
 * =====================================================================================
 *
 * PROBLEM
 *   Return how many NON-EMPTY subsequences of nums have sum exactly k.
 *     Input : nums = [1, 2, 3, 3], k = 6  ->  Output: 3
 *       [1,2,3] (first 3), [1,2,3] (second 3), [3,3]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Pattern: "Pick / not-pick for COUNTING: base case returns 1 or 0 and each call
 *    returns pickCount + notPickCount." (Equal values at different indices count as
 *    different subsequences.)
 * 2. Progression: "Recursion O(2^n). Memoise on (index, remaining) -> O(n*k). Space-
 *    optimised 1D DP, O(k) (DP module #459)."
 * 3. Non-empty: with positive numbers and k > 0, the empty subsequence never has sum k,
 *    so no special handling is needed. Mention it for k = 0 (subtract 1).
 * 4. Approaches at a glance:
 *    | Approach                | Time     | Space   |
 *    |-------------------------|----------|---------|
 *    | Pick/not-pick count     | O(2^n)   | O(n)    |
 *    | Memoization             | O(n * k) | O(n * k)|
 *    | 1D DP                   | O(n * k) | O(k)    |
 * =====================================================================================
 */
public class P178_CountSubsequencesSumK {

    // =================================================================================
    // * APPROACH 1 — Pick / Not-pick counting recursion
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "count(i, rem) returns how many subsequences of nums[i..] sum to rem. At the end
    // ?    of the array I return 1 if rem is 0, else 0. Otherwise the count is
    // ?    count(i+1, rem - nums[i]) for picking plus count(i+1, rem) for skipping. With
    // ?    positive numbers I can return 0 early once rem goes negative. O(2^n) time."
    //
    // * DRY RUN (nums = [1, 2, 3, 3], k = 6) — leaves that reach rem 0:
    //   pick 1, pick 2, pick 3(idx2), skip 3(idx3) -> 1
    //   pick 1, pick 2, skip 3(idx2), pick 3(idx3) -> 1
    //   skip 1, skip 2, pick 3, pick 3            -> 1      total 3
    //
    // * COMPLEXITY: Time O(2^n), Space O(n) recursion.
    // =================================================================================
    static int countRecursive(int[] nums, int k) {
        return count(nums, 0, k);
    }

    private static int count(int[] nums, int i, int rem) {
        if (rem < 0) return 0;                       // pruning (valid for positive numbers)
        if (i == nums.length) return rem == 0 ? 1 : 0;
        return count(nums, i + 1, rem - nums[i])     // pick
                + count(nums, i + 1, rem);           // not pick
    }

    // =================================================================================
    // * APPROACH 2 — Memoization on (index, remaining)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The recursion's result depends only on (i, rem), and there are n * (k + 1) such
    // ?    states. Caching them turns exponential into O(n * k)."
    // * COMPLEXITY: Time O(n * k), Space O(n * k) + O(n) stack.
    // =================================================================================
    static int countMemo(int[] nums, int k) {
        Integer[][] memo = new Integer[nums.length + 1][k + 1];
        return countM(nums, 0, k, memo);
    }

    private static int countM(int[] nums, int i, int rem, Integer[][] memo) {
        if (rem < 0) return 0;
        if (i == nums.length) return rem == 0 ? 1 : 0;
        if (memo[i][rem] != null) return memo[i][rem];
        return memo[i][rem] = countM(nums, i + 1, rem - nums[i], memo) + countM(nums, i + 1, rem, memo);
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: 1D DP over sums
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Bottom-up: ways[s] = number of subsequences of the processed prefix with sum s,
    // ?    starting with ways[0] = 1 for the empty subsequence. For each number x, going
    // ?    from s = k down to x, I add ways[s - x] to ways[s]. The downward order makes
    // ?    sure each element is used at most once. O(n * k) time, O(k) space."
    //
    // * DRY RUN (nums = [1, 2, 3, 3], k = 6)   ways index 0..6
    //   start      : [1,0,0,0,0,0,0]
    //   x=1        : [1,1,0,0,0,0,0]
    //   x=2        : [1,1,1,1,0,0,0]
    //   x=3        : [1,1,1,2,1,1,1]
    //   x=3        : [1,1,1,3,2,2,3]   -> ways[6] = 3
    //
    // * COMPLEXITY: Time O(n * k), Space O(k).
    // =================================================================================
    static int countDp(int[] nums, int k) {
        int[] ways = new int[k + 1];
        ways[0] = 1;
        for (int x : nums) {
            for (int s = k; s >= x; s--) ways[s] += ways[s - x];
        }
        return ways[k];
    }

    public static void main(String[] args) {
        int[] a = {1, 2, 3, 3};
        System.out.println("Recursion: " + countRecursive(a, 6)); // 3
        System.out.println("Memo     : " + countMemo(a, 6));      // 3
        System.out.println("1D DP    : " + countDp(a, 6));        // 3
    }
}
