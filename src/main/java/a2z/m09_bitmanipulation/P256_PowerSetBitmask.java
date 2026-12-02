package a2z.m09_bitmanipulation;

import java.util.ArrayList;
import java.util.List;

/**
 * =====================================================================================
 * #256 Power Set Bit Manipulation
 * https://takeuforward.org/practice/dsa/power-set-bit-manipulation
 * =====================================================================================
 *
 * PROBLEM
 *   Generate all subsets of distinct integers using bitmasks 0 .. 2^n - 1.
 *     Input : [5, 9]  ->  [[], [5], [9], [5, 9]]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * KEY INSIGHT: "There's a bijection between subsets of an n-element array and n-bit
 * numbers: bit i of the mask says whether nums[i] is included. Counting from 0 to
 * 2^n - 1 enumerates every subset exactly once."
 * (The recursive pick/not-pick alternative is in #173.)
 * Complexity: Time O(n * 2^n), Space O(1) extra (output is n * 2^n).
 * =====================================================================================
 */
public class P256_PowerSetBitmask {

    // =================================================================================
    // * APPROACH 1 — Bitmask enumeration (the intended solution)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I loop mask from 0 to 2^n - 1. For each mask I build a subset by checking each bit
    // ?    i: if (mask >> i) & 1 is 1, nums[i] is in the subset. With 2^n masks and n bits to
    // ?    check each, that's O(n * 2^n), which matches the output size."
    //
    // * DRY RUN (nums = [5, 9])
    //   mask 0 (00) -> []
    //   mask 1 (01) -> [5]
    //   mask 2 (10) -> [9]
    //   mask 3 (11) -> [5, 9]
    //
    // * COMPLEXITY: Time O(n * 2^n), Space O(1) extra.
    // =================================================================================
    static List<List<Integer>> powerSet(int[] nums) {
        int n = nums.length;
        List<List<Integer>> res = new ArrayList<>();
        for (int mask = 0; mask < (1 << n); mask++) {
            List<Integer> subset = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                if (((mask >> i) & 1) == 1) subset.add(nums[i]);   // bit i -> include nums[i]
            }
            res.add(subset);
        }
        return res;
    }

    // =================================================================================
    // * APPROACH 2 — Iterate only over set bits (Kernighan-style) for each mask
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "A micro-optimisation: instead of checking all n bits, I peel the lowest set bit
    // ?    with m & -m and find its index with numberOfTrailingZeros. Total work becomes
    // ?    proportional to the output size."
    // * COMPLEXITY: Time O(n * 2^n) worst, proportional to total output, Space O(1) extra.
    // =================================================================================
    static List<List<Integer>> powerSetSetBits(int[] nums) {
        int n = nums.length;
        List<List<Integer>> res = new ArrayList<>();
        for (int mask = 0; mask < (1 << n); mask++) {
            List<Integer> subset = new ArrayList<>();
            for (int m = mask; m != 0; m &= m - 1) {
                subset.add(nums[Integer.numberOfTrailingZeros(m)]);   // index of lowest set bit
            }
            res.add(subset);
        }
        return res;
    }

    public static void main(String[] args) {
        System.out.println(powerSet(new int[]{5, 9}));         // [[], [5], [9], [5, 9]]
        System.out.println(powerSetSetBits(new int[]{5, 9}));  // [[], [5], [9], [5, 9]]
    }
}
