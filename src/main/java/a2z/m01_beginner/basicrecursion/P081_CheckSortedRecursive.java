package a2z.m01_beginner.basicrecursion;

/**
 * =====================================================================================
 * #81 Check if the Array is Sorted II (recursion)
 * https://takeuforward.org/practice/dsa/check-if-the-array-is-sorted-ii
 * =====================================================================================
 *
 * PROBLEM
 *   Using recursion return true if nums is non-decreasing.
 *     [2, 5, 4] -> false ; [1, 2, 2, 9] -> true
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Recursive definition: "sorted(i) = nums[i] <= nums[i+1] AND sorted(i+1)."
 * 2. Approaches at a glance:
 *    | Approach                    | Time | Stack |
 *    |-----------------------------|------|-------|
 *    | Forward on index i          | O(n) | O(n)  |
 *    | Prefix of length n          | O(n) | O(n)  |
 * =====================================================================================
 */
public class P081_CheckSortedRecursive {

    // =================================================================================
    // * APPROACH 1 — Forward recursion on adjacent pairs
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "isSorted(i) returns true if there's at most one element left. If nums[i] >
    // ?    nums[i+1], it's not sorted. Otherwise I check the rest with isSorted(i+1). It
    // ?    stops early at the first drop. O(n) time, O(n) stack."
    //
    // * DRY RUN ([2, 5, 4]): i=0: 2<=5 ✓ -> i=1: 5>4 ✗ -> false
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static boolean isSorted(int[] nums, int i) {
        if (i >= nums.length - 1) return true;      // 0 or 1 element left
        if (nums[i] > nums[i + 1]) return false;    // found a drop
        return isSorted(nums, i + 1);
    }

    // =================================================================================
    // * APPROACH 2 — Recursion on prefix length n
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Alternatively: the first n elements are sorted iff the first n-1 are sorted and
    // ?    the last two of them are in order. Base case n <= 1. It's the same logic
    // ?    expressed from the other end."
    //
    // * DRY RUN ([2,5,4], n=3): nums[1]=5 <= nums[2]=4? no -> false
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static boolean isSortedPrefix(int[] nums, int n) {
        if (n <= 1) return true;
        return nums[n - 2] <= nums[n - 1] && isSortedPrefix(nums, n - 1);
    }

    public static void main(String[] args) {
        int[] a = {2, 5, 4}, b = {1, 2, 2, 9};
        System.out.println("Forward: " + isSorted(a, 0) + " " + isSorted(b, 0));                       // false true
        System.out.println("Prefix : " + isSortedPrefix(a, a.length) + " " + isSortedPrefix(b, b.length)); // false true
    }
}
