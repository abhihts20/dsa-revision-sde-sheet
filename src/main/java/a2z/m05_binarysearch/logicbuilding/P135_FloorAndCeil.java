package a2z.m05_binarysearch.logicbuilding;

import java.util.Arrays;

/**
 * =====================================================================================
 * #135 Floor and Ceil in Sorted Array
 * https://takeuforward.org/practice/dsa/floor-and-ceil-in-sorted-array
 * =====================================================================================
 *
 * PROBLEM
 *   In a sorted array return [floor, ceil] of x:
 *     floor = largest element <= x, ceil = smallest element >= x; -1 if it doesn't exist.
 *     Input : nums = [2, 4, 6, 8], x = 5  ->  Output: [4, 6]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. KEY INSIGHT:
 *    - ceil  = value at lower bound (first element >= x).
 *    - floor = LAST element <= x. Same answer-variable template, but on success store and
 *      move RIGHT (looking for a larger valid element).
 * 2. Approaches at a glance:
 *    | Approach              | Time     | Space |
 *    |-----------------------|----------|-------|
 *    | Linear scan           | O(n)     | O(1)  |
 *    | Two binary searches   | O(log n) | O(1)  |
 * =====================================================================================
 */
public class P135_FloorAndCeil {

    // =================================================================================
    // * APPROACH 1 — BRUTE: one linear scan
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Scan everything. Track the largest value <= x as the floor; the first value >= x
    // ?    is the ceil. O(n)."
    //
    // * DRY RUN (nums = [2, 4, 6, 8], x = 5)
    //    v | v <= 5 -> floor | v >= 5 && ceil == -1 -> ceil | state
    //    2 | yes -> floor=2  | no                           | floor=2, ceil=-1
    //    4 | yes -> floor=4  | no                           | floor=4, ceil=-1
    //    6 | no              | yes -> ceil=6                | floor=4, ceil=6
    //    8 | no              | ceil already set             | floor=4, ceil=6
    //   -> [4, 6]. floor keeps overwriting because the array is sorted, so the last
    //   value that passes is the largest one; ceil locks on the first value that passes.
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static int[] floorCeilLinear(int[] nums, int x) {
        int floor = -1, ceil = -1;
        for (int v : nums) {
            if (v <= x) floor = v;                   // sorted -> last such v is the largest
            if (v >= x && ceil == -1) ceil = v;      // first such v is the smallest
        }
        return new int[]{floor, ceil};
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: two binary searches
    // =================================================================================
    // ? INTUITION
    // ?   Floor: if nums[mid] <= x, it's a valid floor; record it and try for a larger one
    // ?          on the right. Otherwise go left.
    // ?   Ceil : if nums[mid] >= x, it's a valid ceil; record it and try for a smaller one
    // ?          on the left. Otherwise go right.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I do two binary searches with the answer-variable pattern. For the floor, any
    // ?    element <= x is a candidate, and I want the largest, so on success I record it
    // ?    and move right. For the ceil, any element >= x is a candidate, and I want the
    // ?    smallest, so on success I record and move left. Each is O(log n)."
    //
    // * DRY RUN (nums = [2, 4, 6, 8], x = 5)
    //   FLOOR: (0,3,1) 4<=5 floor=4 low=2 ; (2,3,2) 6>5 high=1 -> floor 4
    //   CEIL : (0,3,1) 4<5 low=2 ; (2,3,2) 6>=5 ceil=6 high=1 -> ceil 6
    //
    // * COMPLEXITY: Time O(log n), Space O(1).
    // =================================================================================
    static int[] floorCeil(int[] nums, int x) {
        return new int[]{floor(nums, x), ceil(nums, x)};
    }

    static int floor(int[] nums, int x) {
        int low = 0, high = nums.length - 1, ans = -1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (nums[mid] <= x) {
                ans = nums[mid];                     // valid floor; look for a bigger one
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return ans;
    }

    static int ceil(int[] nums, int x) {
        int low = 0, high = nums.length - 1, ans = -1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (nums[mid] >= x) {
                ans = nums[mid];                     // valid ceil; look for a smaller one
                high = mid - 1;
            } else {
                low = mid + 1;
            }
        }
        return ans;
    }

    public static void main(String[] args) {
        int[] a = {2, 4, 6, 8};
        System.out.println("Linear: " + Arrays.toString(floorCeilLinear(a, 5))); // [4, 6]
        System.out.println("Binary: " + Arrays.toString(floorCeil(a, 5)) + " " + Arrays.toString(floorCeil(a, 1))
                + " " + Arrays.toString(floorCeil(a, 6)));                         // [4, 6] [-1, 2] [6, 6]
    }
}
