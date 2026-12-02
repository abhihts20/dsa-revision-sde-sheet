package a2z.m07_recursion.medium;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * =====================================================================================
 * #182 Subsets I  (subset sums)
 * https://takeuforward.org/practice/dsa/subsets-i
 * =====================================================================================
 *
 * PROBLEM
 *   Return the sums of all 2^n subsets of nums (any order).
 *     Input : [1, 4]  ->  Output: [0, 1, 4, 5]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression: "Generate every subset explicitly and sum it: O(n * 2^n). Better:
 *    carry the running SUM in the recursion instead of the subset itself, O(2^n),
 *    which is optimal since there are 2^n outputs. An iterative doubling approach gives
 *    the same O(2^n)."
 * 2. KEY INSIGHT: "I don't need the subset, only its sum, so pass sum + nums[i] when
 *    picking and sum when not picking."
 * 3. Approaches at a glance:
 *    | Approach                        | Time        | Space          |
 *    |---------------------------------|-------------|----------------|
 *    | Bitmask: build & sum each       | O(n * 2^n)  | O(1) extra     |
 *    | Pick/not-pick carrying sum      | O(2^n)      | O(n) recursion |
 *    | Iterative doubling              | O(2^n)      | O(1) extra     |
 * =====================================================================================
 */
public class P182_SubsetSums {

    // =================================================================================
    // * APPROACH 1 — BRUTE: bitmask, sum each subset from scratch
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Every mask from 0 to 2^n - 1 is a subset; I add up the elements whose bits are
    // ?    set. O(n * 2^n)."
    // * DRY RUN ([1,4]): 00 -> 0, 01 -> 1, 10 -> 4, 11 -> 5
    // * COMPLEXITY: Time O(n * 2^n), Space O(1) extra.
    // =================================================================================
    static List<Integer> subsetSumsBitmask(int[] nums) {
        int n = nums.length;
        List<Integer> res = new ArrayList<>();
        for (int mask = 0; mask < (1 << n); mask++) {
            int sum = 0;
            for (int j = 0; j < n; j++) if ((mask >> j & 1) == 1) sum += nums[j];
            res.add(sum);
        }
        return res;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: pick / not-pick carrying only the sum
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "With recursion, f(i, sum): at the end of the array I record sum. Otherwise I
    // ?    recurse with f(i+1, sum + nums[i]) for picking and f(i+1, sum) for not picking.
    // ?    Each of the 2^n leaves is reached with O(1) work per call, so O(2^n), which is
    // ?    the output size."
    //
    // * DRY RUN ([1, 4])
    //              f(0,0)
    //         pick/      \skip
    //       f(1,1)        f(1,0)
    //      /     \       /     \
    //   (5)     (1)    (4)     (0)
    //
    // * COMPLEXITY: Time O(2^n), Space O(n) recursion (+ output).
    // =================================================================================
    static List<Integer> subsetSums(int[] nums) {
        List<Integer> res = new ArrayList<>();
        solve(nums, 0, 0, res);
        return res;
    }

    private static void solve(int[] nums, int i, int sum, List<Integer> res) {
        if (i == nums.length) {
            res.add(sum);                            // one subset's sum
            return;
        }
        solve(nums, i + 1, sum + nums[i], res);      // pick nums[i]
        solve(nums, i + 1, sum, res);                // not pick
    }

    // =================================================================================
    // * APPROACH 3 — Iterative doubling
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Start with sums = [0]. For each number x, for every sum s already present, add
    // ?    s + x. Each element doubles the list. O(2^n) total."
    // * DRY RUN: [0] -> x=1 -> [0,1] -> x=4 -> [0,1,4,5]
    // * COMPLEXITY: Time O(2^n), Space O(1) extra.
    // =================================================================================
    static List<Integer> subsetSumsIterative(int[] nums) {
        List<Integer> sums = new ArrayList<>();
        sums.add(0);
        for (int x : nums) {
            int size = sums.size();
            for (int i = 0; i < size; i++) sums.add(sums.get(i) + x);
        }
        return sums;
    }

    public static void main(String[] args) {
        int[] a = {1, 4};
        List<Integer> r = subsetSums(a);
        Collections.sort(r);
        System.out.println("Bitmask  : " + subsetSumsBitmask(a));   // [0, 1, 4, 5]
        System.out.println("Recursion: " + r);                      // [0, 1, 4, 5]
        System.out.println("Iterative: " + subsetSumsIterative(a)); // [0, 1, 4, 5]
    }
}
