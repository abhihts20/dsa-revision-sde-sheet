package a2z.m07_recursion.implementation;

import java.util.ArrayList;
import java.util.List;

/**
 * =====================================================================================
 * #173 Power Set
 * https://takeuforward.org/practice/dsa/power-set
 * =====================================================================================
 *
 * PROBLEM
 *   Given distinct integers, return all possible subsets (the power set).
 *     Input : [4, 7]  ->  Output: [[], [4], [7], [4, 7]]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. There are exactly 2^n subsets (each element is in or out), and outputting them
 *    costs O(n * 2^n), so every correct method is O(n * 2^n). The approaches differ in
 *    style.
 * 2. Three standard methods (know all three):
 *    - Pick / Not-pick recursion: the foundation of ALL subsequence problems.
 *    - Bitmask: number i from 0 to 2^n - 1; bit j set -> include nums[j].
 *    - Iterative cascading: start with [[]]; for each element, copy every existing subset
 *      and add the element.
 * 3. Approaches at a glance:
 *    | Approach              | Time        | Space (extra)  |
 *    |-----------------------|-------------|----------------|
 *    | Pick / not-pick       | O(n * 2^n)  | O(n) recursion |
 *    | Bitmask               | O(n * 2^n)  | O(1)           |
 *    | Iterative cascading   | O(n * 2^n)  | O(1)           |
 * =====================================================================================
 */
public class P173_PowerSet {

    // =================================================================================
    // * APPROACH 1 — Pick / Not-pick recursion
    // =================================================================================
    // ? INTUITION
    // ?   At index i, decide: include nums[i] or exclude it, then recurse on i + 1. When
    // ?   i == n, the choices made form one subset. The recursion tree has 2^n leaves.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For each element I have two choices: take it or skip it. My recursive function
    // ?    takes the current index and the subset built so far. At the end of the array, I
    // ?    add a copy of the current subset to the answer. Otherwise I first recurse
    // ?    without the element, then add it, recurse, and remove it again, which is the
    // ?    backtracking step. That produces all 2^n subsets; copying each costs up to n, so
    // ?    O(n * 2^n) time and O(n) recursion depth."
    //
    // * DRY RUN (nums = [4, 7])
    //                   f(0, [])
    //            skip 4 /        \ take 4
    //         f(1, [])            f(1, [4])
    //     skip 7/   \take 7    skip 7/   \take 7
    //       []      [7]          [4]     [4,7]
    //
    // * COMPLEXITY: Time O(n * 2^n), Space O(n) recursion (+ output).
    // =================================================================================
    static List<List<Integer>> subsetsRecursive(int[] nums) {
        List<List<Integer>> res = new ArrayList<>();
        pickNotPick(nums, 0, new ArrayList<>(), res);
        return res;
    }

    private static void pickNotPick(int[] nums, int i, List<Integer> cur, List<List<Integer>> res) {
        if (i == nums.length) {
            res.add(new ArrayList<>(cur));           // copy: cur keeps changing
            return;
        }
        pickNotPick(nums, i + 1, cur, res);          // NOT pick nums[i]
        cur.add(nums[i]);                            // pick nums[i]
        pickNotPick(nums, i + 1, cur, res);
        cur.remove(cur.size() - 1);                  // undo the pick (backtrack)
    }

    // =================================================================================
    // * APPROACH 2 — Bitmask enumeration
    // =================================================================================
    // ? INTUITION
    // ?   Every subset corresponds to an n-bit number: bit j = 1 means nums[j] is included.
    // ?   Numbers 0 .. 2^n - 1 enumerate all subsets exactly once.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Each subset matches a binary number with n bits. I loop mask from 0 to 2^n - 1,
    // ?    and for each mask I include nums[j] whenever bit j is set. No recursion needed.
    // ?    O(n * 2^n) time."
    //
    // * DRY RUN (nums = [4, 7])
    //   mask 00 -> []      ; mask 01 -> [4] ; mask 10 -> [7] ; mask 11 -> [4, 7]
    //
    // * COMPLEXITY: Time O(n * 2^n), Space O(1) extra (+ output).
    // =================================================================================
    static List<List<Integer>> subsetsBitmask(int[] nums) {
        int n = nums.length;
        List<List<Integer>> res = new ArrayList<>();
        for (int mask = 0; mask < (1 << n); mask++) {
            List<Integer> sub = new ArrayList<>();
            for (int j = 0; j < n; j++) {
                if ((mask & (1 << j)) != 0) sub.add(nums[j]);   // bit j set -> include nums[j]
            }
            res.add(sub);
        }
        return res;
    }

    // =================================================================================
    // * APPROACH 3 — Iterative cascading
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Start with just the empty subset. For each number, I take every subset I have so
    // ?    far, copy it with the number added, and append those copies. After processing
    // ?    all numbers, I have every subset. Each element doubles the count."
    //
    // * DRY RUN (nums = [4, 7])
    //   start   : [[]]
    //   add 4   : [[], [4]]
    //   add 7   : [[], [4], [7], [4, 7]]
    //
    // * COMPLEXITY: Time O(n * 2^n), Space O(1) extra (+ output).
    // =================================================================================
    static List<List<Integer>> subsetsIterative(int[] nums) {
        List<List<Integer>> res = new ArrayList<>();
        res.add(new ArrayList<>());
        for (int x : nums) {
            int size = res.size();                   // only extend subsets that existed before x
            for (int i = 0; i < size; i++) {
                List<Integer> copy = new ArrayList<>(res.get(i));
                copy.add(x);
                res.add(copy);
            }
        }
        return res;
    }

    public static void main(String[] args) {
        int[] a = {4, 7};
        System.out.println("Pick/Not-pick: " + subsetsRecursive(a));
        System.out.println("Bitmask      : " + subsetsBitmask(a));
        System.out.println("Iterative    : " + subsetsIterative(a));
    }
}
