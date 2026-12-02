package a2z.m01_beginner.basicrecursion;

import java.util.Arrays;

/**
 * =====================================================================================
 * #80 Reverse an array 2 (recursion)
 * https://takeuforward.org/practice/dsa/reverse-an-array-ii
 * =====================================================================================
 *
 * PROBLEM
 *   Using recursion, return the array reversed.
 *     [3, 8, 1] -> [1, 8, 3]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Two recursive formulations: fill a NEW array index by index (out of place), or swap
 *    the outer pair and recurse inward (in place, preferred).
 * 2. Approaches at a glance:
 *    | Approach                 | Time | Extra space        |
 *    |--------------------------|------|--------------------|
 *    | Fill new array           | O(n) | O(n) + O(n) stack  |
 *    | In-place swap recursion  | O(n) | O(n/2) stack       |
 * =====================================================================================
 */
public class P080_ReverseArrayRecursive {

    // =================================================================================
    // * APPROACH 1 — Out-of-place: fill a result array recursively
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "fill(i) sets res[i] = nums[n-1-i] and recurses on i+1 until i == n. Simple, but
    // ?    it needs a second array."
    // * DRY RUN ([3,8,1]): res[0]=1, res[1]=8, res[2]=3
    // * COMPLEXITY: Time O(n), Space O(n) result + O(n) stack.
    // =================================================================================
    static void fillReversed(int[] nums, int[] res, int i) {
        if (i == nums.length) return;
        res[i] = nums[nums.length - 1 - i];         // mirrored element
        fillReversed(nums, res, i + 1);
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: in-place two-pointer swap recursion
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "reverse(l, r) swaps the two ends and recurses on (l+1, r-1); it stops when l >= r.
    // ?    No extra array, only n/2 stack frames."
    // * DRY RUN ([3,8,1]): swap(0,2) -> [1,8,3] ; (1,1) stop
    // * COMPLEXITY: Time O(n), Space O(n/2) stack, O(1) heap.
    // =================================================================================
    static void reverseInPlace(int[] nums, int l, int r) {
        if (l >= r) return;
        int t = nums[l];
        nums[l] = nums[r];
        nums[r] = t;
        reverseInPlace(nums, l + 1, r - 1);
    }

    public static void main(String[] args) {
        int[] a = {3, 8, 1};
        int[] res = new int[a.length];
        fillReversed(a, res, 0);
        reverseInPlace(a, 0, a.length - 1);
        System.out.println("New array: " + Arrays.toString(res)); // [1, 8, 3]
        System.out.println("In place : " + Arrays.toString(a));   // [1, 8, 3]
    }
}
