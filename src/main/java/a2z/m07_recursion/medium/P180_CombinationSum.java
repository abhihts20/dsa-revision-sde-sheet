package a2z.m07_recursion.medium;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * =====================================================================================
 * #180 Combination Sum
 * https://takeuforward.org/practice/dsa/combination-sum
 * =====================================================================================
 *
 * PROBLEM
 *   Distinct positive integers and a target: return all UNIQUE combinations summing to
 *   target. Each number may be used UNLIMITED times.
 *     Input : nums = [2, 3, 6, 7], target = 7  ->  Output: [[2, 2, 3], [7]]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Key difference from subsets: "Unlimited reuse means that after PICKING nums[i] I
 *    stay at index i (I may pick it again). After NOT picking, I move to i + 1 and never
 *    come back. That ordering guarantees each combination is produced once, in
 *    non-decreasing index order, so there are no duplicates like [2,3,2] vs [2,2,3]."
 * 2. Two equivalent formulations:
 *    - pick / not-pick (Striver's main explanation)
 *    - for-loop "choose the next element from i onward" (with sorting + break pruning)
 * 3. Complexity: exponential. A loose bound is O(2^t * k), with t = target/min(nums)
 *    the max depth and k the average combination length.
 * 4. Approaches at a glance:
 *    | Approach                         | Time (rough)   | Space        |
 *    |----------------------------------|----------------|--------------|
 *    | Pick (stay) / not pick (move)    | O(2^t * k)     | O(t) depth   |
 *    | Loop from i + sort + break prune | O(2^t * k)     | O(t) depth   |
 * =====================================================================================
 */
public class P180_CombinationSum {

    // =================================================================================
    // * APPROACH 1 — Pick (stay at i) / Not pick (move to i+1)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "At index i with remaining target t: if I pick nums[i] and it doesn't exceed t, I
    // ?    add it and recurse with the SAME index, because I can use it again. If I don't
    // ?    pick it, I move to i+1. When t hits 0 I record the combination; when I run past
    // ?    the array I stop. Because I never go back to earlier indices, each combination
    // ?    appears once. Time is exponential in target / smallest number."
    //
    // * DRY RUN (nums = [2, 3, 6, 7], target = 7) — successful paths
    //   pick 2 (5) -> pick 2 (3) -> skip 2 -> pick 3 (0) ✓ [2,2,3]
    //   skip 2 -> skip 3 -> skip 6 -> pick 7 (0) ✓ [7]
    //   (paths like pick 2,2,2 -> remaining 1 die out)
    //
    // * COMPLEXITY: Time O(2^t * k), Space O(t) recursion (t = target / min).
    // =================================================================================
    static List<List<Integer>> combinationSumPick(int[] nums, int target) {
        List<List<Integer>> res = new ArrayList<>();
        pick(nums, 0, target, new ArrayList<>(), res);
        return res;
    }

    private static void pick(int[] nums, int i, int rem, List<Integer> cur, List<List<Integer>> res) {
        if (rem == 0) {
            res.add(new ArrayList<>(cur));           // found a valid combination
            return;
        }
        if (i == nums.length) return;                // no candidates left
        if (nums[i] <= rem) {                        // PICK nums[i], stay at i (reuse allowed)
            cur.add(nums[i]);
            pick(nums, i, rem - nums[i], cur, res);
            cur.remove(cur.size() - 1);
        }
        pick(nums, i + 1, rem, cur, res);            // NOT pick: move on for good
    }

    // =================================================================================
    // * APPROACH 2 — For-loop backtracking with sorting + early break
    // =================================================================================
    // ? INTUITION
    // ?   At each level choose the NEXT element from index start..n-1 (allowing start
    // ?   itself again). After sorting, once nums[j] > rem every later one is bigger too,
    // ?   so break instead of continuing.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Alternatively, each recursion level picks the next number to add, from 'start'
    // ?    onward. Recursing with the same j allows reuse, and starting from j means I never
    // ?    pick a smaller-indexed number after a larger one, so there are no permutation
    // ?    duplicates. If I sort first, I can break out of the loop as soon as a number
    // ?    exceeds the remaining target, which prunes a lot."
    //
    // * COMPLEXITY: Same worst case, faster in practice due to pruning.
    // =================================================================================
    static List<List<Integer>> combinationSumLoop(int[] nums, int target) {
        int[] a = nums.clone();
        Arrays.sort(a);
        List<List<Integer>> res = new ArrayList<>();
        loop(a, 0, target, new ArrayList<>(), res);
        return res;
    }

    private static void loop(int[] a, int start, int rem, List<Integer> cur, List<List<Integer>> res) {
        if (rem == 0) {
            res.add(new ArrayList<>(cur));
            return;
        }
        for (int j = start; j < a.length; j++) {
            if (a[j] > rem) break;                   // sorted: the rest are too big as well
            cur.add(a[j]);
            loop(a, j, rem - a[j], cur, res);        // j (not j+1): reuse allowed
            cur.remove(cur.size() - 1);
        }
    }

    public static void main(String[] args) {
        int[] a = {2, 3, 6, 7};
        System.out.println("Pick/Not-pick: " + combinationSumPick(a, 7));                 // [[2, 2, 3], [7]]
        System.out.println("Loop + prune : " + combinationSumLoop(a, 7));                 // [[2, 2, 3], [7]]
        System.out.println("[2,3,5], 8   : " + combinationSumLoop(new int[]{2, 3, 5}, 8)); // [[2,2,2,2],[2,3,3],[3,5]]
    }
}
