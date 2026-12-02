package a2z.m01_beginner.basicrecursion;

/**
 * =====================================================================================
 * #76 Sum of Array Elements II (recursion)
 * https://takeuforward.org/practice/dsa/sum-of-array-elements-ii
 * =====================================================================================
 *
 * PROBLEM
 *   Using recursion, return the sum of all elements.
 *     Input : [5, 10, 15]  ->  Output: 30
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Two ways to make the problem smaller:
 *    - Linear: peel ONE element off (depth n).
 *    - Divide & conquer: split into two HALVES (depth log n -> no stack overflow on
 *      large arrays). Same total work.
 * 2. Approaches at a glance:
 *    | Approach              | Time | Stack depth |
 *    |-----------------------|------|-------------|
 *    | Linear (index i)      | O(n) | O(n)        |
 *    | Divide & conquer      | O(n) | O(log n)    |
 * =====================================================================================
 */
public class P076_SumOfArrayRecursive {

    // =================================================================================
    // * APPROACH 1 — Linear recursion on an index
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "sumFrom(i) returns the sum of nums[i..n-1]. That's nums[i] plus sumFrom(i+1),
    // ?    and the base case sumFrom(n) is 0, an empty suffix. I call sumFrom(0). O(n) time
    // ?    and O(n) recursion depth."
    //
    // * DRY RUN ([5, 10, 15])
    //   s(0) = 5 + s(1) = 5 + (10 + s(2)) = 5 + (10 + (15 + s(3)=0)) = 30
    //
    // * COMPLEXITY: Time O(n), Space O(n) stack.
    // =================================================================================
    static long sumFrom(int[] nums, int i) {
        if (i == nums.length) return 0;             // empty suffix
        return nums[i] + sumFrom(nums, i + 1);
    }

    // =================================================================================
    // * APPROACH 2 — Divide and conquer
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Alternatively I split the range in half and add the sums of both halves, the
    // ?    same shape as merge sort. Every element is still added once, so O(n) time, but
    // ?    the recursion depth is only log n, which matters for very large arrays where
    // ?    linear recursion would overflow the stack."
    //
    // * DRY RUN ([5, 10, 15]): s(0,2) = s(0,1) + s(2,2) = (5 + 10) + 15 = 30
    // * COMPLEXITY: Time O(n), Space O(log n) stack.
    // =================================================================================
    static long sumDivide(int[] nums, int l, int r) {
        if (l > r) return 0;                        // empty range
        if (l == r) return nums[l];                 // single element
        int mid = (l + r) >>> 1;
        return sumDivide(nums, l, mid) + sumDivide(nums, mid + 1, r);
    }

    public static void main(String[] args) {
        int[] a = {5, 10, 15};
        System.out.println("Linear: " + sumFrom(a, 0));                // 30
        System.out.println("Divide: " + sumDivide(a, 0, a.length - 1)); // 30
    }
}
